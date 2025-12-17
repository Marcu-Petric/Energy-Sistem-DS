package com.example.monitoring_service.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.springframework.amqp.core.*;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitConfig {

    @Value("${app.queue.name}")
    private String sensorDataQueueName;

    @Value("${app.exchange.synchronization.name}")
    private String exchangeName;

    @Value("${app.queue.synchronization.monitoring-service.name}")
    private String synchronizationQueueName;

    @Value("${app.queue.synchronization.monitoring-service.routing-key}")
    private String routingKey;

    @Value("${app.queue.synchronization.monitoring-service.delete.name}")
    private String deleteQueueName;

    @Value("${app.queue.synchronization.monitoring-service.delete.routing-key}")
    private String deleteRoutingKey;

    @Value("${app.queue.synchronization.monitoring-service.user.name}")
    private String userQueueName;

    @Value("${app.queue.synchronization.monitoring-service.user.routing-key}")
    private String userRoutingKey;

    @Value("${app.queue.notification.customer-support.name}")
    private String notificationQueueName;

    @Value("${app.queue.notification.customer-support.routing-key}")
    private String notificationRoutingKey;

    @Bean
    public Queue sensorDataQueue() {
        return new Queue(sensorDataQueueName, true);
    }

    @Bean
    public TopicExchange synchronizationExchange() {
        return new TopicExchange(exchangeName, true, false);
    }

    @Bean
    public Queue monitoringServiceQueue() {
        return new Queue(synchronizationQueueName, true);
    }

    @Bean
    public Binding monitoringServiceBinding() {
        return BindingBuilder
                .bind(monitoringServiceQueue())
                .to(synchronizationExchange())
                .with(routingKey);
    }

    @Bean
    public Queue monitoringServiceDeleteQueue() {
        return new Queue(deleteQueueName, true);
    }

    @Bean
    public Binding monitoringServiceDeleteBinding() {
        return BindingBuilder
                .bind(monitoringServiceDeleteQueue())
                .to(synchronizationExchange())
                .with(deleteRoutingKey);
    }

    @Bean
    public Queue monitoringServiceUserQueue() {
        return new Queue(userQueueName, true);
    }

    @Bean
    public Binding monitoringServiceUserBinding() {
        return BindingBuilder
                .bind(monitoringServiceUserQueue())
                .to(synchronizationExchange())
                .with(userRoutingKey);
    }

    @Bean
    public Queue notificationQueue() {
        return new Queue(notificationQueueName, true);
    }

    @Bean
    public Binding notificationBinding() {
        return BindingBuilder
                .bind(notificationQueue())
                .to(synchronizationExchange())
                .with(notificationRoutingKey);
    }

    @Bean
    public MessageConverter jsonMessageConverter() {
        ObjectMapper objectMapper = new ObjectMapper();
        objectMapper.registerModule(new JavaTimeModule());
        return new Jackson2JsonMessageConverter(objectMapper);
    }
}
