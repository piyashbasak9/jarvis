package com.jarvis.agent;

import com.jarvis.account.AccountDtos;
import com.jarvis.account.AccountService;
import com.jarvis.category.Category;
import com.jarvis.category.CategoryRepository;
import com.jarvis.common.security.UserIdPrincipal;
import com.jarvis.transaction.TransactionDtos;
import com.jarvis.transaction.TransactionService;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.springframework.ai.chat.model.ToolContext;
import org.springframework.security.core.Authentication;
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

    private UUID userId(ToolContext toolContext) {
        Object scopedUserId = toolContext == null ? null : toolContext.getContext().get("userId");
        if (scopedUserId instanceof UUID id) {
            return id;
        }
        if (scopedUserId instanceof String value) {
            return UUID.fromString(value);
        }
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication instanceof JwtAuthenticationToken jwt) {
            return UUID.fromString(jwt.getToken().getSubject());
        }
        if (authentication != null && authentication.getPrincipal() instanceof UserIdPrincipal principal) {
            return principal.userId();
        }
        throw new IllegalStateException("No supported authenticated user principal is available");
    }

    @Tool(description = "List the user's accounts and their current balances. Use this before asking which account to use.")
    public List<AccountDtos.Response> list_accounts(ToolContext toolContext) {
        return accounts.list(userId(toolContext));
    }

    @Tool(description = "Record one income transaction. Amount must be a positive number. Pass accountId and categoryId selected from the user's data.")
    public Map<String, Object> record_income(
            BigDecimal amount,
            String accountId,
            String categoryId,
            String payer,
            String note,
            String occurredAt,
            ToolContext toolContext) {
        return write("INCOME", amount, accountId, categoryId, payer, note, occurredAt, toolContext);
    }

    @Tool(description = "Record one expense transaction. Amount must be a positive number. Pass accountId and categoryId selected from the user's data.")
    public Map<String, Object> record_expense(
            BigDecimal amount,
            String accountId,
            String categoryId,
            String merchant,
            String note,
            String occurredAt,
            ToolContext toolContext) {
        return write("EXPENSE", amount, accountId, categoryId, merchant, note, occurredAt, toolContext);
    }

    @Tool(description = "Transfer money between two accounts owned by the user.")
    public Map<String, Object> record_transfer(
            BigDecimal amount,
            String fromAccountId,
            String toAccountId,
            BigDecimal fee,
            String note,
            String occurredAt,
            ToolContext toolContext) {
        UUID userId = userId(toolContext);
        var result = transactions.create(userId, new TransactionDtos.CreateRequest("TRANSFER", amount, null, UUID.fromString(fromAccountId), UUID.fromString(toAccountId), null, fee, null, null, note, parseDate(occurredAt), "CHAT"));
        return Map.of("status", "OK", "transaction", result);
    }

    private Map<String, Object> write(
            String type,
            BigDecimal amount,
            String accountId,
            String categoryId,
            String payee,
            String note,
            String date,
            ToolContext toolContext) {
        UUID userId = userId(toolContext);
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
