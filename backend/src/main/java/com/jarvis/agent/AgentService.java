package com.jarvis.agent;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import reactor.core.publisher.Flux;

import static org.springframework.http.HttpStatus.NOT_FOUND;

@Service
public class AgentService {
    private static final Logger log = LoggerFactory.getLogger(AgentService.class);
    private static final String STREAM_ERROR =
            "I couldn't reach my brain right now, try again.";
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
        String answer = smallTalkReply(text);
        if (answer == null) {
            try {
                ChatClient.Builder builder = chatClients.getIfAvailable();
                if (builder == null)
                    answer = "Jarvis AI is not configured yet. Add OPENAI_API_KEY to enable chat.";
                else answer = builder.build()
                        .prompt()
                        .system(prompt)
                        .user((context.isBlank() ? "" : ("Conversation so far:\n" + context + "\n\n")) + text)
                        .tools(tools)
                        .toolContext(Map.of("userId", userId))
                        .call()
                        .content();
                if (answer == null || answer.isBlank())
                    answer = "I couldn't reach my brain right now, try again.";
            } catch (Exception ex) {
                answer = "I couldn't reach my brain right now, try again.";
            }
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

    @Transactional
    public StreamRequest prepareStream(UUID userId, UUID conversationId, String text, UUID clientMessageId) {
        if (text == null || text.isBlank()) {
            throw new IllegalArgumentException("Message is required");
        }
        Conversation conversation = owned(userId, conversationId);
        if (clientMessageId != null && messages.findByUserIdAndClientMessageId(userId, clientMessageId).isPresent()) {
            throw new IllegalArgumentException("This message was already sent. Start a new message to continue.");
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
        String userPrompt = (context.isBlank() ? "" : "Conversation so far:\n" + context + "\n\n") + text;
        return new StreamRequest(conversationId, smallTalkReply(text), userPrompt);
    }

    public Flux<String> streamContent(UUID userId, StreamRequest request) {
        if (request.immediateReply() != null) {
            return Flux.just(request.immediateReply());
        }
        try {
            ChatClient.Builder builder = chatClients.getIfAvailable();
            if (builder == null) {
                return Flux.just("Jarvis AI is not configured yet. Add OPENAI_API_KEY to enable chat.");
            }
            return builder.build()
                    .prompt()
                    .system(prompt)
                    .user(request.userPrompt())
                    .tools(tools)
                    .toolContext(Map.of("userId", userId))
                    .stream()
                    .content()
                    .filter(content -> content != null && !content.isEmpty())
                    .onErrorResume(ex -> {
                        log.warn("Chat model stream failed", ex);
                        return Flux.just(STREAM_ERROR);
                    })
                    .switchIfEmpty(Flux.just(STREAM_ERROR));
        } catch (Exception ex) {
            log.warn("Could not start chat model stream", ex);
            return Flux.just(STREAM_ERROR);
        }
    }

    @Transactional
    public ChatMessage finishStream(UUID userId, UUID conversationId, String content) {
        Conversation conversation = owned(userId, conversationId);
        ChatMessage assistant = messages.save(new ChatMessage(
                userId,
                conversationId,
                "ASSISTANT",
                content,
                null,
                null));
        conversation.touch();
        return assistant;
    }

    static String smallTalkReply(String text) {
        String message = text.strip().toLowerCase(Locale.ROOT).replaceAll("[.!?,]+$", "").strip();
        return switch (message) {
            case "hi", "hello", "hey", "hey jarvis", "hi jarvis",
                    "good morning", "good afternoon", "good evening" ->
                    "Hi! I'm Jarvis. I can help you record income or expenses, check balances, and understand your spending. What would you like to do?";
            case "thanks", "thank you", "thx" ->
                    "You're welcome! What would you like help with in your finances?";
            case "হাই", "হ্যালো", "সালাম", "আসসালামু আলাইকুম" ->
                    "হ্যালো! আমি আপনার আয়-ব্যয় লিখে রাখতে, ব্যালেন্স দেখতে, বা খরচ বুঝতে সাহায্য করতে পারি। কীভাবে সাহায্য করব?";
            case "salam", "assalamu alaikum", "assalamu alaikum jarvis" ->
                    "Wa alaikum assalam! Ami apnar income, expenses, ba balance niye help korte pari. Ki korte chan?";
            default -> null;
        };
    }

    private Conversation owned(UUID userId, UUID id) {
        return conversations.findByIdAndUserId(id, userId).orElseThrow(() -> new ResponseStatusException(NOT_FOUND));
    }

    public record Reply(ChatMessage userMessage, ChatMessage assistantMessage) {
    }

    public record StreamRequest(UUID conversationId, String immediateReply, String userPrompt) {
    }
}
