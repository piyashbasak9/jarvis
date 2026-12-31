package com.jarvis.web.view;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class LoginPageController {
    @GetMapping({"/", "/login"})
    public String login() {
        return "pages/login";
    }
}
