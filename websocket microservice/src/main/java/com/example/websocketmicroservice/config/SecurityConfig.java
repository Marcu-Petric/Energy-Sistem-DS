package com.example.websocketmicroservice.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.web.SecurityFilterChain;

/**
 * Security Configuration
 * 
 * BEST PRACTICE: For WebSocket services, you typically want to:
 * 1. Allow WebSocket connections (they handle auth differently)
 * 2. Secure REST endpoints if you have any
 * 3. For now, we'll keep it simple and allow all connections
 *    (Authentication can be added later via STOMP headers or JWT)
 */
@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
                .csrf(AbstractHttpConfigurer::disable) // WebSocket doesn't use CSRF tokens
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/actuator/health").permitAll()
                        .anyRequest().permitAll() // Allow all for now - can add auth later
                );

        return http.build();
    }
}

