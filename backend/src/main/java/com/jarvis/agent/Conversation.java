package com.jarvis.agent;

import jakarta.persistence.*;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "conversations")
public class Conversation {
    @Id
    private UUID id;

    @Column(name = "user_id", nullable = false)
    private UUID userId;

    @Column(nullable = false)
    private String title;

    @Column(name = "last_message_at", nullable = false)
    private Instant lastMessageAt;

    @Column(nullable = false)
    private boolean archived;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    protected Conversation() {
    }

    public Conversation(UUID userId, String title) {
        this.id = UUID.randomUUID();
        this.userId = userId;
        this.title = title;
        this.lastMessageAt = Instant.now();
        this.createdAt = this.lastMessageAt;
        this.updatedAt = this.lastMessageAt;
    }

    public UUID getId() {
        return id;
    }

    public UUID getUserId() {
        return userId;
    }

    public String getTitle() {
        return title;
    }

    public Instant getLastMessageAt() {
        return lastMessageAt;
    }

    public void touch() {
        lastMessageAt = Instant.now();
        updatedAt = lastMessageAt;
    }

    public void title(String value) {
        if (title.equals("New conversation") && value != null)
            title = value.length()>80 ? value.substring(0, 80) : value;
    }
}
