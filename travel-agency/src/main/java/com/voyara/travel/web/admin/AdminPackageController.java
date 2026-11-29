package com.voyara.travel.web.admin;

import com.voyara.travel.dto.AdminForms.DepartureRowForm;
import com.voyara.travel.dto.AdminForms.ItineraryDayForm;
import com.voyara.travel.dto.AdminForms.PackageForm;
import com.voyara.travel.entity.Departure;
import com.voyara.travel.entity.TravelPackage;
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

import java.util.ArrayList;

@Controller
@RequestMapping("/admin/packages")
@PreAuthorize("hasRole('ADMIN')")
public class AdminPackageController {

    private final CatalogService catalog;

    public AdminPackageController(CatalogService catalog) {
        this.catalog = catalog;
    }

    @GetMapping
    public String list(@RequestParam(defaultValue = "0") int page, Model model) {
        model.addAttribute("page", catalog.allPackages(PageRequest.of(Math.max(0, page), 12)));
        return "admin/packages";
    }

    @GetMapping("/new")
    public String createForm(Model model) {
        PackageForm form = new PackageForm();
        for (int i = 0; i < 3; i++) {
            ItineraryDayForm day = new ItineraryDayForm();
            day.setDayNumber(i + 1);
            form.getItinerary().add(day);
        }
        for (int i = 0; i < 2; i++) {
            form.getDepartures().add(new DepartureRowForm());
        }
        model.addAttribute("form", form);
        fillSelects(model);
        return "admin/package-form";
    }

    @GetMapping("/{id}/edit")
    public String editForm(@PathVariable Long id, Model model) {
        TravelPackage p = catalog.packageById(id);
        PackageForm form = new PackageForm();
        form.setId(p.getId());
        form.setTitle(p.getTitle());
        form.setSlug(p.getSlug());
        form.setDestinationId(p.getDestination().getId());
        form.setCategoryId(p.getCategory().getId());
        form.setSummary(p.getSummary());
        form.setDescription(p.getDescription());
        form.setDurationDays(p.getDurationDays());
        form.setDurationNights(p.getDurationNights());
        form.setBasePrice(p.getBasePrice());
        form.setChildDiscountPercent(p.getChildDiscountPercent());
        form.setMaxGroupSize(p.getMaxGroupSize());
        form.setCardImageUrl(p.getCardImageUrl());
        form.setHeroImageUrl(p.getHeroImageUrl());
        form.setIncludes(p.getIncludes());
        form.setExcludes(p.getExcludes());
        form.setFeatured(p.isFeatured());
        form.setActive(p.isActive());

        form.getItinerary().clear();
        for (var day : p.getItinerary()) {
            ItineraryDayForm row = new ItineraryDayForm();
            row.setDayNumber(day.getDayNumber());
            row.setTitle(day.getTitle());
            row.setDescription(day.getDescription());
            form.getItinerary().add(row);
        }
        if (form.getItinerary().isEmpty()) {
            ItineraryDayForm day = new ItineraryDayForm();
            day.setDayNumber(1);
            form.getItinerary().add(day);
        }

        form.getDepartures().clear();
        for (Departure d : catalog.allDepartures(p.getId())) {
            DepartureRowForm row = new DepartureRowForm();
            row.setId(d.getId());
            row.setStartDate(d.getStartDate());
            row.setEndDate(d.getEndDate());
            row.setSeatsTotal(d.getSeatsTotal());
            row.setPriceOverride(d.getPriceOverride() == null ? "" : d.getPriceOverride().toPlainString());
            form.getDepartures().add(row);
        }
        if (form.getDepartures().isEmpty()) {
            form.getDepartures().add(new DepartureRowForm());
        }

        StringBuilder gallery = new StringBuilder();
        for (var img : p.getImages()) {
            if (gallery.length() > 0) {
                gallery.append('\n');
            }
            gallery.append(img.getUrl());
        }
        form.setGalleryUrls(gallery.toString());

        model.addAttribute("form", form);
        fillSelects(model);
        return "admin/package-form";
    }

    @PostMapping
    public String save(@Valid @ModelAttribute("form") PackageForm form, BindingResult result,
                       Model model, RedirectAttributes redirect) {
        if (result.hasErrors()) {
            fillSelects(model);
            return "admin/package-form";
        }
        try {
            catalog.savePackage(form);
            redirect.addFlashAttribute("success", "Package saved.");
        } catch (IllegalArgumentException e) {
            model.addAttribute("error", e.getMessage());
            fillSelects(model);
            return "admin/package-form";
        } catch (DataIntegrityViolationException e) {
            model.addAttribute("error", "A package with this title/slug already exists.");
            fillSelects(model);
            return "admin/package-form";
        }
        return "redirect:/admin/packages";
    }

    @PostMapping("/{id}/toggle")
    public String toggle(@PathVariable Long id, RedirectAttributes redirect) {
        catalog.togglePackage(id);
        redirect.addFlashAttribute("success", "Package visibility updated.");
        return "redirect:/admin/packages";
    }

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable Long id, RedirectAttributes redirect) {
        try {
            catalog.deletePackage(id);
            redirect.addFlashAttribute("success", "Package deleted.");
        } catch (DataIntegrityViolationException e) {
            redirect.addFlashAttribute("error", "This package has bookings or saved items attached - deactivate it instead.");
        }
        return "redirect:/admin/packages";
    }

    private void fillSelects(Model model) {
        model.addAttribute("destinations", catalog.allDestinations(PageRequest.of(0, 100)).getContent());
        model.addAttribute("categories", catalog.allCategories());
    }
}
