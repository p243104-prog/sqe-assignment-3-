package com.voyara.travel.web;

import com.voyara.travel.dto.Forms.BookingForm;
import com.voyara.travel.entity.Booking;
import com.voyara.travel.entity.Departure;
import com.voyara.travel.entity.TravelPackage;
import com.voyara.travel.entity.User;
import com.voyara.travel.service.BookingService;
import com.voyara.travel.service.BookingService.Quote;
import com.voyara.travel.service.CatalogService;
import com.voyara.travel.service.UserService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.security.Principal;

@Controller
@RequestMapping("/booking")
public class BookingController {

    private final BookingService bookings;
    private final CatalogService catalog;
    private final UserService users;

    public BookingController(BookingService bookings, CatalogService catalog, UserService users) {
        this.bookings = bookings;
        this.catalog = catalog;
        this.users = users;
    }

    @GetMapping("/new")
    public String checkout(@RequestParam Long packageId, @RequestParam Long departureId,
                           @RequestParam(defaultValue = "1") int adults,
                           @RequestParam(defaultValue = "0") int children,
                           Principal principal, Model model, RedirectAttributes redirect) {
        TravelPackage pkg = catalog.packageById(packageId);
        Departure departure = catalog.allDepartures(packageId).stream()
                .filter(d -> d.getId().equals(departureId))
                .findFirst()
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        Quote quote;
        try {
            quote = bookings.quote(packageId, departureId, adults, children);
        } catch (IllegalArgumentException e) {
            redirect.addFlashAttribute("error", e.getMessage());
            return "redirect:/packages/" + pkg.getSlug();
        }
        if (!quote.bookable()) {
            redirect.addFlashAttribute("error", quote.message());
            return "redirect:/packages/" + pkg.getSlug();
        }

        BookingForm form = new BookingForm();
        form.setPackageId(packageId);
        form.setDepartureId(departureId);
        form.setAdults(adults);
        form.setChildren(children);
        User user = users.byEmail(principal.getName());
        form.setContactEmail(user.getEmail() == null ? "" : user.getEmail());
        form.setContactPhone(user.getPhone() == null ? "" : user.getPhone());
        for (int i = 0; i < adults + children; i++) {
            form.getTravelers().add(new com.voyara.travel.dto.Forms.TravelerForm());
        }

        model.addAttribute("pkg", pkg);
        model.addAttribute("departure", departure);
        model.addAttribute("quote", quote);
        model.addAttribute("form", form);
        return "booking/form";
    }

    @PostMapping("/create")
    public String create(@Valid @ModelAttribute("form") BookingForm form, BindingResult result,
                         Principal principal, Model model, RedirectAttributes redirect) {
        TravelPackage pkg = catalog.packageById(form.getPackageId());
        if (result.hasErrors()) {
            return reRenderCheckout(form, pkg, model, null);
        }
        try {
            Booking booking = bookings.create(users.byEmail(principal.getName()), form);
            redirect.addFlashAttribute("success", "Booking " + booking.getReference()
                    + " created - complete your payment to confirm it.");
            return "redirect:/booking/" + booking.getReference();
        } catch (IllegalArgumentException e) {
            return reRenderCheckout(form, pkg, model, e.getMessage());
        }
    }

    private String reRenderCheckout(BookingForm form, TravelPackage pkg, Model model, String message) {
        Departure departure = catalog.allDepartures(form.getPackageId()).stream()
                .filter(d -> d.getId().equals(form.getDepartureId()))
                .findFirst()
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        Quote quote;
        try {
            quote = bookings.quote(form.getPackageId(), form.getDepartureId(), form.getAdults(), form.getChildren());
        } catch (IllegalArgumentException e) {
            quote = null;
        }
        model.addAttribute("pkg", pkg);
        model.addAttribute("departure", departure);
        model.addAttribute("quote", quote);
        model.addAttribute("form", form);
        if (message != null) {
            model.addAttribute("error", message);
        }
        return "booking/form";
    }

    @GetMapping("/{reference}")
    public String detail(@PathVariable String reference, Principal principal, Model model,
                         RedirectAttributes redirect) {
        User user = users.byEmail(principal.getName());
        boolean isAdmin = principal != null && isAdminPrincipal(principal);
        try {
            Booking booking = bookings.byReferenceForUser(reference, user, isAdmin);
            model.addAttribute("booking", booking);
            model.addAttribute("payments", bookings.paymentsFor(booking.getId()));
            model.addAttribute("paymentForm", new com.voyara.travel.dto.Forms.PaymentForm());
            model.addAttribute("reviewForm", new com.voyara.travel.dto.Forms.TestimonialForm());
            return "booking/detail";
        } catch (IllegalArgumentException e) {
            redirect.addFlashAttribute("error", e.getMessage());
            return "redirect:/account/bookings";
        }
    }

    @PostMapping("/{reference}/payment")
    public String submitPayment(@PathVariable String reference,
                                @Valid @ModelAttribute com.voyara.travel.dto.Forms.PaymentForm paymentForm,
                                BindingResult result, Principal principal,
                                Model model, RedirectAttributes redirect) {
        if (result.hasErrors()) {
            redirect.addFlashAttribute("error", "Please provide a transaction reference (min 4 characters) and the amount.");
            return "redirect:/booking/" + reference;
        }
        try {
            bookings.submitPayment(reference, users.byEmail(principal.getName()), paymentForm);
            redirect.addFlashAttribute("success", "Payment details submitted - we will verify them with the bank.");
        } catch (IllegalArgumentException | org.springframework.security.access.AccessDeniedException e) {
            redirect.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/booking/" + reference;
    }

    @PostMapping("/{reference}/cancel")
    public String cancel(@PathVariable String reference, Principal principal,
                         RedirectAttributes redirect, HttpServletRequest request) {
        boolean isAdmin = principal != null && isAdminPrincipal(principal);
        try {
            bookings.cancel(reference, users.byEmail(principal.getName()), isAdmin);
            redirect.addFlashAttribute("success", "Booking cancelled. Reserved seats have been released.");
        } catch (IllegalArgumentException | org.springframework.security.access.AccessDeniedException e) {
            redirect.addFlashAttribute("error", e.getMessage());
        }
        String referer = request.getHeader("Referer");
        return "redirect:" + (referer != null && referer.contains("/admin/") ? referer.replaceFirst("^https?://[^/]+", "") : "/account/bookings");
    }

    private boolean isAdminPrincipal(Principal principal) {
        return org.springframework.security.core.context.SecurityContextHolder.getContext()
                .getAuthentication().getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));
    }
}
