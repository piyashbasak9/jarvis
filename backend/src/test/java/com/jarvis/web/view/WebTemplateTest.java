package com.jarvis.web.view;

import com.jarvis.config.SecurityConfig;
import com.jarvis.dashboard.DashboardService;
import com.jarvis.transaction.TransactionDtos;
import com.jarvis.web.common.FormatHelper;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import nz.net.ultraq.thymeleaf.layoutdialect.LayoutDialect;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.context.support.StaticApplicationContext;
import org.springframework.test.context.TestPropertySource;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.mock.web.MockServletContext;
import org.springframework.test.web.servlet.MockMvc;
import org.thymeleaf.context.WebContext;
import org.thymeleaf.spring6.SpringTemplateEngine;
import org.thymeleaf.spring6.expression.ThymeleafEvaluationContext;
import org.thymeleaf.templateresolver.ClassLoaderTemplateResolver;
import org.thymeleaf.web.servlet.JakartaServletWebApplication;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(LoginPageController.class)
@Import(SecurityConfig.class)
@TestPropertySource(properties = "GOOGLE_WEB_CLIENT_ID=test-web-client-id")
class WebTemplateTest {
    @Autowired
    private MockMvc mockMvc;

    @Test
    void servesLoginPageAtRootAndLoginPathWithoutAuthentication() throws Exception {
        mockMvc.perform(get("/"))
                .andExpect(status().isOk())
                .andExpect(content().string(org.hamcrest.Matchers.containsString("Welcome to Jarvis")));
        mockMvc.perform(get("/login"))
                .andExpect(status().isOk())
                .andExpect(content().string(org.hamcrest.Matchers.containsString("Welcome to Jarvis")))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("test-web-client-id")));
        mockMvc.perform(get("/css/jarvis.css"))
                .andExpect(status().isOk());
        mockMvc.perform(get("/dashboard"))
                .andExpect(status().is3xxRedirection())
                .andExpect(header().string("Location", org.hamcrest.Matchers.endsWith("/login")));
    }

    @Test
    void rendersDashboardWithRecentActivity() {
        var transaction = new TransactionDtos.Response(
                UUID.randomUUID(), "EXPENSE", new BigDecimal("250"), "BDT",
                UUID.randomUUID(), null, null, null, null, "Lunch", null,
                Instant.parse("2026-01-01T08:00:00Z"), "MANUAL");
        var overview = new DashboardService.Overview(
                "BDT", new BigDecimal("150000"), new BigDecimal("250"),
                new BigDecimal("38000"), new BigDecimal("12000"),
                new BigDecimal("68.42"), Map.of("BANK", new BigDecimal("150000")),
                List.of(transaction));

        try (var application = new StaticApplicationContext()) {
            application.getBeanFactory().registerSingleton("fmt", new FormatHelper());
            application.refresh();

            var resolver = new ClassLoaderTemplateResolver();
            resolver.setPrefix("templates/");
            resolver.setSuffix(".html");
            resolver.setTemplateMode("HTML");

            var engine = new SpringTemplateEngine();
            engine.setTemplateResolver(resolver);
            engine.addDialect(new LayoutDialect());

            var servletContext = new MockServletContext();
            var exchange = JakartaServletWebApplication.buildApplication(servletContext)
                    .buildExchange(
                            new MockHttpServletRequest(servletContext),
                            new MockHttpServletResponse());
            var context = new WebContext(exchange, Locale.ENGLISH);
            context.setVariable(ThymeleafEvaluationContext.THYMELEAF_EVALUATION_CONTEXT_CONTEXT_VARIABLE_NAME,
                    new ThymeleafEvaluationContext(application, null));
            context.setVariable("overview", overview);
            context.setVariable("timezone", "Asia/Dhaka");
            context.setVariable("hasAccounts", true);

            String html = engine.process("pages/dashboard", context);
            assertTrue(html.contains("৳1,50,000"));
            assertTrue(html.contains("Lunch"));
            assertTrue(html.contains("jarvis-sidebar"));
        }
    }
}
