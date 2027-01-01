package com.jarvis.web.view;

import com.jarvis.account.AccountService;
import jakarta.validation.Valid;
import java.util.UUID;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class AccountsPageController {
    private final AccountService accounts;

    public AccountsPageController(AccountService accounts) {
        this.accounts = accounts;
    }

    @GetMapping("/accounts")
    public String accounts(@AuthenticationPrincipal WebAuthController.WebUserPrincipal principal, Model model) {
        populate(principal.id(), model);
        return "pages/accounts";
    }

    @PostMapping("/accounts")
    public String create(
            @AuthenticationPrincipal WebAuthController.WebUserPrincipal principal,
            @Valid @ModelAttribute("accountForm") AccountForm form,
            BindingResult binding,
            Model model,
            RedirectAttributes redirect) {
        UUID userId = principal.id();
        if (binding.hasErrors()) {
            populate(userId, model);
            return "pages/accounts";
        }
        try {
            accounts.create(userId, form.toRequest());
            redirect.addFlashAttribute("success", "Account added.");
            return "redirect:/accounts";
        } catch (IllegalArgumentException ex) {
            binding.reject("account.invalid", ex.getMessage());
            populate(userId, model);
            return "pages/accounts";
        }
    }

    private void populate(UUID userId, Model model) {
        model.addAttribute("accounts", accounts.list(userId));
        if (!model.containsAttribute("accountForm")) {
            model.addAttribute("accountForm", new AccountForm());
        }
    }
}
