package com.jobportal.backend.controller;

import com.jobportal.backend.dto.MessageResponse;
import com.jobportal.backend.model.ChatMessage;
import com.jobportal.backend.model.User;
import com.jobportal.backend.service.ChatService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/chat")
public class ChatController {

    @Autowired
    private ChatService chatService;

    // POST /api/chat/send — send a message to AI
    @PostMapping("/send")
    public ResponseEntity<?> sendMessage(@RequestBody Map<String, String> body,
                                         @AuthenticationPrincipal User user) {
        try {
            String message = body.get("message");
            if (message == null || message.trim().isEmpty()) {
                return ResponseEntity.badRequest()
                        .body(new MessageResponse("Message cannot be empty!"));
            }
            ChatMessage response = chatService.sendMessage(message, user);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(new MessageResponse("Error: " + e.getMessage()));
        }
    }

    // GET /api/chat/history — get full chat history
    @GetMapping("/history")
    public ResponseEntity<List<ChatMessage>> getChatHistory(
            @AuthenticationPrincipal User user) {
        return ResponseEntity.ok(chatService.getChatHistory(user));
    }

    // DELETE /api/chat/clear — clear chat history
    @DeleteMapping("/clear")
    public ResponseEntity<?> clearHistory(@AuthenticationPrincipal User user) {
        chatService.clearHistory(user);
        return ResponseEntity.ok(new MessageResponse("Chat history cleared!"));
    }
}