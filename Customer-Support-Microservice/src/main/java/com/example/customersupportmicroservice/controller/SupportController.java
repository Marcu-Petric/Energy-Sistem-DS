package com.example.customersupportmicroservice.controller;

import com.example.customersupportmicroservice.model.dtos.SupportRequestDTO;
import com.example.customersupportmicroservice.model.dtos.SupportResponseDTO;
import com.example.customersupportmicroservice.service.SupportService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;


@RestController
@RequestMapping("/support")
@RequiredArgsConstructor
@Slf4j
public class SupportController {

    private final SupportService supportService;


    @PostMapping
    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    public ResponseEntity<SupportResponseDTO> processSupportRequest(
            @Valid @RequestBody SupportRequestDTO request,
            Authentication authentication) {
        
        String username = authentication != null ? authentication.getName() : request.getUsername();
        SupportRequestDTO authenticatedRequest = new SupportRequestDTO();
        authenticatedRequest.setMessage(request.getMessage());
        authenticatedRequest.setUsername(username);
        
        log.info("Received support request from authenticated user '{}': message='{}'", 
                username, request.getMessage());
        
        SupportResponseDTO response = supportService.processSupportRequest(authenticatedRequest);
        
        log.debug("Returning response: type={}", response.getResponseType());
        
        return ResponseEntity.ok(response);
    }
}

