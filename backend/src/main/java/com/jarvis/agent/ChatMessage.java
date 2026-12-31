package com.jarvis.agent;

import jakarta.persistence.*;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "chat_messages")
public class ChatMessage {
    @Id
    private UUID id;

    @Column(name = "user_id", nullable = false)
    private UUID userId;

    @Column(name = "conversation_id", nullable = false)
    private UUID conversationId;

    @Column(nullable = false)
    private String role;

    @Column(nullable = false, columnDefinition = "text")
    private String content;

    @Column(name = "client_message_id")
    private UUID clientMessageId;
    private String model;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    protected ChatMessage() {
    }

    public ChatMessage(
            UUID userId,
            UUID conversationId,
            String role,
            String content,
            UUID clientMessageId,
            String model) {
        this.id = UUID.randomUUID();
        this.userId = userId;
        this.conversationId = conversationId;
        this.role = role;
        this.content = content;
        this.clientMessageId = clientMessageId;
        this.model = model;
        this.createdAt = Instant.now();
    }

    public UUID getId() {
        return id;
    }

    public String getRole() {
        return role;
    }

    public String getContent() {
        return content;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public UUID getClientMessageId() {
        return clientMessageId;
    }
}
