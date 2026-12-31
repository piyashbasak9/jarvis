package com.jarvis.web.view;

import com.jarvis.dashboard.DashboardService;
import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

/** A development-only preview of the dashboard layout using sample values. */
@Controller
@Profile("dev")
public class WebPreviewController {
    @GetMapping("/web-preview")
    public String dashboard(Model model) {
        var overview = new DashboardService.Overview(
                "BDT",
                new BigDecimal("150000"),
                new BigDecimal("250"),
                new BigDecimal("38000"),
                new BigDecimal("12000"),
                new BigDecimal("68.42"),
                Map.of("BANK", new BigDecimal("120000"), "CASH", new BigDecimal("30000")),
                List.of());
        model.addAttribute("overview", overview);
        model.addAttribute("timezone", "Asia/Dhaka");
        return "pages/dashboard";
    }
}
