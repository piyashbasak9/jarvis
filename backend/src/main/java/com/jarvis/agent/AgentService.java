package com.jarvis.agent;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.UUID;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import static org.springframework.http.HttpStatus.NOT_FOUND;

@Service
public class AgentService {
    private final ConversationRepository conversations;
    private final ChatMessageRepository messages;
    private final FinanceTools tools;
    private final ObjectProvider<ChatClient.Builder> chatClients;
    private final String prompt;

    public AgentService(
            ConversationRepository conversations,
            ChatMessageRepository messages,
            FinanceTools tools,
            ObjectProvider<ChatClient.Builder> chatClients,
            @Value("classpath:prompts/system-prompt.st") Resource promptResource) throws IOException {
        this.conversations = conversations;
        this.messages = messages;
        this.tools = tools;
        this.chatClients = chatClients;
        this.prompt = new String(promptResource.getInputStream().readAllBytes(), StandardCharsets.UTF_8);
    }

    @Transactional
    public Conversation create(UUID userId) {
        return conversations.save(new Conversation(userId, "New conversation"));
    }

    @Transactional(readOnly = true)
    public List<Conversation> list(UUID userId) {
        return conversations.findAllByUserIdOrderByLastMessageAtDesc(userId);
    }

    @Transactional(readOnly = true)
    public List<ChatMessage> history(UUID userId, UUID conversationId) {
        owned(userId, conversationId);
        return messages.findAllByConversationIdAndUserIdOrderByCreatedAtAsc(conversationId, userId);
    }

    @Transactional
    public Reply send(UUID userId, UUID conversationId, String text, UUID clientMessageId) {
        if (text == null || text.isBlank())
            throw new IllegalArgumentException("Message is required");
        Conversation conversation = owned(userId, conversationId);
        if (clientMessageId != null) {
            var prior = messages.findByUserIdAndClientMessageId(userId, clientMessageId);
            if (prior.isPresent())
                return new Reply(prior.get(), null);
        }
        ChatMessage user = messages.save(new ChatMessage(
                userId,
                conversationId,
                "USER",
                text,
                clientMessageId,
                null));
        conversation.title(text);
        conversation.touch();
        List<ChatMessage> history = messages
                .findTop20ByConversationIdAndUserIdOrderByCreatedAtDesc(conversationId, userId)
                .stream()
                .filter(message -> !message.getId().equals(user.getId()))
                .toList()
                .reversed();

        String context = history.stream()
                .map(message -> message.getRole() + ": " + message.getContent())
                .collect(java.util.stream.Collectors.joining("\n"));
        String answer;
        try {
            ChatClient.Builder builder = chatClients.getIfAvailable();
            if (builder == null)
                answer = "Jarvis AI is not configured yet. Add OPENAI_API_KEY to enable chat.";
            else answer = builder.build()
                    .prompt()
                    .system(prompt)
                    .user((context.isBlank() ? "" : ("Conversation so far:\n" + context + "\n\n")) + text)
                    .tools(tools)
                    .call()
                    .content();
            if (answer == null || answer.isBlank())
                answer = "I couldn't reach my brain right now, try again.";
        } catch (Exception ex) {
            answer = "I couldn't reach my brain right now, try again.";
        }
        ChatMessage assistant = messages.save(new ChatMessage(
                userId,
                conversationId,
                "ASSISTANT",
                answer,
                null,
                null));
        conversation.touch();
        return new Reply(user, assistant);
    }

    private Conversation owned(UUID userId, UUID id) {
        return conversations.findByIdAndUserId(id, userId).orElseThrow(() -> new ResponseStatusException(NOT_FOUND));
    }

    public record Reply(ChatMessage userMessage, ChatMessage assistantMessage) {
    }
}
