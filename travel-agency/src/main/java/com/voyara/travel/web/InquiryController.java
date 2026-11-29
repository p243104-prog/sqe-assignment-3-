package com.voyara.travel.web;

import com.voyara.travel.dto.Forms.InquiryForm;
import com.voyara.travel.entity.InquiryType;
import com.voyara.travel.service.ContentService;
import com.voyara.travel.service.InquiryService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class InquiryController {

    private final InquiryService inquiries;
    private final ContentService content;

    public InquiryController(InquiryService inquiries, ContentService content) {
        this.inquiries = inquiries;
        this.content = content;
    }

    @PostMapping("/contact")
    public String contact(@Valid @ModelAttribute("form") InquiryForm form, BindingResult result,
                          RedirectAttributes redirect) {
        if (result.hasErrors()) {
            redirect.addFlashAttribute("org.springframework.validation.BindingResult.form", result);
            redirect.addFlashAttribute("form", form);
            redirect.addFlashAttribute("error", "Please check the highlighted fields.");
            return "redirect:/contact";
        }
        inquiries.create(form, InquiryType.CONTACT);
        redirect.addFlashAttribute("success", "Thank you! Your message reached our team - we reply within one business day.");
        return "redirect:/contact";
    }

    @PostMapping("/custom-trip")
    public String customTrip(@Valid @ModelAttribute("form") InquiryForm form, BindingResult result,
                             RedirectAttributes redirect) {
        if (result.hasErrors()) {
            redirect.addFlashAttribute("org.springframework.validation.BindingResult.form", result);
            redirect.addFlashAttribute("form", form);
            redirect.addFlashAttribute("error", "Please check the highlighted fields.");
            return "redirect:/custom-trip";
        }
        inquiries.create(form, InquiryType.CUSTOM_TRIP);
        redirect.addFlashAttribute("success", "Your custom trip request is in. A route sketch arrives within 72 hours.");
        return "redirect:/custom-trip";
    }

    @PostMapping("/newsletter")
    public String newsletter(@RequestParam String email, RedirectAttributes redirect) {
        boolean created = content.subscribe(email);
        redirect.addFlashAttribute("success", created
                ? "Welcome aboard! You are on the list."
                : "You are already subscribed - see you in the next issue.");
        return "redirect:/";
    }
}
