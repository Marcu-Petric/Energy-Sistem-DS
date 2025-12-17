package com.example.loadbalancer.service;

import com.example.loadbalancer.model.SensorReadingDTO;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.rabbit.core.RabbitAdmin;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.http.HttpRequest;
import org.springframework.http.client.ClientHttpRequestExecution;
import org.springframework.http.client.ClientHttpRequestInterceptor;
import org.springframework.http.client.ClientHttpResponse;
import org.springframework.web.client.RestTemplate;

import java.io.IOException;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class DistributionService {

    private final RabbitTemplate rabbit;
    private final RabbitAdmin rabbitAdmin;

    private final ObjectMapper objectMapper;
    private final RestTemplate restTemplate;

    private final String queuePrefix;
    private final String apiUrl;

    // Hardcoded 2 replica queues for 2 monitoring service instances
    private final List<String> replicaQueues = Arrays.asList("sensor.data.replica1", "sensor.data.replica2");
    private final Random random = new Random();
    
    // Sticky sessions: Map device serial to its assigned queue
    // Ensures all measurements for a device go to the same monitoring instance
    private final Map<String, String> deviceToQueueMap = new ConcurrentHashMap<>();

    public DistributionService(
            RabbitTemplate rabbit,
            RabbitAdmin rabbitAdmin,
            @Value("${REPLICA_QUEUE_PREFIX:sensor.data.replica}") String prefix,
            @Value("${rabbitmq.api.url:http://rabbitmq:15672/api/queues}") String apiUrl,
            @Value("${rabbitmq.api.user:guest}") String apiUser,
            @Value("${rabbitmq.api.pass:guest}") String apiPass
    ) {
        this.rabbit = rabbit;
        this.rabbitAdmin = rabbitAdmin;
        this.apiUrl = apiUrl;
        this.queuePrefix = prefix;
        
        // Configure ObjectMapper for manual JSON serialization
        this.objectMapper = new ObjectMapper();
        this.objectMapper.registerModule(new JavaTimeModule());

        this.restTemplate = new RestTemplate();
        restTemplate.getInterceptors().add(new ClientHttpRequestInterceptor() {
            @Override
            public ClientHttpResponse intercept(HttpRequest request, byte[] body, ClientHttpRequestExecution execution) throws IOException {
                String encoded = Base64.getEncoder().encodeToString((apiUser + ":" + apiPass).getBytes());
                request.getHeaders().add("Authorization", "Basic " + encoded);
                return execution.execute(request, body);
            }
        });

        // Initialize and declare the 2 hardcoded replica queues
        for (String queueName : replicaQueues) {
            rabbitAdmin.declareQueue(new Queue(queueName, true));
            System.out.println("Declared replica queue: " + queueName);
        }
        System.out.println("Initialized load balancer with " + replicaQueues.size() + " replica queues: " + replicaQueues);
    }

    public void forward(SensorReadingDTO sensorReading) {
        try {
            List<String> queues = this.replicaQueues;
            if (queues.isEmpty()) {
                System.out.println("No queues available, cannot forward sensor reading");
                return;
            }

            String deviceSerial = sensorReading.getSerial();
            String target = null;

            // Sticky sessions: Check if device is already assigned to a queue
            target = deviceToQueueMap.get(deviceSerial);
            
            if (target == null) {
                // First time seeing this device - use load-based selection
                target = selectQueueByLoad();
                
                // Last resort if something goes wrong
                if (target == null) {
                    target = queues.get(0);
                    System.err.println("Had to fallback to first queue: " + target);
                }
                
                // Store the mapping for future messages from this device
                deviceToQueueMap.put(deviceSerial, target);
                System.out.println("Assigned device " + deviceSerial + " to queue " + target + " (sticky session)");
            } else {
                // Device already mapped - use sticky session
                System.out.println("Using sticky session for device " + deviceSerial + " -> queue " + target);
            }

            // Serialize to JSON string manually (no MessageConverter to avoid type header issues)
            String json = objectMapper.writeValueAsString(sensorReading);
            rabbit.convertAndSend(target, json);
            // Too many prints - uncomment for debugging
            // System.out.println("Routed sensor reading (serial=" + sensorReading.getSerial() + ") to " + target);

        } catch (Exception e) {
            System.err.println("Error forwarding sensor reading: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private String selectQueueByLoad() {
        try {
            Map<String, QueueLoad> loads = fetchQueueLoads();
            List<String> queues = this.replicaQueues;

            if (queues.isEmpty()) {
                System.out.println("No queues available");
                return null;
            }

            // Find queues with minimum load
            List<String> bestQueues = new ArrayList<>();
            int minLoad = Integer.MAX_VALUE;

            for (String qName : queues) {
                QueueLoad l = loads.getOrDefault(qName, new QueueLoad(qName, 0, 0));
                int load = l.ready() + l.unacked();

                if (load < minLoad) {
                    minLoad = load;
                    bestQueues.clear();
                    bestQueues.add(qName);
                } else if (load == minLoad) {
                    bestQueues.add(qName);
                }
            }

            // If multiple queues have equal load, choose randomly
            if (bestQueues.isEmpty()) {
                System.err.println("No queues found with valid load");
                return queues.get(0); // Fallback to first queue
            }

            String selected;
            if (bestQueues.size() == 1) {
                selected = bestQueues.get(0);
            } else {
                // Random selection when loads are equal
                selected = bestQueues.get(random.nextInt(bestQueues.size()));
            }

            QueueLoad selectedLoad = loads.getOrDefault(selected, new QueueLoad(selected, 0, 0));
            System.out.println(
                    "Selected queue: " + selected +
                            " (load=" + minLoad + ", ready=" + selectedLoad.ready() +
                            ", unacked=" + selectedLoad.unacked() + ")"
            );
            return selected;

        } catch (Exception e) {
            System.err.println("Error selecting queue by load: " + e.getMessage());
            // Fallback to first queue
            return replicaQueues.isEmpty() ? null : replicaQueues.get(0);
        }
    }

    private Map<String, QueueLoad> fetchQueueLoads() throws Exception {
        String body = restTemplate.getForObject(apiUrl, String.class);
        if (body == null || body.isEmpty()) {
            System.out.println("Empty response from RabbitMQ API");
            return new HashMap<>();
        }

        var root = objectMapper.readTree(body);
        if (!root.isArray()) {
            System.err.println("Error! RabbitMQ API returned non-array response");
            return new HashMap<>();
        }

        Map<String, QueueLoad> loads = new HashMap<>();
        int matchedQueues = 0;

        for (var node : root) {
            if (!node.has("name")) continue;

            String name = node.get("name").asText();
            if (!name.startsWith(queuePrefix)) continue;

            int ready = node.path("messages_ready").asInt(0);
            int unacked = node.path("messages_unacknowledged").asInt(0);
            int total = ready + unacked;

            loads.put(name, new QueueLoad(name, ready, unacked));
            matchedQueues++;
            System.out.println("Queue " + name + ": ready=" + ready + ", unacked=" + unacked + ", total=" + total);
        }

        if (matchedQueues == 0) {
            System.err.println("No matching queues found (prefix=" + queuePrefix + ")");
        } else {
            System.out.println("Fetched queue load for: " + matchedQueues + " queues");
        }

        return loads;
    }

    private record QueueLoad(String name, int ready, int unacked) {}
}

