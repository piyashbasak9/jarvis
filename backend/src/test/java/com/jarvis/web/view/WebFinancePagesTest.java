package com.jarvis.web.view;

import com.jarvis.account.AccountService;
import com.jarvis.agent.AgentService;
import com.jarvis.agent.Conversation;
import com.jarvis.category.CategoryRepository;
import com.jarvis.config.SecurityConfig;
import com.jarvis.transaction.TransactionService;
import com.jarvis.user.User;
import com.jarvis.user.UserRepository;
import com.jarvis.web.common.FormatHelper;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.AuthorityUtils;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.Mockito.when;
import static org.mockito.Mockito.mock;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.authentication;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.asyncDispatch;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.request;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest({AccountsPageController.class, TransactionsPageController.class, ChatPageController.class})
@Import({SecurityConfig.class, FormatHelper.class})
class WebFinancePagesTest {
    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private AccountService accounts;

    @MockBean
    private TransactionService transactions;

    @MockBean
    private CategoryRepository categories;

    @MockBean
    private UserRepository users;

    @MockBean
    private AgentService agent;

    private final UUID userId = UUID.randomUUID();
    private final WebAuthController.WebUserPrincipal principal =
            new WebAuthController.WebUserPrincipal(userId, "user@example.com", "Jarvis User");
    private final UsernamePasswordAuthenticationToken mockAuthentication =
            UsernamePasswordAuthenticationToken.authenticated(
                    principal, null, AuthorityUtils.createAuthorityList("ROLE_USER"));

    @Test
    void rendersAccountsAndTransactionEntryPages() throws Exception {
        when(accounts.list(userId)).thenReturn(List.of());
        when(categories.findAllByUserIdOrderByTypeAscNameAsc(userId)).thenReturn(List.of());

        mockMvc.perform(get("/accounts").with(authentication(mockAuthentication)))
                .andExpect(status().isOk())
                .andExpect(content().string(org.hamcrest.Matchers.containsString("Add an account")));

        mockMvc.perform(get("/transactions/new").with(authentication(mockAuthentication)))
                .andExpect(status().isOk())
                .andExpect(content().string(org.hamcrest.Matchers.containsString("Save transaction")));

        User user = mock(User.class);
        when(user.getTimezone()).thenReturn("Asia/Dhaka");
        when(users.findById(userId)).thenReturn(Optional.of(user));
        when(transactions.list(eq(userId), any(), any(), eq(0), eq(20)))
                .thenReturn(Page.empty(PageRequest.of(0, 20)));
        mockMvc.perform(get("/transactions").with(authentication(mockAuthentication)))
                .andExpect(status().isOk())
                .andExpect(content().string(org.hamcrest.Matchers.containsString("No transactions in this date range")));
    }

    @Test
    void rendersOwnedConversationAndEmptyState() throws Exception {
        Conversation conversation = new Conversation(userId, "New conversation");
        when(agent.list(userId)).thenReturn(List.of(conversation));
        when(agent.history(userId, conversation.getId())).thenReturn(List.of());

        mockMvc.perform(get("/chat/" + conversation.getId()).with(authentication(mockAuthentication)))
                .andExpect(status().isOk())
                .andExpect(content().string(org.hamcrest.Matchers.containsString("Recent chats")))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("/messages/stream")))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("Spending this week")));
    }

    @Test
    void streamsChatReplyAsServerSentEvents() throws Exception {
        UUID conversationId = UUID.randomUUID();
        UUID clientMessageId = UUID.randomUUID();
        AgentService.StreamRequest request =
                new AgentService.StreamRequest(conversationId, null, "Hello");
        when(agent.prepareStream(userId, conversationId, "Hello", clientMessageId)).thenReturn(request);
        when(agent.streamContent(userId, request)).thenReturn(reactor.core.publisher.Flux.just("Hello", " there!"));
        when(agent.finishStream(userId, conversationId, "Hello there!"))
                .thenReturn(new com.jarvis.agent.ChatMessage(
                        userId, conversationId, "ASSISTANT", "Hello there!", null, null));

        MvcResult result = mockMvc.perform(post("/chat/{id}/messages/stream", conversationId)
                        .with(authentication(mockAuthentication))
                        .with(csrf())
                        .param("text", "Hello")
                        .param("clientMessageId", clientMessageId.toString())
                        .accept(MediaType.TEXT_EVENT_STREAM))
                .andExpect(request().asyncStarted())
                .andReturn();

        mockMvc.perform(asyncDispatch(result))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.TEXT_EVENT_STREAM))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("event:ready")))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("data:Hello")))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("event:done")));
    }
}
