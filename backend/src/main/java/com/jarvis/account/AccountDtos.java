package com.jarvis.account;

import java.math.BigDecimal;
import java.util.UUID;

public final class AccountDtos {
    private AccountDtos() {
    }

    public record CreateRequest(
            String name,
            String type,
            String institution,
            String currency,
            BigDecimal openingBalance) {
    }

    public record Response(
            UUID id,
            String name,
            String type,
            String institution,
            String currency,
            BigDecimal openingBalance,
            BigDecimal currentBalance,
            boolean archived) {
    }

    public static Response from(Account a) {
        return new Response(
                a.getId(),
                a.getName(),
                a.getType(),
                a.getInstitution(),
                a.getCurrency(),
                a.getOpeningBalance(),
                a.getCurrentBalance(),
                a.isArchived());
    }
}
