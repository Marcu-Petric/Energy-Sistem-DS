package com.example.customersupportmicroservice.service;

import com.example.customersupportmicroservice.model.dtos.GeminiRequestDTO;
import com.example.customersupportmicroservice.model.dtos.GeminiResponseDTO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

import java.util.Collections;

@Service
@RequiredArgsConstructor
@Slf4j
public class GeminiService {

    private final WebClient.Builder webClientBuilder;

    @Value("${gemini.api.key:}")
    private String apiKey;

    @Value("${gemini.api.url:https://generativelanguage.googleapis.com/v1beta/models/gemini-2.0-flash:generateContent}")
    private String apiUrl;

    public String getAiResponse(String userMessage) {
        if (apiKey == null || apiKey.isBlank()) {
            log.warn("Gemini API key is not configured");
            return null;
        }

        try {
            // Add system prompt before user message
            String prompt = "You are a helpful customer support assistant for an energy management system. Be friendly and concise.\n\n" + userMessage;
            
            GeminiRequestDTO request = new GeminiRequestDTO();
            GeminiRequestDTO.Content content = new GeminiRequestDTO.Content();
            GeminiRequestDTO.Part part = new GeminiRequestDTO.Part();
            part.setText(prompt);
            content.setParts(Collections.singletonList(part));
            request.setContents(Collections.singletonList(content));

            log.debug("Calling Gemini API with message: {}", userMessage);

            GeminiResponseDTO response = webClientBuilder.build()
                    .post()
                    .uri(apiUrl)
                    .header("X-goog-api-key", apiKey)
                    .contentType(MediaType.APPLICATION_JSON)
                    .bodyValue(request)
                    .retrieve()
                    .bodyToMono(GeminiResponseDTO.class)
                    .block();

            if (response != null && 
                response.getCandidates() != null && 
                !response.getCandidates().isEmpty() &&
                response.getCandidates().get(0).getContent() != null &&
                response.getCandidates().get(0).getContent().getParts() != null &&
                !response.getCandidates().get(0).getContent().getParts().isEmpty()) {
                
                String aiResponse = response.getCandidates().get(0).getContent().getParts().get(0).getText();
                log.debug("Received AI response: {}", aiResponse);
                return aiResponse;
            }

            log.warn("Empty or invalid response from Gemini API");
            return null;

        } catch (org.springframework.web.reactive.function.client.WebClientResponseException e) {
            if (e.getStatusCode().value() == 429) {
                log.warn("Gemini API rate limit exceeded (429 Too Many Requests). Please wait before making more requests.");
            } else {
                log.error("Gemini API error ({}): {}", e.getStatusCode(), e.getMessage());
            }
            return null;
        } catch (Exception e) {
            log.error("Error calling Gemini API: {}", e.getMessage(), e);
            return null;
        }
    }
}

