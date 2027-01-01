package com.jarvis.web.view;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class LoginPageController {
    private final String googleWebClientId;

    public LoginPageController(@Value("${GOOGLE_WEB_CLIENT_ID:}") String googleWebClientId) {
        this.googleWebClientId = googleWebClientId;
    }

    @GetMapping({"/", "/login"})
    public String login(@AuthenticationPrincipal WebAuthController.WebUserPrincipal principal, Model model) {
        if (principal != null) {
            return "redirect:/dashboard";
        }
        model.addAttribute("googleWebClientId", googleWebClientId);
        return "pages/login";
    }
}
