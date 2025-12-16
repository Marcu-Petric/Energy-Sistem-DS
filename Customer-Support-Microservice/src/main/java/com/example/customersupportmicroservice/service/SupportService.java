package com.example.customersupportmicroservice.service;

import com.example.customersupportmicroservice.model.dtos.SupportRequestDTO;
import com.example.customersupportmicroservice.model.dtos.SupportResponseDTO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.Locale;

@Service
@RequiredArgsConstructor
@Slf4j
public class SupportService {

    private final GeminiService geminiService;

    @Value("${support.keywords.greeting}")
    private String greetingKeywords;

    @Value("${support.keywords.device}")
    private String deviceKeywords;

    @Value("${support.keywords.account}")
    private String accountKeywords;

    @Value("${support.keywords.help}")
    private String helpKeywords;

    @Value("${gemini.enabled:true}")
    private boolean geminiEnabled;

    public SupportResponseDTO processSupportRequest(SupportRequestDTO request) {
        log.info("Processing support request: message='{}', username='{}'", 
                request.getMessage(), request.getUsername());
        
        SupportResponseDTO responseDTO = new SupportResponseDTO();
        
        // Check rules first - if matched, use rule-based response
        String message = request.getMessage().toLowerCase(Locale.ROOT);
        String ruleBasedResponse = determineResponse(message);
        
        if (ruleBasedResponse != null) {
            responseDTO.setResponse(ruleBasedResponse);
            responseDTO.setResponseType("RULE_BASED");
            log.debug("Generated rule-based response: {}", ruleBasedResponse);
            return responseDTO;
        }
        
        // No rule matched - use AI if enabled
        if (geminiEnabled) {
            String aiResponse = geminiService.getAiResponse(request.getMessage());
            if (aiResponse != null && !aiResponse.isBlank()) {
                responseDTO.setResponse(aiResponse);
                responseDTO.setResponseType("AI");
                log.debug("Generated AI response: {}", aiResponse);
                return responseDTO;
            }
            log.debug("AI response unavailable (rate limit or error), using fallback response");
        }
        
        // Fallback if AI is disabled, rate limited, or failed
        responseDTO.setResponse("Thank you for contacting support. I'm currently experiencing high demand. Please try again in a moment, or contact an administrator for immediate assistance.");
        responseDTO.setResponseType("RULE_BASED");
        return responseDTO;
    }

    private String determineResponse(String message) {
        // Check for EXACT keyword matches only (very restrictive)
        // Message must equal the keyword exactly (case-insensitive, trimmed)
        String trimmedMessage = message.trim();
        
        if (trimmedMessage.equalsIgnoreCase(greetingKeywords.trim())) {
            return "Hello! How can I assist you today? I can help with devices, account management, or general questions.";
        }
        
        if (trimmedMessage.equalsIgnoreCase(deviceKeywords.trim())) {
            return "I can help you with device-related questions. You can view your devices, check energy consumption, " +
                   "or update device settings. Would you like to know more about a specific device?";
        }
        
        if (trimmedMessage.equalsIgnoreCase(accountKeywords.trim())) {
            return "I can help you with account management. You can update your profile, change your password, " +
                   "or view your account information. What would you like to do?";
        }
        
        if (trimmedMessage.equalsIgnoreCase(helpKeywords.trim())) {
            return "I'm here to help! I can assist you with device management, account settings, and general questions. " +
                   "What would you like help with?";
        }
        
        // No exact match - return null to trigger AI
        return null;
    }
}

