package com.example.customersupportmicroservice.service;

import com.example.customersupportmicroservice.config.WebSocketSessionInterceptor;
import com.example.customersupportmicroservice.model.dtos.OverconsumptionNotificationDTO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;

import java.util.Set;

@Service
@RequiredArgsConstructor
@Slf4j
public class NotificationService {

    private final SimpMessagingTemplate messagingTemplate;
    private final WebSocketSessionInterceptor sessionInterceptor;

    public void sendOverconsumptionNotification(OverconsumptionNotificationDTO notification) {
        String username = notification.getUsername();
        String deviceSerial = notification.getDeviceSerial();
        Double consumptionValue = notification.getConsumptionValue();

        log.info("Sending overconsumption notification to user: {} for device: {} with consumption: {}",
                username, deviceSerial, consumptionValue);

        // Create notification message
        String message = String.format(
                "Device %s exceeded maximum consumption: %.2f",
                deviceSerial,
                consumptionValue
        );

        Object notificationMessage = createNotificationMessage(deviceSerial, consumptionValue, message);
        log.info("Created notification message: {}", notificationMessage);

        // Send notification using the SAME approach as chat - broadcast to a user-specific topic
        // Format: /topic/notifications/{username} - only that user subscribes to their topic
        // This works the same way as /topic/admin-chat - simple broadcast, no Principal matching needed!
        String userTopic = "/topic/notifications/" + username;
        messagingTemplate.convertAndSend(userTopic, notificationMessage);
        log.info("✅ Overconsumption notification sent via WebSocket to user: {} (destination: {})",
                username, userTopic);
    }

    private Object createNotificationMessage(String deviceSerial, Double consumptionValue, String message) {
        return new NotificationMessage("OVERCONSUMPTION", message, deviceSerial, consumptionValue);
    }

    private record NotificationMessage(String type, String message, String deviceSerial, Double consumptionValue) {}
}

