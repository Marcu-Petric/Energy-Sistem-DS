package com.example.customersupportmicroservice.controller;

import com.example.customersupportmicroservice.model.dtos.SupportRequestDTO;
import com.example.customersupportmicroservice.model.dtos.SupportResponseDTO;
import com.example.customersupportmicroservice.service.SupportService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/support")
@RequiredArgsConstructor
@Slf4j
public class SupportController {

    private final SupportService supportService;

    @PostMapping("/process")
    @PreAuthorize("hasRole('INTERNAL_SERVICE')")
    public ResponseEntity<SupportResponseDTO> processSupportRequest(
            @Valid @RequestBody SupportRequestDTO request) {
        
        log.info("Received support request: message='{}', username='{}'", 
                request.getMessage(), request.getUsername());
        
        SupportResponseDTO response = supportService.processSupportRequest(request);
        
        log.debug("Returning response: type={}", response.getResponseType());
        
        return ResponseEntity.ok(response);
    }
}

