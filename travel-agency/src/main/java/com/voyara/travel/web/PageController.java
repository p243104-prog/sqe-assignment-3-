package com.voyara.travel.web;

import com.voyara.travel.service.ContentService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class PageController {

    private final ContentService content;

    public PageController(ContentService content) {
        this.content = content;
    }

    @GetMapping("/about")
    public String about(Model model) {
        model.addAttribute("destinations", content.recent(3));
        return "about";
    }

    @GetMapping("/faqs")
    public String faqs(Model model) {
        model.addAttribute("faqs", content.activeFaqs());
        return "faqs";
    }

    @GetMapping("/contact")
    public String contact(Model model) {
        model.addAttribute("form", new com.voyara.travel.dto.Forms.InquiryForm());
        return "contact";
    }

    @GetMapping("/custom-trip")
    public String customTrip(Model model) {
        model.addAttribute("form", new com.voyara.travel.dto.Forms.InquiryForm());
        return "custom-trip";
    }

    @GetMapping("/login")
    public String login(@RequestParam(required = false) String error,
                        @RequestParam(required = false) String registered,
                        Model model) {
        model.addAttribute("loginError", error != null);
        model.addAttribute("registered", registered != null);
        model.addAttribute("signedOut", false);
        return "login";
    }
}
