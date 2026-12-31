package com.jarvis.web.transaction;

import com.jarvis.transaction.TransactionDtos;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.UUID;
import org.springframework.format.annotation.DateTimeFormat;

public class TransactionForm {
    @NotBlank private String type = "EXPENSE";
    @NotNull @DecimalMin(value = "0.01") private BigDecimal amount;
    @NotNull private UUID accountId;
    private UUID toAccountId;
    private UUID categoryId;
    private String payee;
    private String note;
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
    private LocalDateTime occurredAt;

    public TransactionDtos.CreateRequest toRequest(ZoneId zone) {
        return new TransactionDtos.CreateRequest(
                type, amount, null, accountId, toAccountId, null, null, categoryId,
                payee, note, occurredAt == null ? null : occurredAt.atZone(zone).toInstant(), "MANUAL");
    }

    public String getType() { return type; }
    public void setType(String type) { this.type = type; }
    public BigDecimal getAmount() { return amount; }
    public void setAmount(BigDecimal amount) { this.amount = amount; }
    public UUID getAccountId() { return accountId; }
    public void setAccountId(UUID accountId) { this.accountId = accountId; }
    public UUID getToAccountId() { return toAccountId; }
    public void setToAccountId(UUID toAccountId) { this.toAccountId = toAccountId; }
    public UUID getCategoryId() { return categoryId; }
    public void setCategoryId(UUID categoryId) { this.categoryId = categoryId; }
    public String getPayee() { return payee; }
    public void setPayee(String payee) { this.payee = payee; }
    public String getNote() { return note; }
    public void setNote(String note) { this.note = note; }
    public LocalDateTime getOccurredAt() { return occurredAt; }
    public void setOccurredAt(LocalDateTime occurredAt) { this.occurredAt = occurredAt; }
}
