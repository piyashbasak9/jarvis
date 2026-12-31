package com.jarvis.account;

import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Version;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "accounts")
public class Account {
    @Id
    private UUID id;

    @Column(name = "user_id", nullable = false)
    private UUID userId;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false)
    private String type;
    private String institution;

    @Column(name = "account_number_last4")
    @JdbcTypeCode(SqlTypes.CHAR)
    private String accountNumberLast4;

    @Column(nullable = false)
    @JdbcTypeCode(SqlTypes.CHAR)
    private String currency;

    @Column(name = "opening_balance", nullable = false, precision = 19, scale = 2)
    private BigDecimal openingBalance;

    @Column(name = "current_balance", nullable = false, precision = 19, scale = 2)
    private BigDecimal currentBalance;

    @Column(name = "is_archived", nullable = false)
    private boolean archived;

    @Column(name = "sort_order", nullable = false)
    private int sortOrder;

    @Version
    private long version;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    @Column(name = "deleted_at")
    private Instant deletedAt;

    protected Account() {
    }

    public Account(
            UUID userId,
            String name,
            String type,
            String institution,
            String currency,
            BigDecimal openingBalance) {
        this.id = UUID.randomUUID();
        this.userId = userId;
        this.name = name;
        this.type = type;
        this.institution = institution;
        this.currency = currency;
        this.openingBalance = openingBalance;
        this.currentBalance = openingBalance;
        this.createdAt = Instant.now();
        this.updatedAt = this.createdAt;
    }

    public UUID getId() {
        return id;
    }

    public UUID getUserId() {
        return userId;
    }

    public String getName() {
        return name;
    }

    public String getType() {
        return type;
    }

    public String getInstitution() {
        return institution;
    }

    public String getCurrency() {
        return currency;
    }

    public BigDecimal getOpeningBalance() {
        return openingBalance;
    }

    public BigDecimal getCurrentBalance() {
        return currentBalance;
    }

    public boolean isArchived() {
        return archived;
    }

    public boolean isCreditCard() {
        return "CREDIT_CARD".equals(type);
    }

    public void adjust(BigDecimal delta) {
        currentBalance = currentBalance.add(delta);
        updatedAt = Instant.now();
    }

    public void softDelete() {
        deletedAt = Instant.now();
        updatedAt = deletedAt;
    }
}
