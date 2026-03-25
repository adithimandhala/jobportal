package com.jobportal.backend.repository;

import com.jobportal.backend.model.ChatMessage;
import com.jobportal.backend.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface ChatMessageRepository extends JpaRepository<ChatMessage, Long> {

    // Get full chat history for a user (ordered oldest first)
    List<ChatMessage> findByUserOrderBySentAtAsc(User user);

    // Get last N messages for context (to send to Gemini)
    List<ChatMessage> findTop20ByUserOrderBySentAtDesc(User user);

    // Delete all chat history for a user
    void deleteByUser(User user);
}
