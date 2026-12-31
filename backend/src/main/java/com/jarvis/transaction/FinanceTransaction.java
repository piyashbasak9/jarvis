package com.jarvis.transaction;

import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "transactions")
public class FinanceTransaction {
    @Id
    private UUID id;

    @Column(name = "user_id", nullable = false)
    private UUID userId;

    @Column(nullable = false)
    private String type;

    @Column(nullable = false, precision = 19, scale = 2)
    private BigDecimal amount;

    @Column(nullable = false)
    @JdbcTypeCode(SqlTypes.CHAR)
    private String currency;

    @Column(name = "account_id", nullable = false)
    private UUID accountId;

    @Column(name = "to_account_id")
    private UUID toAccountId;

    @Column(name = "to_amount", precision = 19, scale = 2)
    private BigDecimal toAmount;

    @Column(precision = 19, scale = 2)
    private BigDecimal fee;

    @Column(name = "category_id")
    private UUID categoryId;
    private String payee;
    private String note;

    @Column(name = "occurred_at", nullable = false)
    private Instant occurredAt;

    @Column(nullable = false)
    private String source;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    @Column(name = "deleted_at")
    private Instant deletedAt;

    protected FinanceTransaction() {
    }

    public FinanceTransaction(
            UUID userId,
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
        this.id = UUID.randomUUID();
        this.userId = userId;
        this.type = type;
        this.amount = amount;
        this.currency = currency;
        this.accountId = accountId;
        this.toAccountId = toAccountId;
        this.toAmount = toAmount;
        this.fee = fee;
        this.categoryId = categoryId;
        this.payee = payee;
        this.note = note;
        this.occurredAt = occurredAt;
        this.source = source;
        this.createdAt = Instant.now();
        this.updatedAt = this.createdAt;
    }

    public UUID getId() {
        return id;
    }

    public UUID getUserId() {
        return userId;
    }

    public String getType() {
        return type;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public String getCurrency() {
        return currency;
    }

    public UUID getAccountId() {
        return accountId;
    }

    public UUID getToAccountId() {
        return toAccountId;
    }

    public BigDecimal getToAmount() {
        return toAmount;
    }

    public BigDecimal getFee() {
        return fee;
    }

    public UUID getCategoryId() {
        return categoryId;
    }

    public String getPayee() {
        return payee;
    }

    public String getNote() {
        return note;
    }

    public Instant getOccurredAt() {
        return occurredAt;
    }

    public String getSource() {
        return source;
    }

    public boolean isDeleted() {
        return deletedAt != null;
    }

    public void softDelete() {
        deletedAt = Instant.now();
        updatedAt = deletedAt;
    }
}
