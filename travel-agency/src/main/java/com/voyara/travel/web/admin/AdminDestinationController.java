package com.voyara.travel.web.admin;

import com.voyara.travel.dto.AdminForms.DestinationForm;
import com.voyara.travel.entity.Destination;
import com.voyara.travel.service.CatalogService;
import jakarta.validation.Valid;
import org.springframework.dao.DataIntegrityViolationException;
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
@RequestMapping("/admin/destinations")
@PreAuthorize("hasRole('ADMIN')")
public class AdminDestinationController {

    private final CatalogService catalog;

    public AdminDestinationController(CatalogService catalog) {
        this.catalog = catalog;
    }

    @GetMapping
    public String list(@RequestParam(defaultValue = "0") int page, Model model) {
        model.addAttribute("page", catalog.allDestinations(PageRequest.of(Math.max(0, page), 12)));
        return "admin/destinations";
    }

    @GetMapping("/new")
    public String createForm(Model model) {
        model.addAttribute("form", new DestinationForm());
        return "admin/destination-form";
    }

    @GetMapping("/{id}/edit")
    public String editForm(@PathVariable Long id, Model model) {
        Destination d = catalog.destination(id);
        DestinationForm form = new DestinationForm();
        form.setId(d.getId());
        form.setName(d.getName());
        form.setSlug(d.getSlug());
        form.setCountry(d.getCountry());
        form.setContinent(d.getContinent());
        form.setSummary(d.getSummary());
        form.setDescription(d.getDescription());
        form.setCardImageUrl(d.getCardImageUrl());
        form.setHeroImageUrl(d.getHeroImageUrl());
        form.setBestSeason(d.getBestSeason());
        form.setLanguage(d.getLanguage());
        form.setCurrency(d.getCurrency());
        form.setFeatured(d.isFeatured());
        form.setActive(d.isActive());
        StringBuilder gallery = new StringBuilder();
        for (var img : d.getImages()) {
            if (gallery.length() > 0) {
                gallery.append('\n');
            }
            gallery.append(img.getUrl());
        }
        form.setGalleryUrls(gallery.toString());
        model.addAttribute("form", form);
        return "admin/destination-form";
    }

    @PostMapping
    public String save(@Valid @ModelAttribute("form") DestinationForm form, BindingResult result,
                       Model model, RedirectAttributes redirect) {
        if (result.hasErrors()) {
            return "admin/destination-form";
        }
        try {
            catalog.saveDestination(form);
            redirect.addFlashAttribute("success", "Destination saved.");
        } catch (Exception e) {
            model.addAttribute("error", e.getMessage());
            return "admin/destination-form";
        }
        return "redirect:/admin/destinations";
    }

    @PostMapping("/{id}/toggle")
    public String toggle(@PathVariable Long id, RedirectAttributes redirect) {
        catalog.toggleDestination(id);
        redirect.addFlashAttribute("success", "Destination visibility updated.");
        return "redirect:/admin/destinations";
    }

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable Long id, RedirectAttributes redirect) {
        try {
            catalog.deleteDestination(id);
            redirect.addFlashAttribute("success", "Destination deleted.");
        } catch (DataIntegrityViolationException e) {
            redirect.addFlashAttribute("error", "This destination still has packages attached - remove them first.");
        }
        return "redirect:/admin/destinations";
    }
}
