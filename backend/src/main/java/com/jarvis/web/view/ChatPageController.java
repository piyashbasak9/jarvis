package com.jarvis.web.view;

import com.jarvis.agent.AgentService;
import com.jarvis.agent.Conversation;
import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.codec.ServerSentEvent;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@Controller
public class ChatPageController {
    private static final Logger log = LoggerFactory.getLogger(ChatPageController.class);
    private final AgentService agent;

    public ChatPageController(AgentService agent) {
        this.agent = agent;
    }

    @GetMapping("/chat")
    public String chat(@AuthenticationPrincipal WebAuthController.WebUserPrincipal principal) {
        var conversations = agent.list(principal.id());
        if (conversations.isEmpty()) {
            return "redirect:/chat/" + agent.create(principal.id()).getId();
        }
        return "redirect:/chat/" + conversations.getFirst().getId();
    }

    @GetMapping("/chat/{id}")
    public String conversation(
            @AuthenticationPrincipal WebAuthController.WebUserPrincipal principal,
            @PathVariable UUID id,
            Model model) {
        UUID userId = principal.id();
        var conversations = agent.list(userId);
        Conversation current = conversations.stream()
                .filter(conversation -> conversation.getId().equals(id))
                .findFirst()
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        model.addAttribute("conversations", conversations);
        model.addAttribute("conversation", current);
        model.addAttribute("messages", agent.history(userId, id));
        model.addAttribute("conversationId", id);
        return "pages/chat";
    }

    @PostMapping("/chat")
    public String newConversation(
            @AuthenticationPrincipal WebAuthController.WebUserPrincipal principal,
            RedirectAttributes redirect) {
        Conversation conversation = agent.create(principal.id());
        redirect.addFlashAttribute("success", "New conversation started.");
        return "redirect:/chat/" + conversation.getId();
    }

    @PostMapping("/chat/{id}/messages")
    public String send(
            @AuthenticationPrincipal WebAuthController.WebUserPrincipal principal,
            @PathVariable UUID id,
            @RequestParam String text,
            RedirectAttributes redirect) {
        try {
            agent.send(principal.id(), id, text, UUID.randomUUID());
        } catch (IllegalArgumentException ex) {
            redirect.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/chat/" + id;
    }

    @PostMapping(value = "/chat/{id}/messages/stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    @ResponseBody
    public Flux<ServerSentEvent<String>> stream(
            @AuthenticationPrincipal WebAuthController.WebUserPrincipal principal,
            @PathVariable UUID id,
            @RequestParam String text,
            @RequestParam UUID clientMessageId) {
        UUID userId = principal.id();
        AgentService.StreamRequest request = agent.prepareStream(userId, id, text, clientMessageId);
        StringBuilder answer = new StringBuilder();
        Flux<ServerSentEvent<String>> deltas = agent.streamContent(userId, request)
                .doOnNext(answer::append)
                .map(content -> event("delta", content));

        return Flux.concat(
                        Flux.just(event("ready", "")),
                        deltas,
                        Mono.fromCallable(() -> agent.finishStream(userId, id, answer.toString()))
                                .map(message -> event("done", message.getId().toString())))
                .onErrorResume(ex -> {
                    log.warn("Could not finish streaming chat response", ex);
                    return Flux.just(event("error", "Jarvis couldn't finish that reply. Please try again."));
                });
    }

    private ServerSentEvent<String> event(String name, String data) {
        return ServerSentEvent.builder(data).event(name).build();
    }
}
