package com.jarvis.user;

import com.jarvis.auth.AuthDtos;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/me")
public class MeController {
    private final UserRepository users;

    public MeController(UserRepository users) {
        this.users = users;
    }

    @GetMapping
    @Transactional(readOnly = true)
    public AuthDtos.UserResponse me(@AuthenticationPrincipal Jwt jwt) {
        return dto(user(jwt));
    }

    @PatchMapping
    @Transactional
    public AuthDtos.UserResponse update(@AuthenticationPrincipal Jwt jwt, @RequestBody AuthDtos.MeUpdateRequest request) {
        User user = user(jwt);
        user.updateSettings(request.baseCurrency(), request.timezone(), request.weekStartDay());
        return dto(user);
    }

    private User user(Jwt jwt) {
        UUID id = UUID.fromString(jwt.getSubject());
        return users.findById(id).orElseThrow(() -> new org.springframework.web.server.ResponseStatusException(HttpStatus.NOT_FOUND));
    }

    private AuthDtos.UserResponse dto(User user) {
        return new AuthDtos.UserResponse(
                user.getId(),
                user.getEmail(),
                user.getName(),
                user.getAvatarUrl(),
                user.getBaseCurrency(),
                user.getTimezone(),
                user.getWeekStartDay());
    }
}
