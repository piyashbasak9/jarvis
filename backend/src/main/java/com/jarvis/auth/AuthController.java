package com.jarvis.auth;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/auth")
public class AuthController {
    private final AuthService auth;

    public AuthController(AuthService auth) {
        this.auth = auth;
    }

    @PostMapping("/google")
    public AuthDtos.TokenResponse google(@RequestBody AuthDtos.GoogleLoginRequest request) {
        return auth.googleLogin(request);
    }

    @PostMapping("/refresh")
    public AuthDtos.TokenResponse refresh(@RequestBody AuthDtos.RefreshRequest request) {
        return auth.refresh(request.refreshToken(), request.deviceInfo());
    }

    @PostMapping("/logout")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void logout(@RequestBody AuthDtos.LogoutRequest request) {
        auth.logout(request.refreshToken());
    }
}
