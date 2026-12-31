package com.jarvis.transaction;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public final class TransactionDtos {
    private TransactionDtos() {
    }

    public record CreateRequest(
            String type,
            BigDecimal amount,
            String currency,
            UUID accountId,
            UUID toAccountId,
            BigDecimal toAmount,
            BigDecimal fee,
            UUID categoryId,
            String payee,
            String note,
            Instant occurredAt,
            String source) {
    }

    public record Response(
            UUID id,
            String type,
            BigDecimal amount,
            String currency,
            UUID accountId,
            UUID toAccountId,
            BigDecimal toAmount,
            BigDecimal fee,
            UUID categoryId,
            String payee,
            String note,
            Instant occurredAt,
            String source) {
    }

    public static Response from(FinanceTransaction t) {
        return new Response(
                t.getId(),
                t.getType(),
                t.getAmount(),
                t.getCurrency(),
                t.getAccountId(),
                t.getToAccountId(),
                t.getToAmount(),
                t.getFee(),
                t.getCategoryId(),
                t.getPayee(),
                t.getNote(),
                t.getOccurredAt(),
                t.getSource());
    }
}
