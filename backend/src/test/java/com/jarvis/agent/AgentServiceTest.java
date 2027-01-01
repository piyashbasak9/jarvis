package com.jarvis.agent;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.core.io.ClassPathResource;
import org.springframework.ai.chat.client.ChatClient;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import reactor.core.publisher.Flux;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.anyMap;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.times;

@ExtendWith(MockitoExtension.class)
class AgentServiceTest {
    @Mock
    private ConversationRepository conversations;

    @Mock
    private ChatMessageRepository messages;

    @Mock
    private FinanceTools tools;

    @Mock
    private ChatClient.Builder chatClientBuilder;

    @Mock
    private ChatClient chatClient;

    @Mock
    private ChatClient.ChatClientRequestSpec request;

    @Mock
    private ChatClient.StreamResponseSpec streamResponse;

    @Mock
    private ObjectProvider<ChatClient.Builder> chatClients;

    private AgentService agent;

    @BeforeEach
    void setUp() throws Exception {
        agent = new AgentService(
                conversations,
                messages,
                tools,
                chatClients,
                new ClassPathResource("prompts/system-prompt.st"));
    }

    @Test
    void answersBareGreetingWithoutCallingTheModelOrFinanceTools() {
        UUID userId = UUID.randomUUID();
        Conversation conversation = new Conversation(userId, "New conversation");
        when(conversations.findByIdAndUserId(conversation.getId(), userId)).thenReturn(Optional.of(conversation));
        when(messages.save(any(ChatMessage.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(messages.findTop20ByConversationIdAndUserIdOrderByCreatedAtDesc(conversation.getId(), userId))
                .thenReturn(List.of());

        AgentService.Reply reply = agent.send(userId, conversation.getId(), "hi!", null);

        assertEquals("USER", reply.userMessage().getRole());
        assertEquals(
                "Hi! I'm Jarvis. I can help you record income or expenses, check balances, and understand your spending. What would you like to do?",
                reply.assistantMessage().getContent());
        verify(messages, times(2)).save(any(ChatMessage.class));
        verifyNoInteractions(chatClients, tools);
    }

    @Test
    void onlyRecognizesStandaloneSmallTalkMessages() {
        assertEquals("You're welcome! What would you like help with in your finances?",
                AgentService.smallTalkReply("Thank you."));
        assertNull(AgentService.smallTalkReply("Hi, I spent 250 on lunch"));
    }

    @Test
    void streamsModelContentWithTheUserScopedToolContext() {
        UUID userId = UUID.randomUUID();
        when(chatClients.getIfAvailable()).thenReturn(chatClientBuilder);
        when(chatClientBuilder.build()).thenReturn(chatClient);
        when(chatClient.prompt()).thenReturn(request);
        when(request.system(anyString())).thenReturn(request);
        when(request.user(anyString())).thenReturn(request);
        when(request.tools(any(Object[].class))).thenReturn(request);
        when(request.toolContext(anyMap())).thenReturn(request);
        when(request.stream()).thenReturn(streamResponse);
        when(streamResponse.content()).thenReturn(Flux.just("Hello ", "there."));

        List<String> chunks = agent.streamContent(
                        userId,
                        new AgentService.StreamRequest(UUID.randomUUID(), null, "How much did I spend?"))
                .collectList()
                .block();

        assertEquals(List.of("Hello ", "there."), chunks);
        verify(request).toolContext(org.mockito.ArgumentMatchers.argThat(context -> userId.equals(context.get("userId"))));
    }
}
