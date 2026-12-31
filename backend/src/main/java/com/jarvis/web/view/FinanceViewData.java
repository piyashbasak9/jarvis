package com.jarvis.web.view;

import com.jarvis.account.AccountDtos;
import com.jarvis.account.AccountService;
import com.jarvis.agent.AgentService;
import com.jarvis.agent.ChatMessage;
import com.jarvis.agent.Conversation;
import com.jarvis.dashboard.DashboardService;
import com.jarvis.transaction.TransactionDtos;
import com.jarvis.transaction.TransactionService;
import com.jarvis.web.transaction.TransactionForm;
import java.time.ZoneId;
import java.time.Instant;
import java.util.List;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Component;

/**
 * Supplies page data through the same services used by the mobile API.
 * The caller supplies the current user's internal ID.
 */
@Component
public class FinanceViewData {
    private final DashboardService dashboard;
    private final AccountService accounts;
    private final TransactionService transactions;
    private final AgentService agent;

    public FinanceViewData(
            DashboardService dashboard,
            AccountService accounts,
            TransactionService transactions,
            AgentService agent) {
        this.dashboard = dashboard;
        this.accounts = accounts;
        this.transactions = transactions;
        this.agent = agent;
    }

    public DashboardService.Overview dashboard(UUID userId) {
        return dashboard.overview(userId);
    }

    public List<AccountDtos.Response> accounts(UUID userId) {
        return accounts.list(userId);
    }

    public Page<TransactionDtos.Response> transactions(
            UUID userId, Instant from, Instant to, int page, int size) {
        return transactions.list(userId, from, to, page, size);
    }

    public TransactionDtos.Response createTransaction(UUID userId, TransactionForm form, ZoneId zone) {
        return transactions.create(userId, form.toRequest(zone));
    }

    public void deleteTransaction(UUID userId, UUID transactionId) {
        transactions.delete(userId, transactionId);
    }

    public Conversation createConversation(UUID userId) {
        return agent.create(userId);
    }

    public List<Conversation> conversations(UUID userId) {
        return agent.list(userId);
    }

    public List<ChatMessage> messages(UUID userId, UUID conversationId) {
        return agent.history(userId, conversationId);
    }

    public AgentService.Reply sendMessage(
            UUID userId, UUID conversationId, String text, UUID clientMessageId) {
        return agent.send(userId, conversationId, text, clientMessageId);
    }
}
