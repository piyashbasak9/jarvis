package com.jarvis.auth;

import com.google.api.client.googleapis.auth.oauth2.GoogleIdToken;
import com.google.api.client.googleapis.auth.oauth2.GoogleIdTokenVerifier;
import com.google.api.client.http.javanet.NetHttpTransport;
import com.google.api.client.json.gson.GsonFactory;
import com.jarvis.category.Category;
import com.jarvis.category.CategoryRepository;
import com.jarvis.user.User;
import com.jarvis.user.UserRepository;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Base64;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService {
    private static final SecureRandom RANDOM = new SecureRandom();
    private static final String[] INCOME = {
        "Salary", "Bonus", "Freelance", "Business", "Interest", "Dividend", "Investment Return", "Gift", "Refund", "Other Income"
    };
    private static final String[] EXPENSE = {
        "Food & Dining", "Groceries", "Transport", "Rent", "Utilities", "Internet & Mobile", "Shopping", "Health & Medical", "Education", "Entertainment", "Travel", "Family Support", "Charity & Zakat", "Subscriptions", "Bank Fees & Charges", "Personal Care", "Household", "Gifts Given", "Other Expense"
    };
    private final UserRepository users;
    private final RefreshTokenRepository refreshTokens;
    private final CategoryRepository categories;
    private final JwtEncoder jwtEncoder;
    private final Set<String> googleClientIds;
    private final Set<String> allowedEmails;

    public AuthService(
            UserRepository users,
            RefreshTokenRepository refreshTokens,
            CategoryRepository categories,
            JwtEncoder jwtEncoder,
            @Value("${GOOGLE_CLIENT_IDS:}") String clientIds,
            @Value("${JARVIS_ALLOWED_EMAILS:}") String emails) {
        this.users = users;
        this.refreshTokens = refreshTokens;
        this.categories = categories;
        this.jwtEncoder = jwtEncoder;
        this.googleClientIds = csv(clientIds);
        this.allowedEmails = csv(emails).stream().map(String::toLowerCase).collect(Collectors.toUnmodifiableSet());
    }

    private static Set<String> csv(String value) {
        return List.of(value.split(",")).stream().map(String::trim).filter(s -> !s.isEmpty()).collect(Collectors.toUnmodifiableSet());
    }

    @Transactional
    public AuthDtos.TokenResponse googleLogin(AuthDtos.GoogleLoginRequest request) {
        GoogleIdToken.Payload payload = verifyGoogleToken(request.idToken());
        String email = payload.getEmail();
        if (!Boolean.TRUE.equals(payload.getEmailVerified()))
            throw new AuthException("Google email is not verified", 401);
        if (!allowedEmails.isEmpty() && !allowedEmails.contains(email.toLowerCase()))
            throw new AuthException("This email is not allowed", 403);
        String sub = payload.getSubject();
        User user = users.findByGoogleSub(sub).orElseGet(() -> {
            User created = users.save(new User(
                    sub,
                    email,
                    (String) payload.get("name"),
                    (String) payload.get("picture")));
            seedCategories(created.getId());
            return created;
        });
        user.login(email, (String) payload.get("name"), (String) payload.get("picture"));
        return issue(user, request.deviceInfo());
    }

    private GoogleIdToken.Payload verifyGoogleToken(String token) {
        if (googleClientIds.isEmpty())
            throw new AuthException("Google sign-in is not configured", 503);
        try {
            GoogleIdTokenVerifier verifier = new GoogleIdTokenVerifier.Builder(new NetHttpTransport(), GsonFactory.getDefaultInstance()).setAudience(googleClientIds).build();
            GoogleIdToken verified = verifier.verify(token);
            if (verified == null)
                throw new AuthException("Invalid Google ID token", 401);
            return verified.getPayload();
        } catch (AuthException ex) {
            throw ex;
        } catch (Exception ex) {
            throw new AuthException("Google sign-in could not be verified", 401);
        }
    }

    private void seedCategories(UUID userId) {
        for (String name : INCOME) categories.save(new Category(userId, name, "INCOME"));
        for (String name : EXPENSE) categories.save(new Category(userId, name, "EXPENSE"));
    }

    @Transactional(noRollbackFor = AuthException.class)
    public AuthDtos.TokenResponse refresh(String rawToken, String deviceInfo) {
        RefreshToken current = refreshTokens.findByTokenHash(hash(rawToken)).orElseThrow(() -> new AuthException("Invalid refresh token", 401));
        if (current.getRevokedAt() != null) {
            refreshTokens.findByUserId(current.getUserId()).stream().filter(t -> t.getRevokedAt() == null).forEach(t -> t.revoke(null));
            throw new AuthException("Refresh token reuse detected; sign in again", 401);
        }
        if (current.getExpiresAt().isBefore(Instant.now()))
            throw new AuthException("Refresh token expired", 401);
        User user = users.findById(current.getUserId()).orElseThrow(() -> new AuthException("User not found", 401));
        String raw = newRefreshToken();
        RefreshToken replacement = refreshTokens.save(new RefreshToken(
                user.getId(),
                hash(raw),
                Instant.now().plus(30, ChronoUnit.DAYS),
                deviceInfo));
        current.revoke(replacement.getId());
        return tokens(user, raw);
    }

    @Transactional
    public void logout(String rawToken) {
        refreshTokens.findByTokenHash(hash(rawToken)).ifPresent(t -> t.revoke(null));
    }

    private AuthDtos.TokenResponse issue(User user, String deviceInfo) {
        String raw = newRefreshToken();
        refreshTokens.save(new RefreshToken(
                user.getId(),
                hash(raw),
                Instant.now().plus(30, ChronoUnit.DAYS),
                deviceInfo));
        return tokens(user, raw);
    }

    private AuthDtos.TokenResponse tokens(User user, String rawRefresh) {
        Instant now = Instant.now(), expiry = now.plus(15, ChronoUnit.MINUTES);
        JwtClaimsSet claims = JwtClaimsSet.builder().issuer("jarvis").subject(user.getId().toString()).issuedAt(now).expiresAt(expiry).claim("email", user.getEmail()).build();
        String access = jwtEncoder.encode(JwtEncoderParameters.from(JwsHeader.with(MacAlgorithm.HS256).build(), claims)).getTokenValue();
        return new AuthDtos.TokenResponse(
                access,
                rawRefresh,
                expiry,
                new AuthDtos.UserResponse(user.getId(), user.getEmail(), user.getName(), user.getAvatarUrl(), user.getBaseCurrency(), user.getTimezone(), user.getWeekStartDay()));
    }

    private static String newRefreshToken() {
        byte[] bytes = new byte[32];
        RANDOM.nextBytes(bytes);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }

    private static String hash(String value) {
        try {
            return java.util.HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(value.getBytes(StandardCharsets.UTF_8)));
        } catch (Exception ex) {
            throw new IllegalStateException(ex);
        }
    }
}
