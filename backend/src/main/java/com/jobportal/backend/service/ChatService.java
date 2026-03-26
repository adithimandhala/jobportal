package com.jobportal.backend.service;

import com.jobportal.backend.model.ChatMessage;
import com.jobportal.backend.model.User;
import com.jobportal.backend.repository.ChatMessageRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ChatService {

    @Autowired
    private ChatMessageRepository chatMessageRepository;

    @Autowired
    private AIService aiService;

    // Send a message and get AI response
    public ChatMessage sendMessage(String message, User user) {

        // Save user message
        ChatMessage userMessage = new ChatMessage();
        userMessage.setUser(user);
        userMessage.setRole("user");
        userMessage.setMessage(message);
        chatMessageRepository.save(userMessage);

        // Get chat history for context
        List<ChatMessage> history = chatMessageRepository
                .findTop20ByUserOrderBySentAtDesc(user);

        // Call Gemini
        String aiResponse = aiService.chat(history, message);

        // Save AI response
        ChatMessage assistantMessage = new ChatMessage();
        assistantMessage.setUser(user);
        assistantMessage.setRole("assistant");
        assistantMessage.setMessage(aiResponse);

        return chatMessageRepository.save(assistantMessage);
    }

    // Get chat history
    public List<ChatMessage> getChatHistory(User user) {
        return chatMessageRepository.findByUserOrderBySentAtAsc(user);
    }

    // Clear chat history
    public void clearHistory(User user) {
        chatMessageRepository.deleteByUser(user);
    }
}
