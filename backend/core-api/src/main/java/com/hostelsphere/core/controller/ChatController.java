package com.hostelsphere.core.controller;

import com.hostelsphere.core.dto.ChatRequest;
import com.hostelsphere.core.dto.ChatResponse;
import com.hostelsphere.core.service.ChatbotService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/chat")
@RequiredArgsConstructor
public class ChatController {

    private final ChatbotService chatbotService;

    @PostMapping
    public ResponseEntity<ChatResponse> chat(Authentication auth, @Valid @RequestBody ChatRequest request) {
        UUID userId = UUID.fromString(auth.getName());
        return ResponseEntity.ok(chatbotService.chat(userId, request));
    }
}
