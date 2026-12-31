package com.jarvis.agent;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ChatMessageRepository extends JpaRepository<ChatMessage, UUID> {
    List<ChatMessage> findTop20ByConversationIdAndUserIdOrderByCreatedAtDesc(UUID conversationId, UUID userId);
    List<ChatMessage> findAllByConversationIdAndUserIdOrderByCreatedAtAsc(UUID conversationId, UUID userId);
    Optional<ChatMessage> findByUserIdAndClientMessageId(UUID userId, UUID clientMessageId);
}
