package com.example.customersupportmicroservice.service;

import com.example.customersupportmicroservice.model.dtos.OverconsumptionNotificationDTO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class NotificationListener {

    private final NotificationService notificationService;

    @RabbitListener(queues = "${app.queue.notification.customer-support.name}")
    public void handleOverconsumptionNotification(OverconsumptionNotificationDTO notification) {
        log.info("Received overconsumption notification for username: {}, device: {}, consumption: {}",
                notification.getUsername(), notification.getDeviceSerial(), notification.getConsumptionValue());

        notificationService.sendOverconsumptionNotification(notification);
    }
}

