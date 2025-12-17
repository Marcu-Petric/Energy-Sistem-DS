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

    @Value("${support.keywords.status}")
    private String statusKeywords;

    @Value("${support.keywords.reset}")
    private String resetKeywords;

    @Value("${support.keywords.delete}")
    private String deleteKeywords;

    @Value("${support.keywords.update}")
    private String updateKeywords;

    @Value("${support.keywords.create}")
    private String createKeywords;

    @Value("${support.keywords.info}")
    private String infoKeywords;

    @Value("${gemini.enabled:true}")
    private boolean geminiEnabled;

    public SupportResponseDTO processSupportRequest(SupportRequestDTO request) {
        log.info("Processing support request: message='{}', username='{}'", 
                request.getMessage(), request.getUsername());
        
        SupportResponseDTO responseDTO = new SupportResponseDTO();
        
        String message = request.getMessage().toLowerCase(Locale.ROOT);
        String ruleBasedResponse = determineResponse(message);
        
        if (ruleBasedResponse != null) {
            responseDTO.setResponse(ruleBasedResponse);
            responseDTO.setResponseType("RULE_BASED");
            log.debug("Generated rule-based response: {}", ruleBasedResponse);
            return responseDTO;
        }
        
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
        
        responseDTO.setResponse("Thank you for contacting support. I'm currently experiencing high demand. Please try again in a moment, or contact an administrator for immediate assistance.");
        responseDTO.setResponseType("RULE_BASED");
        return responseDTO;
    }

    private String determineResponse(String message) {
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
        
        if (trimmedMessage.equalsIgnoreCase(statusKeywords.trim())) {
            return "I can check the status of your devices or account. Would you like to know the status of a specific device?";
        }
        
        if (trimmedMessage.equalsIgnoreCase(resetKeywords.trim())) {
            return "I can help you reset device settings or your password. What would you like to reset?";
        }
        
        if (trimmedMessage.equalsIgnoreCase(deleteKeywords.trim())) {
            return "I can help you delete devices or your account. Please note that deletion is permanent. What would you like to delete?";
        }
        
        if (trimmedMessage.equalsIgnoreCase(updateKeywords.trim())) {
            return "I can help you update device settings, your profile, or account information. What would you like to update?";
        }
        
        if (trimmedMessage.equalsIgnoreCase(createKeywords.trim())) {
            return "I can help you create new devices or accounts. What would you like to create?";
        }
        
        if (trimmedMessage.equalsIgnoreCase(infoKeywords.trim())) {
            return "I can provide information about your devices, account, or the platform. What information do you need?";
        }
        
        return null;
    }
}

