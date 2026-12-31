package com.jarvis.agent;

import java.util.List;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/chat")
public class ChatController {
    private final AgentService agent;

    public ChatController(AgentService agent) {
        this.agent = agent;
    }

    @PostMapping("/conversations")
    @ResponseStatus(HttpStatus.CREATED)
    public Conversation create(@AuthenticationPrincipal Jwt jwt) {
        return agent.create(uid(jwt));
    }

    @GetMapping("/conversations")
    public List<Conversation> list(@AuthenticationPrincipal Jwt jwt) {
        return agent.list(uid(jwt));
    }

    @GetMapping("/conversations/{id}/messages")
    public List<ChatMessage> history(@AuthenticationPrincipal Jwt jwt, @PathVariable UUID id) {
        return agent.history(uid(jwt), id);
    }

    @PostMapping("/conversations/{id}/messages")
    public AgentService.Reply send(
            @AuthenticationPrincipal Jwt jwt,
            @PathVariable UUID id,
            @RequestBody SendRequest request) {
        return agent.send(uid(jwt), id, request.text(), request.clientMessageId());
    }

    private UUID uid(Jwt jwt) {
        return UUID.fromString(jwt.getSubject());
    }

    public record SendRequest(String text, UUID clientMessageId) {
    }
}
