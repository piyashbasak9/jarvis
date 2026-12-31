package com.jarvis.transaction;

import com.jarvis.account.Account;
import com.jarvis.account.AccountRepository;
import com.jarvis.category.CategoryRepository;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import static org.springframework.http.HttpStatus.NOT_FOUND;

@Service
public class TransactionService {
    private final TransactionRepository transactions;
    private final AccountRepository accounts;
    private final CategoryRepository categories;

    public TransactionService(
            TransactionRepository transactions,
            AccountRepository accounts,
            CategoryRepository categories) {
        this.transactions = transactions;
        this.accounts = accounts;
        this.categories = categories;
    }

    @Transactional
    public TransactionDtos.Response create(UUID userId, TransactionDtos.CreateRequest r) {
        String type = r.type() == null ? "" : r.type().toUpperCase();
        if (!java.util.Set.of("INCOME", "EXPENSE", "TRANSFER").contains(type))
            throw new IllegalArgumentException("Invalid transaction type");
        BigDecimal amount = money(r.amount(), "amount");
        BigDecimal fee = r.fee() == null ? BigDecimal.ZERO : money(r.fee(), "fee");
        Account account = account(userId, r.accountId());
        Account to = null;
        if (type.equals("TRANSFER")) {
            to = account(userId, r.toAccountId());
            if (to.getId().equals(account.getId()))
                throw new IllegalArgumentException("Transfer accounts must differ");
            if (!account.getCurrency().equals(to.getCurrency()) && r.toAmount() == null)
                throw new IllegalArgumentException("Cross-currency transfers need toAmount");
        }
        if (!type.equals("TRANSFER") && r.categoryId() != null && !categories.existsByIdAndUserId(r.categoryId(), userId))
            throw new ResponseStatusException(NOT_FOUND);
        String currency = (r.currency() == null ? account.getCurrency() : r.currency()).toUpperCase();
        if (!type.equals("TRANSFER") && !currency.equals(account.getCurrency()))
            throw new IllegalArgumentException("Transaction currency must match its account");
        BigDecimal toAmount = type.equals("TRANSFER") ? (r.toAmount() == null ? amount : r.toAmount().setScale(2, RoundingMode.HALF_EVEN)) : null;
        FinanceTransaction saved = transactions.save(new FinanceTransaction(
                userId,
                type,
                amount,
                currency,
                account.getId(),
                to == null ? null : to.getId(),
                toAmount,
                fee,
                r.categoryId(),
                r.payee(),
                r.note(),
                r.occurredAt() == null ? Instant.now() : r.occurredAt(),
                r.source() == null ? "MANUAL" : r.source()));
        apply(saved, BigDecimal.ONE);
        return TransactionDtos.from(saved);
    }

    @Transactional(readOnly = true)
    public Page<TransactionDtos.Response> list(UUID userId, Instant from, Instant to, int page, int size) {
        if (size<1 || size>100)
            throw new IllegalArgumentException("size must be between 1 and 100");
        Instant start = from == null ? Instant.parse("1970-01-01T00:00:00Z") : from;
        Instant end = to == null ? Instant.parse("9999-12-31T23:59:59Z") : to;
        return transactions.findAllByUserIdAndDeletedAtIsNullAndOccurredAtBetween(
                userId,
                start,
                end,
                PageRequest.of(Math.max(0, page), size)).map(TransactionDtos::from);
    }

    @Transactional
    public void delete(UUID userId, UUID id) {
        FinanceTransaction t = transactions.findByIdAndUserIdAndDeletedAtIsNull(id, userId).orElseThrow(() -> new ResponseStatusException(NOT_FOUND));
        apply(t, BigDecimal.ONE.negate());
        t.softDelete();
    }

    private Account account(UUID userId, UUID id) {
        if (id == null)
            throw new IllegalArgumentException("Account is required");
        return accounts.findByIdAndUserIdAndDeletedAtIsNull(id, userId).orElseThrow(() -> new ResponseStatusException(NOT_FOUND));
    }

    private void apply(FinanceTransaction t, BigDecimal direction) {
        Account from = account(t.getUserId(), t.getAccountId());
        BigDecimal amount = t.getAmount().multiply(direction);
        switch (t.getType()) {
            case "INCOME" -> from.adjust((from.isCreditCard() ? amount.negate() : amount));
            case "EXPENSE" -> from.adjust((from.isCreditCard() ? amount : amount.negate()));
            case "TRANSFER" -> {
                from.adjust(amount.negate().subtract(t.getFee() == null ? BigDecimal.ZERO : t.getFee()).multiply(direction));
                Account to = account(t.getUserId(), t.getToAccountId());
                BigDecimal received = (t.getToAmount() == null ? t.getAmount() : t.getToAmount()).multiply(direction);
                to.adjust(to.isCreditCard() ? received.negate() : received);
            }
            default -> throw new IllegalStateException("Unexpected transaction type");
        }
    }

    private static BigDecimal money(BigDecimal amount, String field) {
        if (amount == null || amount.signum() <= 0 || amount.compareTo(new BigDecimal("1000000000"))>0)
            throw new IllegalArgumentException(field+" must be positive and at most 1,000,000,000");
        return amount.setScale(2, RoundingMode.HALF_EVEN);
    }
}
