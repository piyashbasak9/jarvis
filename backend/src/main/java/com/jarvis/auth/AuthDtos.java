package com.jarvis.auth;

import java.time.Instant;
import java.util.UUID;

public final class AuthDtos {
    private AuthDtos() {
    }

    public record GoogleLoginRequest(String idToken, String deviceInfo) {
    }

    public record RefreshRequest(String refreshToken, String deviceInfo) {
    }

    public record LogoutRequest(String refreshToken) {
    }

    public record UserResponse(
            UUID id,
            String email,
            String name,
            String avatarUrl,
            String baseCurrency,
            String timezone,
            short weekStartDay) {
    }

    public record TokenResponse(
            String accessToken,
            String refreshToken,
            Instant accessTokenExpiresAt,
            UserResponse user) {
    }

    public record MeUpdateRequest(String baseCurrency, String timezone, Short weekStartDay) {
    }
}
