package com.jarvis.user;

import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;
import java.time.ZoneId;
import java.util.UUID;

@Entity
@Table(name = "users")
public class User {
    @Id
    private UUID id;

    @Column(name = "google_sub", nullable = false, unique = true)
    private String googleSub;

    @Column(nullable = false)
    private String email;

    @Column(nullable = false)
    private String name;

    @Column(name = "avatar_url")
    private String avatarUrl;

    @Column(name = "base_currency", nullable = false)
    @JdbcTypeCode(SqlTypes.CHAR)
    private String baseCurrency = "BDT";

    @Column(nullable = false)
    private String timezone = "Asia/Dhaka";

    @Column(name = "week_start_day", nullable = false)
    private short weekStartDay = 6;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    @Column(name = "last_login_at")
    private Instant lastLoginAt;

    protected User() {
    }

    public User(String googleSub, String email, String name, String avatarUrl) {
        this.id = UUID.randomUUID();
        this.googleSub = googleSub;
        this.email = email;
        this.name = name;
        this.avatarUrl = avatarUrl;
        this.createdAt = Instant.now();
        this.updatedAt = this.createdAt;
    }

    public UUID getId() {
        return id;
    }

    public String getGoogleSub() {
        return googleSub;
    }

    public String getEmail() {
        return email;
    }

    public String getName() {
        return name;
    }

    public String getAvatarUrl() {
        return avatarUrl;
    }

    public String getBaseCurrency() {
        return baseCurrency;
    }

    public String getTimezone() {
        return timezone;
    }

    public short getWeekStartDay() {
        return weekStartDay;
    }

    public Instant getLastLoginAt() {
        return lastLoginAt;
    }

    public void login(String email, String name, String avatarUrl) {
        this.email = email;
        this.name = name;
        this.avatarUrl = avatarUrl;
        this.lastLoginAt = Instant.now();
        this.updatedAt = this.lastLoginAt;
    }

    public void updateSettings(String currency, String timezone, Short weekStartDay) {
        if (currency != null)
            this.baseCurrency = currency.toUpperCase();
        if (timezone != null) {
            ZoneId.of(timezone);
            this.timezone = timezone;
        }
        if (weekStartDay != null) {
            if (weekStartDay < 1 || weekStartDay > 7)
                throw new IllegalArgumentException("weekStartDay must be 1..7");
            this.weekStartDay = weekStartDay;
        }
        this.updatedAt = Instant.now();
    }
}
