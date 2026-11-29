package com.voyara.travel.web.admin;

import com.voyara.travel.service.UserService;
import org.springframework.data.domain.PageRequest;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.security.Principal;

@Controller
@RequestMapping("/admin/users")
@PreAuthorize("hasRole('ADMIN')")
public class AdminUserController {

    private final UserService users;

    public AdminUserController(UserService users) {
        this.users = users;
    }

    @GetMapping
    public String list(@RequestParam(defaultValue = "0") int page, Model model) {
        model.addAttribute("page", users.all(PageRequest.of(Math.max(0, page), 15)));
        return "admin/users";
    }

    @PostMapping("/{id}/toggle")
    public String toggle(@PathVariable Long id, Principal principal, RedirectAttributes redirect) {
        var target = users.byId(id);
        if (target.getEmail().equalsIgnoreCase(principal.getName())) {
            redirect.addFlashAttribute("error", "You cannot disable your own account.");
            return "redirect:/admin/users";
        }
        users.setEnabled(id, !target.isEnabled());
        redirect.addFlashAttribute("success", "Account updated.");
        return "redirect:/admin/users";
    }

    @PostMapping("/{id}/role")
    public String role(@PathVariable Long id, @RequestParam String roleName,
                       Principal principal, RedirectAttributes redirect) {
        var target = users.byId(id);
        if (target.getEmail().equalsIgnoreCase(principal.getName())) {
            redirect.addFlashAttribute("error", "You cannot change your own role.");
            return "redirect:/admin/users";
        }
        try {
            users.setRole(id, roleName);
            redirect.addFlashAttribute("success", "Role updated.");
        } catch (IllegalArgumentException e) {
            redirect.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/admin/users";
    }
}
