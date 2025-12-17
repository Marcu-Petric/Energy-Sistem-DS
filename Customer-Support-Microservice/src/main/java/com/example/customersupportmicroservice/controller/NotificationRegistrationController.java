package com.example.customersupportmicroservice.controller;

import lombok.extern.slf4j.Slf4j;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.stereotype.Controller;

import java.security.Principal;
import java.util.Map;

/**
 * Controller to handle notification registration messages
 * When a client connects and wants to receive notifications, they send a registration message
 */
@Controller
@Slf4j
public class NotificationRegistrationController {

    @MessageMapping("/register-notifications")
    public void registerNotifications(@Payload Map<String, String> registration, Principal principal) {
        String username = principal != null ? principal.getName() : registration.get("username");
        log.info("User {} registered for notifications", username);
        // Registration is handled by the interceptor setting the Principal
        // This endpoint just confirms the registration
    }
}

