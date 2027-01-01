package com.jarvis.web.view;

import com.jarvis.auth.AuthDtos;
import com.jarvis.auth.AuthService;
import com.jarvis.account.AccountService;
import com.jarvis.config.SecurityConfig;
import com.jarvis.dashboard.DashboardService;
import com.jarvis.user.User;
import com.jarvis.user.UserRepository;
import com.jarvis.web.common.FormatHelper;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.web.context.HttpSessionSecurityContextRepository;
import org.springframework.test.web.servlet.MockMvc;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.springframework.http.MediaType.APPLICATION_JSON;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest({WebAuthController.class, DashboardPageController.class, LoginPageController.class})
@Import({SecurityConfig.class, FormatHelper.class})
class WebAuthControllerTest {
    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private AuthService auth;

    @MockBean
    private DashboardService dashboard;

    @MockBean
    private AccountService accounts;

    @MockBean
    private UserRepository users;

    @Test
    void createsWebSessionAndKeepsApiBearerAuthenticationSeparate() throws Exception {
        UUID userId = UUID.randomUUID();
        when(auth.googleLogin(any())).thenReturn(new AuthDtos.TokenResponse(
                "access-token",
                "refresh-token",
                Instant.now().plusSeconds(900),
                new AuthDtos.UserResponse(userId, "user@example.com", "Jarvis User", null, "BDT", "Asia/Dhaka", (short) 6)));

        var login = mockMvc.perform(post("/web/auth/google")
                        .with(csrf())
                        .contentType(APPLICATION_JSON)
                        .content("{\"idToken\":\"google-id-token\"}"))
                .andExpect(status().isNoContent())
                .andReturn();

        MockHttpSession session = (MockHttpSession) login.getRequest().getSession(false);
        assertNotNull(session);
        assertEquals(30 * 24 * 60 * 60, session.getMaxInactiveInterval());
        SecurityContext context = (SecurityContext) session.getAttribute(
                HttpSessionSecurityContextRepository.SPRING_SECURITY_CONTEXT_KEY);
        assertNotNull(context);
        WebAuthController.WebUserPrincipal principal = assertInstanceOf(
                WebAuthController.WebUserPrincipal.class, context.getAuthentication().getPrincipal());
        assertEquals(userId, principal.id());

        User user = mock(User.class);
        when(user.getTimezone()).thenReturn("Asia/Dhaka");
        when(users.findById(userId)).thenReturn(Optional.of(user));
        when(dashboard.overview(userId)).thenReturn(new DashboardService.Overview(
                "BDT", BigDecimal.ZERO, BigDecimal.ZERO, BigDecimal.ZERO, BigDecimal.ZERO,
                BigDecimal.ZERO, Map.of(), List.of()));
        when(accounts.list(userId)).thenReturn(List.of());
        mockMvc.perform(get("/dashboard").session(session))
                .andExpect(status().isOk());

        mockMvc.perform(get("/login").session(session))
                .andExpect(status().is3xxRedirection())
                .andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl("/dashboard"));

        mockMvc.perform(get("/api/v1/me").session(session))
                .andExpect(status().isUnauthorized());
    }
}
