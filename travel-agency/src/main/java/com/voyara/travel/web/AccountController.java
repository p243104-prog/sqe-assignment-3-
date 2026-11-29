package com.voyara.travel.web;

import com.voyara.travel.dto.Forms.PasswordForm;
import com.voyara.travel.dto.Forms.ProfileForm;
import com.voyara.travel.dto.Forms.TestimonialForm;
import com.voyara.travel.entity.Booking;
import com.voyara.travel.entity.BookingStatus;
import com.voyara.travel.entity.SavedPackage;
import com.voyara.travel.entity.TravelPackage;
import com.voyara.travel.entity.User;
import com.voyara.travel.repository.SavedPackageRepository;
import com.voyara.travel.service.BookingService;
import com.voyara.travel.service.CatalogService;
import com.voyara.travel.service.ContentService;
import com.voyara.travel.service.NotificationService;
import com.voyara.travel.service.UserService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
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

import java.security.Principal;
import java.time.LocalDate;
import java.util.List;

@Controller
@RequestMapping("/account")
public class AccountController {

    private final UserService users;
    private final BookingService bookings;
    private final NotificationService notifications;
    private final CatalogService catalog;
    private final ContentService content;
    private final SavedPackageRepository savedRepo;

    public AccountController(UserService users, BookingService bookings, NotificationService notifications,
                             CatalogService catalog, ContentService content, SavedPackageRepository savedRepo) {
        this.users = users;
        this.bookings = bookings;
        this.notifications = notifications;
        this.catalog = catalog;
        this.content = content;
        this.savedRepo = savedRepo;
    }

    private User currentUser(Principal principal) {
        return users.byEmail(principal.getName());
    }

    @GetMapping
    public String dashboard(Principal principal, Model model) {
        User user = currentUser(principal);
        List<Booking> recent = bookings.forUser(user.getId(), PageRequest.of(0, 4)).getContent();
        long bookingCount = bookings.forUser(user.getId(), PageRequest.of(0, 100)).getTotalElements();
        List<SavedPackage> saved = savedRepo.findByUserIdOrderBySavedAtDesc(user.getId());

        Booking nextTrip = null;
        for (Booking b : bookings.forUser(user.getId(), PageRequest.of(0, 50))) {
            if (b.getStatus() == BookingStatus.CONFIRMED
                    && b.getDeparture().getStartDate().isAfter(LocalDate.now().minusDays(1))) {
                if (nextTrip == null || b.getDeparture().getStartDate().isBefore(nextTrip.getDeparture().getStartDate())) {
                    nextTrip = b;
                }
            }
        }

        model.addAttribute("user", user);
        model.addAttribute("recentBookings", recent);
        model.addAttribute("bookingCount", bookingCount);
        model.addAttribute("savedCount", saved.size());
        model.addAttribute("notifications", notifications.recent(user));
        model.addAttribute("nextTrip", nextTrip);
        return "account/dashboard";
    }

    @GetMapping("/profile")
    public String profile(Principal principal, Model model) {
        model.addAttribute("user", currentUser(principal));
        model.addAttribute("profileForm", new ProfileForm());
        model.addAttribute("passwordForm", new PasswordForm());
        return "account/profile";
    }

    @PostMapping("/profile")
    public String updateProfile(@Valid @ModelAttribute ProfileForm form, BindingResult result,
                                Principal principal, RedirectAttributes redirect) {
        if (result.hasErrors()) {
            redirect.addFlashAttribute("error", "Please check the highlighted fields.");
            return "redirect:/account/profile";
        }
        users.updateProfile(currentUser(principal), form);
        redirect.addFlashAttribute("success", "Profile updated.");
        return "redirect:/account/profile";
    }

    @PostMapping("/password")
    public String changePassword(@Valid @ModelAttribute PasswordForm form, BindingResult result,
                                 Principal principal, RedirectAttributes redirect) {
        if (result.hasErrors()) {
            redirect.addFlashAttribute("error", "New password must be at least 8 characters.");
            return "redirect:/account/profile";
        }
        try {
            users.changePassword(currentUser(principal), form);
            redirect.addFlashAttribute("success", "Password changed.");
        } catch (IllegalArgumentException e) {
            redirect.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/account/profile";
    }

    @GetMapping("/bookings")
    public String bookings(@RequestParam(defaultValue = "0") int page, Principal principal, Model model) {
        User user = currentUser(principal);
        model.addAttribute("user", user);
        model.addAttribute("bookings", bookings.forUser(user.getId(), PageRequest.of(Math.max(0, page), 8)));
        return "account/bookings";
    }

    @GetMapping("/saved")
    public String saved(Principal principal, Model model) {
        User user = currentUser(principal);
        model.addAttribute("user", user);
        model.addAttribute("saved", savedRepo.findByUserIdOrderBySavedAtDesc(user.getId()));
        return "account/saved";
    }

    @PostMapping("/saved/{packageId}")
    public String toggleSaved(@PathVariable Long packageId, Principal principal,
                              jakarta.servlet.http.HttpServletRequest request,
                              RedirectAttributes redirect) {
        User user = currentUser(principal);
        TravelPackage pkg = catalog.packageById(packageId);
        var existing = savedRepo.findByUserIdAndTravelPackageId(user.getId(), pkg.getId());
        if (existing.isPresent()) {
            savedRepo.delete(existing.get());
            redirect.addFlashAttribute("success", "Removed from your saved trips.");
        } else {
            SavedPackage s = new SavedPackage();
            s.setUser(user);
            s.setTravelPackage(pkg);
            savedRepo.save(s);
            redirect.addFlashAttribute("success", "Saved to your trips.");
        }
        String referer = request.getHeader("Referer");
        return "redirect:" + (referer != null && referer.contains("/packages") ? "/packages" : "/account/saved");
    }

    @PostMapping("/notifications/read")
    public String markRead(Principal principal, RedirectAttributes redirect) {
        notifications.markAllRead(currentUser(principal));
        redirect.addFlashAttribute("success", "All notifications marked as read.");
        return "redirect:/account";
    }

    @PostMapping("/bookings/{reference}/review")
    public String review(@PathVariable String reference,
                         @Valid @ModelAttribute TestimonialForm form, BindingResult result,
                         Principal principal, RedirectAttributes redirect) {
        User user = currentUser(principal);
        try {
            Booking booking = bookings.byReferenceForUser(reference, user, false);
            if (!(booking.getStatus() == BookingStatus.CONFIRMED || booking.getStatus() == BookingStatus.COMPLETED)) {
                throw new IllegalArgumentException("You can review trips once they are confirmed.");
            }
            content.submit(user, booking, form);
            redirect.addFlashAttribute("success", "Thank you! Your review is awaiting moderation.");
        } catch (IllegalArgumentException e) {
            redirect.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/booking/" + reference;
    }
}
