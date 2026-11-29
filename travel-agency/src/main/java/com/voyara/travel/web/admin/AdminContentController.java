package com.voyara.travel.web.admin;

import com.voyara.travel.dto.AdminForms.BlogForm;
import com.voyara.travel.dto.AdminForms.FaqForm;
import com.voyara.travel.service.ContentService;
import jakarta.validation.Valid;
import org.springframework.data.domain.PageRequest;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin")
@PreAuthorize("hasRole('ADMIN')")
public class AdminContentController {

    private final ContentService content;

    public AdminContentController(ContentService content) {
        this.content = content;
    }

    // ---------------- blog ----------------

    @GetMapping("/blog")
    public String blog(@RequestParam(defaultValue = "0") int page, Model model) {
        model.addAttribute("page", content.allPosts(PageRequest.of(Math.max(0, page), 12)));
        return "admin/blog";
    }

    @GetMapping("/blog/new")
    public String blogNew(Model model) {
        model.addAttribute("form", new BlogForm());
        return "admin/blog-form";
    }

    @GetMapping("/blog/{id}/edit")
    public String blogEdit(@PathVariable Long id, Model model) {
        var p = content.postById(id);
        BlogForm form = new BlogForm();
        form.setId(p.getId());
        form.setTitle(p.getTitle());
        form.setSlug(p.getSlug());
        form.setCategory(p.getCategory());
        form.setExcerpt(p.getExcerpt());
        form.setContent(p.getContent());
        form.setCoverImageUrl(p.getCoverImageUrl());
        form.setAuthorName(p.getAuthorName());
        form.setPublished(p.isPublished());
        model.addAttribute("form", form);
        return "admin/blog-form";
    }

    @PostMapping("/blog")
    public String blogSave(@Valid @ModelAttribute("form") BlogForm form, BindingResult result, Model model) {
        if (result.hasErrors()) {
            return "admin/blog-form";
        }
        try {
            content.savePost(form);
        } catch (Exception e) {
            model.addAttribute("error", e.getMessage());
            return "admin/blog-form";
        }
        return "redirect:/admin/blog";
    }

    @PostMapping("/blog/{id}/toggle")
    public String blogToggle(@PathVariable Long id, RedirectAttributes redirect) {
        content.togglePost(id);
        redirect.addFlashAttribute("success", "Publication state updated.");
        return "redirect:/admin/blog";
    }

    @PostMapping("/blog/{id}/delete")
    public String blogDelete(@PathVariable Long id, RedirectAttributes redirect) {
        content.deletePost(id);
        redirect.addFlashAttribute("success", "Article deleted.");
        return "redirect:/admin/blog";
    }

    // ---------------- faqs ----------------

    @GetMapping("/faqs")
    public String faqs(Model model) {
        model.addAttribute("faqs", content.allFaqs());
        model.addAttribute("form", new FaqForm());
        return "admin/faqs";
    }

    @PostMapping("/faqs")
    public String faqSave(@Valid @ModelAttribute("form") FaqForm form, BindingResult result,
                          Model model, RedirectAttributes redirect) {
        if (result.hasErrors()) {
            model.addAttribute("faqs", content.allFaqs());
            return "admin/faqs";
        }
        content.saveFaq(form);
        redirect.addFlashAttribute("success", "FAQ saved.");
        return "redirect:/admin/faqs";
    }

    @PostMapping("/faqs/{id}/delete")
    public String faqDelete(@PathVariable Long id, RedirectAttributes redirect) {
        content.deleteFaq(id);
        redirect.addFlashAttribute("success", "FAQ deleted.");
        return "redirect:/admin/faqs";
    }

    // ---------------- testimonials ----------------

    @GetMapping("/testimonials")
    public String testimonials(@RequestParam(defaultValue = "0") int page, Model model) {
        model.addAttribute("page", content.all(PageRequest.of(Math.max(0, page), 12)));
        return "admin/testimonials";
    }

    @PostMapping("/testimonials/{id}/approve")
    public String approve(@PathVariable Long id, @RequestParam boolean value, RedirectAttributes redirect) {
        content.setApproved(id, value);
        redirect.addFlashAttribute("success", value ? "Review published." : "Review unpublished.");
        return "redirect:/admin/testimonials";
    }

    @PostMapping("/testimonials/{id}/delete")
    public String testimonialDelete(@PathVariable Long id, RedirectAttributes redirect) {
        content.deleteTestimonial(id);
        redirect.addFlashAttribute("success", "Review deleted.");
        return "redirect:/admin/testimonials";
    }

    // ---------------- subscribers ----------------

    @GetMapping("/subscribers")
    public String subscribers(@RequestParam(defaultValue = "0") int page, Model model) {
        model.addAttribute("page", content.subscriberPage(PageRequest.of(Math.max(0, page), 20)));
        return "admin/subscribers";
    }
}
