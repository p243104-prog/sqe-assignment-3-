package com.voyara.travel.web.admin;

import com.voyara.travel.entity.BookingStatus;
import com.voyara.travel.entity.PaymentStatus;
import com.voyara.travel.entity.User;
import com.voyara.travel.repository.PaymentRepository;
import com.voyara.travel.service.BookingService;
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
@RequestMapping("/admin")
@PreAuthorize("hasRole('ADMIN')")
public class AdminBookingController {

    private final BookingService bookings;
    private final UserService users;
    private final PaymentRepository payments;

    public AdminBookingController(BookingService bookings, UserService users, PaymentRepository payments) {
        this.bookings = bookings;
        this.users = users;
        this.payments = payments;
    }

    @GetMapping("/bookings")
    public String list(@RequestParam(required = false) String status,
                       @RequestParam(required = false) String q,
                       @RequestParam(defaultValue = "0") int page, Model model) {
        BookingStatus statusEnum = parseStatus(status);
        model.addAttribute("page", bookings.adminSearch(statusEnum, q, PageRequest.of(Math.max(0, page), 12)));
        model.addAttribute("status", status == null ? "" : status);
        model.addAttribute("q", q == null ? "" : q);
        model.addAttribute("statuses", BookingStatus.values());
        return "admin/bookings";
    }

    @GetMapping("/bookings/{id}")
    public String detail(@PathVariable Long id, Model model) {
        var booking = bookings.byId(id);
        model.addAttribute("booking", booking);
        model.addAttribute("payments", bookings.paymentsFor(booking.getId()));
        return "admin/booking-detail";
    }

    @PostMapping("/bookings/{id}/cancel")
    public String cancel(@PathVariable Long id, RedirectAttributes redirect) {
        try {
            bookings.cancelById(id, true);
            redirect.addFlashAttribute("success", "Booking cancelled and seats released.");
        } catch (IllegalArgumentException e) {
            redirect.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/admin/bookings/" + id;
    }

    @PostMapping("/bookings/{id}/complete")
    public String complete(@PathVariable Long id, RedirectAttributes redirect) {
        try {
            bookings.complete(id);
            redirect.addFlashAttribute("success", "Booking marked as completed.");
        } catch (IllegalArgumentException e) {
            redirect.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/admin/bookings/" + id;
    }

    @PostMapping("/bookings/{id}/refund")
    public String refund(@PathVariable Long id, RedirectAttributes redirect) {
        try {
            bookings.refund(id);
            redirect.addFlashAttribute("success", "Booking marked as refunded (transfer the refund via your bank).");
        } catch (IllegalArgumentException e) {
            redirect.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/admin/bookings/" + id;
    }

    @PostMapping("/payments/{id}/verify")
    public String verify(@PathVariable Long id,
                         @RequestParam boolean approve,
                         @RequestParam(required = false) String reason,
                         Principal principal, RedirectAttributes redirect) {
        User admin = users.byEmail(principal.getName());
        try {
            bookings.verifyPayment(id, admin, approve, reason);
            redirect.addFlashAttribute("success", approve
                    ? "Payment verified - booking confirmed."
                    : "Payment rejected - the customer has been notified.");
        } catch (IllegalArgumentException e) {
            redirect.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/admin/payments";
    }

    @GetMapping("/payments")
    public String payments(@RequestParam(required = false) String status,
                           @RequestParam(defaultValue = "0") int page, Model model) {
        PaymentStatus statusEnum = parsePaymentStatus(status);
        model.addAttribute("page", statusEnum == null
                ? payments.findAllByOrderBySubmittedAtDesc(PageRequest.of(Math.max(0, page), 15))
                : payments.findByStatusOrderBySubmittedAtDesc(statusEnum, PageRequest.of(Math.max(0, page), 15)));
        model.addAttribute("status", status == null ? "" : status);
        model.addAttribute("statuses", PaymentStatus.values());
        return "admin/payments";
    }

    private static BookingStatus parseStatus(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        try {
            return BookingStatus.valueOf(value);
        } catch (IllegalArgumentException e) {
            return null;
        }
    }

    private static PaymentStatus parsePaymentStatus(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        try {
            return PaymentStatus.valueOf(value);
        } catch (IllegalArgumentException e) {
            return null;
        }
    }
}
