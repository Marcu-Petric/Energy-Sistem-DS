package com.example.customersupportmicroservice.controller;

import lombok.extern.slf4j.Slf4j;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.stereotype.Controller;

import java.security.Principal;
import java.util.Map;

@Controller
@Slf4j
public class NotificationRegistrationController {

    @MessageMapping("/register-notifications")
    public void registerNotifications(@Payload Map<String, String> registration, Principal principal) {
        String username = principal != null ? principal.getName() : registration.get("username");
        log.info("User {} registered for notifications", username);
    }
}

