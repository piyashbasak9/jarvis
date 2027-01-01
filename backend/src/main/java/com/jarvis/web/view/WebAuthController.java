package com.jarvis.web.view;

import com.jarvis.auth.AuthDtos;
import com.jarvis.auth.AuthService;
import com.jarvis.common.security.UserIdPrincipal;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import java.io.Serializable;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.AuthorityUtils;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.context.SecurityContextRepository;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseStatus;

@Controller
public class WebAuthController {
    private static final String REFRESH_TOKEN_ATTRIBUTE = "jarvis.browser.refresh-token";
    private static final int SESSION_TIMEOUT_SECONDS = 30 * 24 * 60 * 60;

    private final AuthService auth;
    private final SecurityContextRepository securityContextRepository;

    public WebAuthController(AuthService auth, SecurityContextRepository securityContextRepository) {
        this.auth = auth;
        this.securityContextRepository = securityContextRepository;
    }

    @PostMapping("/web/auth/google")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void google(
            @Valid @RequestBody BrowserLoginRequest request,
            HttpServletRequest httpRequest,
            HttpServletResponse httpResponse) {
        AuthDtos.TokenResponse tokens = auth.googleLogin(
                new AuthDtos.GoogleLoginRequest(request.idToken(), "browser"));
        if (httpRequest.getSession(false) != null) {
            httpRequest.changeSessionId();
        }
        HttpSession session = httpRequest.getSession(true);
        session.setMaxInactiveInterval(SESSION_TIMEOUT_SECONDS);
        session.setAttribute(REFRESH_TOKEN_ATTRIBUTE, tokens.refreshToken());

        SecurityContext context = SecurityContextHolder.createEmptyContext();
        context.setAuthentication(UsernamePasswordAuthenticationToken.authenticated(
                new WebUserPrincipal(tokens.user().id(), tokens.user().email(), tokens.user().name()),
                null,
                AuthorityUtils.createAuthorityList("ROLE_USER")));
        SecurityContextHolder.setContext(context);
        securityContextRepository.saveContext(context, httpRequest, httpResponse);
    }

    @PostMapping("/web/logout")
    public String logout(HttpServletRequest request, HttpServletResponse response) {
        HttpSession session = request.getSession(false);
        if (session != null) {
            Object refreshToken = session.getAttribute(REFRESH_TOKEN_ATTRIBUTE);
            if (refreshToken instanceof String token) {
                auth.logout(token);
            }
            session.invalidate();
        }
        SecurityContextHolder.clearContext();
        return "redirect:/login?logout";
    }

    public record BrowserLoginRequest(@NotBlank String idToken) {
    }

    public record WebUserPrincipal(UUID id, String email, String name)
            implements Serializable, UserIdPrincipal {
        @Override
        public UUID userId() {
            return id;
        }
    }
}
