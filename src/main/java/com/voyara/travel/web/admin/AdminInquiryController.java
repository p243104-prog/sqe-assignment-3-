package com.voyara.travel.web.admin;

import com.voyara.travel.entity.InquiryStatus;
import com.voyara.travel.entity.InquiryType;
import com.voyara.travel.service.InquiryService;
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

@Controller
@RequestMapping("/admin/inquiries")
@PreAuthorize("hasRole('ADMIN')")
public class AdminInquiryController {

    private final InquiryService inquiries;

    public AdminInquiryController(InquiryService inquiries) {
        this.inquiries = inquiries;
    }

    @GetMapping
    public String list(@RequestParam(required = false) String type,
                       @RequestParam(required = false) String status,
                       @RequestParam(defaultValue = "0") int page, Model model) {
        InquiryType typeEnum = null;
        if (type != null && !type.isBlank()) {
            try {
                typeEnum = InquiryType.valueOf(type);
            } catch (IllegalArgumentException ignored) {
                typeEnum = null;
            }
        }
        InquiryStatus statusEnum = null;
        if (status != null && !status.isBlank()) {
            try {
                statusEnum = InquiryStatus.valueOf(status);
            } catch (IllegalArgumentException ignored) {
                statusEnum = null;
            }
        }
        model.addAttribute("page", inquiries.list(typeEnum, statusEnum, PageRequest.of(Math.max(0, page), 12)));
        model.addAttribute("type", type == null ? "" : type);
        model.addAttribute("status", status == null ? "" : status);
        model.addAttribute("types", InquiryType.values());
        model.addAttribute("statuses", InquiryStatus.values());
        return "admin/inquiries";
    }

    @PostMapping("/{id}")
    public String update(@PathVariable Long id,
                         @RequestParam String status,
                         @RequestParam(required = false) String adminNotes,
                         RedirectAttributes redirect) {
        try {
            InquiryStatus statusEnum = InquiryStatus.valueOf(status);
            inquiries.update(id, statusEnum, adminNotes);
            redirect.addFlashAttribute("success", "Inquiry updated.");
        } catch (IllegalArgumentException e) {
            redirect.addFlashAttribute("error", "Invalid inquiry status.");
        }
        return "redirect:/admin/inquiries";
    }
}
