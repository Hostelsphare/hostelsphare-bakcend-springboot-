package com.hostelsphere.core.service;

import com.hostelsphere.core.client.AiChatbotClient;
import com.hostelsphere.core.dto.ChatRequest;
import com.hostelsphere.core.dto.ChatResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ChatbotService {

    private final AiChatbotClient aiChatbotClient;

    public ChatResponse chat(UUID userId, ChatRequest request) {
        Optional<AiChatbotClient.ChatbotReply> reply = aiChatbotClient.chat(
            userId.toString(),
            request.getMessage(),
            request.getConversationId()
        );
        if (reply.isPresent()) {
            return ChatResponse.builder()
                .reply(reply.get().getReply())
                .conversationId(reply.get().getConversationId())
                .build();
        }
        return ChatResponse.builder()
            .reply("Sorry, the hostel assistant is temporarily unavailable. Please try again later.")
            .conversationId(request.getConversationId())
            .build();
    }
}
