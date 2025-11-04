package com.example.authorization_service.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
public class SecurityConfig {

    @Bean
    public BCryptPasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                // Disable CSRF for simplicity (for REST APIs)
                .csrf(AbstractHttpConfigurer::disable)

                // Authorize HTTP requests
                .authorizeHttpRequests(auth -> auth
                        // Allow registration and login without authentication
                        .requestMatchers("/auth/register", "/auth/login", "/auth/rollback").permitAll()
                        // Allow Swagger/OpenAPI documentation without authentication
                        .requestMatchers("/swagger-ui/**", "/swagger-ui.html", "/v3/api-docs/**", "/swagger-resources/**").permitAll()
                        // Require authentication for everything else
                        .anyRequest().authenticated()
                );

        // Disable form login, HTTP basic, etc. (since you’re using JWT)
        http.httpBasic(AbstractHttpConfigurer::disable);
        http.formLogin(AbstractHttpConfigurer::disable);

        return http.build();
    }
}
