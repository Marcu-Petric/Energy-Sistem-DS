package com.example.customersupportmicroservice.config;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

/**
 * HeaderAuthBridgeFilter - Reads authentication headers injected by Traefik
 * 
 * Traefik validates JWT tokens and injects user information as headers:
 * - X-User-ID: User's UUID
 * - X-Username: Username
 * - X-Role: User's role (USER or ADMIN)
 */
@Component
public class HeaderAuthBridgeFilter extends OncePerRequestFilter {

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain chain)
            throws ServletException, IOException {

        // Only set authentication if not already set (allows WebSocket to bypass)
        if (SecurityContextHolder.getContext().getAuthentication() == null) {
            String username = request.getHeader("X-Username");
            String userId = request.getHeader("X-User-ID");
            String rolesHeader = request.getHeader("X-Role");

            if (username != null && rolesHeader != null && !rolesHeader.isBlank()) {
                List<SimpleGrantedAuthority> authorities = Arrays.stream(rolesHeader.split("[,\\s]+"))
                        .map(String::trim)
                        .map(r -> r.replaceAll("[\\[\\]]", ""))
                        .filter(r -> !r.isEmpty())
                        .map(r -> r.startsWith("ROLE_") ? r : "ROLE_" + r)
                        .map(SimpleGrantedAuthority::new)
                        .collect(Collectors.toList());

                var authentication = new UsernamePasswordAuthenticationToken(
                        username,  // Use username as principal
                        null,
                        authorities
                );
                authentication.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));

                System.out.println("Authenticated user: " + username + " (ID: " + userId + ") | roles: " + authorities);
                SecurityContextHolder.getContext().setAuthentication(authentication);
            } else {
                System.out.println("Missing headers X-Username or X-Role. Request unauthorized.");
            }
        }

        chain.doFilter(request, response);
    }
}

