package com.voyara.travel.web.admin;

import com.voyara.travel.service.StatsService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
@PreAuthorize("hasRole('ADMIN')")
public class AdminDashboardController {

    private final StatsService stats;

    public AdminDashboardController(StatsService stats) {
        this.stats = stats;
    }

    @GetMapping("/admin")
    public String dashboard(Model model) {
        model.addAttribute("data", stats.dashboard());
        return "admin/dashboard";
    }
}
