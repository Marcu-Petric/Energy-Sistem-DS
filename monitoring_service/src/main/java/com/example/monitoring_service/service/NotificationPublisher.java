package com.example.monitoring_service.service;

import com.example.monitoring_service.entity.dto.OverconsumptionNotificationDTO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class NotificationPublisher {

    private final RabbitTemplate rabbitTemplate;

    @Value("${app.exchange.synchronization.name}")
    private String exchangeName;

    @Value("${app.queue.notification.customer-support.routing-key}")
    private String notificationRoutingKey;

    public void publishOverconsumptionNotification(String username, String deviceSerial, Double consumptionValue) {
        OverconsumptionNotificationDTO notification = new OverconsumptionNotificationDTO(
                username,
                deviceSerial,
                consumptionValue
        );

        log.info("Publishing overconsumption notification for username: {}, device: {}, consumption: {}",
                username, deviceSerial, consumptionValue);

        rabbitTemplate.convertAndSend(exchangeName, notificationRoutingKey, notification);

        log.debug("Overconsumption notification sent successfully");
    }
}

