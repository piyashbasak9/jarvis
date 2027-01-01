package com.jarvis.agent;

import com.jarvis.account.AccountService;
import com.jarvis.category.CategoryRepository;
import com.jarvis.transaction.TransactionService;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.ai.chat.model.ToolContext;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class FinanceToolsTest {
    @Mock
    private AccountService accounts;

    @Mock
    private TransactionService transactions;

    @Mock
    private CategoryRepository categories;

    @Test
    void resolvesUserIdFromServerOnlyToolContext() {
        UUID userId = UUID.randomUUID();
        when(accounts.list(userId)).thenReturn(List.of());

        FinanceTools tools = new FinanceTools(accounts, transactions, categories);
        tools.list_accounts(new ToolContext(Map.of("userId", userId)));

        verify(accounts).list(userId);
    }
}
