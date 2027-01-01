package com.jarvis.web.view;

import com.jarvis.account.AccountService;
import com.jarvis.category.CategoryRepository;
import com.jarvis.transaction.TransactionService;
import com.jarvis.user.UserRepository;
import com.jarvis.web.transaction.TransactionForm;
import jakarta.validation.Valid;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class TransactionsPageController {
    private final TransactionService transactions;
    private final AccountService accounts;
    private final CategoryRepository categories;
    private final UserRepository users;

    public TransactionsPageController(
            TransactionService transactions,
            AccountService accounts,
            CategoryRepository categories,
            UserRepository users) {
        this.transactions = transactions;
        this.accounts = accounts;
        this.categories = categories;
        this.users = users;
    }

    @GetMapping("/transactions")
    public String list(
            @AuthenticationPrincipal WebAuthController.WebUserPrincipal principal,
            @RequestParam(required = false) LocalDate from,
            @RequestParam(required = false) LocalDate to,
            @RequestParam(defaultValue = "0") int page,
            Model model) {
        UUID userId = principal.id();
        ZoneId zone = zone(userId);
        Instant start = from == null ? null : from.atStartOfDay(zone).toInstant();
        Instant end = to == null ? null : to.plusDays(1).atStartOfDay(zone).toInstant().minusNanos(1);

        if (from != null && to != null && from.isAfter(to)) {
            model.addAttribute("error", "The start date must be on or before the end date.");
            model.addAttribute("transactionPage", Page.empty(PageRequest.of(0, 20)));
        } else {
            model.addAttribute("transactionPage", transactions.list(userId, start, end, page, 20));
        }
        model.addAttribute("from", from);
        model.addAttribute("to", to);
        model.addAttribute("timezone", zone.getId());
        return "pages/transactions/list";
    }

    @GetMapping("/transactions/new")
    public String createForm(@AuthenticationPrincipal WebAuthController.WebUserPrincipal principal, Model model) {
        populateForm(principal.id(), model);
        return "pages/transactions/form";
    }

    @PostMapping("/transactions")
    public String create(
            @AuthenticationPrincipal WebAuthController.WebUserPrincipal principal,
            @Valid @ModelAttribute("transactionForm") TransactionForm form,
            BindingResult binding,
            Model model,
            RedirectAttributes redirect) {
        UUID userId = principal.id();
        if (binding.hasErrors()) {
            populateForm(userId, model);
            return "pages/transactions/form";
        }
        try {
            ZoneId zone = zone(userId);
            transactions.create(userId, form.toRequest(zone));
            redirect.addFlashAttribute("success", "Transaction saved.");
            return "redirect:/transactions";
        } catch (IllegalArgumentException ex) {
            binding.reject("transaction.invalid", ex.getMessage());
            populateForm(userId, model);
            return "pages/transactions/form";
        }
    }

    @PostMapping("/transactions/{id}/delete")
    public String delete(
            @AuthenticationPrincipal WebAuthController.WebUserPrincipal principal,
            @PathVariable UUID id,
            RedirectAttributes redirect) {
        transactions.delete(principal.id(), id);
        redirect.addFlashAttribute("success", "Transaction deleted.");
        return "redirect:/transactions";
    }

    private void populateForm(UUID userId, Model model) {
        model.addAttribute("accounts", accounts.list(userId));
        model.addAttribute("categories", categories.findAllByUserIdOrderByTypeAscNameAsc(userId));
        if (!model.containsAttribute("transactionForm")) {
            model.addAttribute("transactionForm", new TransactionForm());
        }
    }

    private ZoneId zone(UUID userId) {
        return users.findById(userId)
                .map(user -> ZoneId.of(user.getTimezone()))
                .orElse(ZoneId.of("Asia/Dhaka"));
    }
}
