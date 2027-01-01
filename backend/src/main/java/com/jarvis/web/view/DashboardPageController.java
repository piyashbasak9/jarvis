package com.jarvis.web.view;

import com.jarvis.dashboard.DashboardService;
import com.jarvis.account.AccountService;
import com.jarvis.user.UserRepository;
import java.util.UUID;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.server.ResponseStatusException;

import static org.springframework.http.HttpStatus.NOT_FOUND;

@Controller
public class DashboardPageController {
    private final DashboardService dashboard;
    private final AccountService accounts;
    private final UserRepository users;

    public DashboardPageController(DashboardService dashboard, AccountService accounts, UserRepository users) {
        this.dashboard = dashboard;
        this.accounts = accounts;
        this.users = users;
    }

    @GetMapping("/dashboard")
    public String dashboard(@AuthenticationPrincipal WebAuthController.WebUserPrincipal principal, Model model) {
        UUID userId = principal.id();
        var user = users.findById(userId).orElseThrow(() -> new ResponseStatusException(NOT_FOUND));
        model.addAttribute("overview", dashboard.overview(userId));
        model.addAttribute("hasAccounts", !accounts.list(userId).isEmpty());
        model.addAttribute("timezone", user.getTimezone());
        return "pages/dashboard";
    }
}
