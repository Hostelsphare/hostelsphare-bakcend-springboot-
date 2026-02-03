package com.hostelsphere.core.client;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import java.util.Map;
import java.util.Optional;

/**
 * Client for the Python Chatbot service (LLM + RAG).
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class AiChatbotClient {

    @Value("${ai.chatbot-service-url:http://localhost:8003}")
    private String baseUrl;

    private final RestTemplate restTemplate = new RestTemplate();

    public Optional<ChatbotReply> chat(String userId, String message, String conversationId) {
        String url = baseUrl + "/chat";
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        Map<String, Object> body = conversationId != null
            ? Map.of("user_id", userId, "message", message, "conversation_id", conversationId)
            : Map.of("user_id", userId, "message", message);
        try {
            ResponseEntity<ChatbotReply> resp = restTemplate.exchange(
                url,
                HttpMethod.POST,
                new HttpEntity<>(body, headers),
                ChatbotReply.class
            );
            if (resp.getStatusCode().is2xxSuccessful() && resp.getBody() != null) {
                return Optional.of(resp.getBody());
            }
        } catch (Exception e) {
            log.warn("Chatbot call failed: {}", e.getMessage());
        }
        return Optional.empty();
    }

    @lombok.Data
    @lombok.Builder
    @lombok.NoArgsConstructor
    @lombok.AllArgsConstructor
    public static class ChatbotReply {
        private String reply;
        private String conversationId;
    }
}
