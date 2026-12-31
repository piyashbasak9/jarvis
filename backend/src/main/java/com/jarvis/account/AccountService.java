package com.jarvis.account;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import static org.springframework.http.HttpStatus.NOT_FOUND;

@Service
public class AccountService {
    private static final List<String> TYPES = List.of(
            "BANK",
            "CASH",
            "MOBILE_WALLET",
            "CREDIT_CARD",
            "SAVINGS",
            "OTHER");
    private final AccountRepository accounts;

    public AccountService(AccountRepository accounts) {
        this.accounts = accounts;
    }

    @Transactional(readOnly = true)
    public List<AccountDtos.Response> list(UUID userId) {
        return accounts.findAllByUserIdAndDeletedAtIsNullOrderBySortOrderAscNameAsc(userId).stream().map(AccountDtos::from).toList();
    }

    @Transactional
    public AccountDtos.Response create(UUID userId, AccountDtos.CreateRequest r) {
        if (r.name() == null || r.name().isBlank())
            throw new IllegalArgumentException("Account name is required");
        String type = r.type() == null ? "OTHER" : r.type().toUpperCase();
        if (!TYPES.contains(type))
            throw new IllegalArgumentException("Unknown account type");
        BigDecimal opening = r.openingBalance() == null ? BigDecimal.ZERO : r.openingBalance();
        return AccountDtos.from(accounts.save(new Account(
                userId,
                r.name().trim(),
                type,
                r.institution(),
                r.currency() == null ? "BDT" : r.currency().toUpperCase(),
                opening)));
    }

    @Transactional
    public void delete(UUID userId, UUID id) {
        get(userId, id).softDelete();
    }

    @Transactional(readOnly = true)
    public Account get(UUID userId, UUID id) {
        return accounts.findByIdAndUserIdAndDeletedAtIsNull(id, userId).orElseThrow(() -> new ResponseStatusException(NOT_FOUND));
    }
}
