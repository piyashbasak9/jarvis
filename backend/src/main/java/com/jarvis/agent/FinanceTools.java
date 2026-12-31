package com.jarvis.agent;

import com.jarvis.account.AccountDtos;
import com.jarvis.account.AccountService;
import com.jarvis.category.Category;
import com.jarvis.category.CategoryRepository;
import com.jarvis.transaction.TransactionDtos;
import com.jarvis.transaction.TransactionService;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.stereotype.Component;

@Component
public class FinanceTools {
    private final AccountService accounts;
    private final TransactionService transactions;
    private final CategoryRepository categories;

    public FinanceTools(AccountService accounts, TransactionService transactions, CategoryRepository categories) {
        this.accounts = accounts;
        this.transactions = transactions;
        this.categories = categories;
    }

    private UUID userId() {
        return UUID.fromString(((JwtAuthenticationToken)SecurityContextHolder.getContext().getAuthentication()).getToken().getSubject());
    }

    @Tool(description = "List the user's accounts and their current balances. Use this before asking which account to use.")
    public List<AccountDtos.Response> list_accounts() {
        return accounts.list(userId());
    }

    @Tool(description = "Record one income transaction. Amount must be a positive number. Pass accountId and categoryId selected from the user's data.")
    public Map<String, Object> record_income(
            BigDecimal amount,
            String accountId,
            String categoryId,
            String payer,
            String note,
            String occurredAt) {
        return write("INCOME", amount, accountId, categoryId, payer, note, occurredAt);
    }

    @Tool(description = "Record one expense transaction. Amount must be a positive number. Pass accountId and categoryId selected from the user's data.")
    public Map<String, Object> record_expense(
            BigDecimal amount,
            String accountId,
            String categoryId,
            String merchant,
            String note,
            String occurredAt) {
        return write("EXPENSE", amount, accountId, categoryId, merchant, note, occurredAt);
    }

    @Tool(description = "Transfer money between two accounts owned by the user.")
    public Map<String, Object> record_transfer(
            BigDecimal amount,
            String fromAccountId,
            String toAccountId,
            BigDecimal fee,
            String note,
            String occurredAt) {
        var result = transactions.create(userId(), new TransactionDtos.CreateRequest("TRANSFER", amount, null, UUID.fromString(fromAccountId), UUID.fromString(toAccountId), null, fee, null, null, note, parseDate(occurredAt), "CHAT"));
        return Map.of("status", "OK", "transaction", result);
    }

    private Map<String, Object> write(
            String type,
            BigDecimal amount,
            String accountId,
            String categoryId,
            String payee,
            String note,
            String date) {
        UUID userId = userId();
        if (accountId == null || accountId.isBlank())
            return Map.of("status", "NEEDS_CLARIFICATION", "options", accounts.list(userId));
        UUID cat = categoryId == null || categoryId.isBlank() ? null : UUID.fromString(categoryId);
        var result = transactions.create(userId, new TransactionDtos.CreateRequest(type, amount, null, UUID.fromString(accountId), null, null, null, cat, payee, note, parseDate(date), "CHAT"));
        return Map.of("status", "OK", "transaction", result);
    }

    private Instant parseDate(String value) {
        return value == null || value.isBlank() ? Instant.now() : Instant.parse(value);
    }
}
