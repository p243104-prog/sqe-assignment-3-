package com.voyara.travel.service;

import com.voyara.travel.dto.Forms.BookingForm;
import com.voyara.travel.dto.Forms.PaymentForm;
import com.voyara.travel.dto.Forms.TravelerForm;
import com.voyara.travel.entity.Booking;
import com.voyara.travel.entity.BookingStatus;
import com.voyara.travel.entity.Departure;
import com.voyara.travel.entity.Payment;
import com.voyara.travel.entity.PaymentStatus;
import com.voyara.travel.entity.TravelPackage;
import com.voyara.travel.entity.Traveler;
import com.voyara.travel.entity.TravelerType;
import com.voyara.travel.entity.User;
import com.voyara.travel.repository.BookingRepository;
import com.voyara.travel.repository.DepartureRepository;
import com.voyara.travel.repository.PaymentRepository;
import com.voyara.travel.repository.TravelPackageRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.security.SecureRandom;
import java.time.LocalDate;
import java.time.Year;
import java.util.List;
import java.util.Set;

/**
 * Booking lifecycle. Key guarantees:
 * - prices are ALWAYS computed on the server from package/departure data (never trusted from the browser)
 * - seats are reserved atomically-ish at creation and released on cancellation
 * - payments are manual (bank transfer) and verified by an admin; success is never simulated
 */
@Service
public class BookingService {

    private static final BigDecimal TAX_RATE = new BigDecimal("0.05");
    private static final SecureRandom RANDOM = new SecureRandom();

    private static final Set<BookingStatus> CANCELLABLE = Set.of(
            BookingStatus.PENDING, BookingStatus.AWAITING_PAYMENT, BookingStatus.PAYMENT_SUBMITTED,
            BookingStatus.REJECTED, BookingStatus.CONFIRMED);

    private final BookingRepository bookings;
    private final PaymentRepository payments;
    private final TravelPackageRepository packages;
    private final DepartureRepository departures;
    private final NotificationService notifications;

    public BookingService(BookingRepository bookings,
                          PaymentRepository payments,
                          TravelPackageRepository packages,
                          DepartureRepository departures,
                          NotificationService notifications) {
        this.bookings = bookings;
        this.payments = payments;
        this.packages = packages;
        this.departures = departures;
        this.notifications = notifications;
    }

    /** Authoritative price quote. */
    public record Quote(BigDecimal unitAdult, BigDecimal unitChild, BigDecimal subtotal, BigDecimal taxes,
                        BigDecimal total, int seatsLeft, boolean bookable, String message) {
    }

    @Transactional(readOnly = true)
    public Quote quote(Long packageId, Long departureId, int adults, int children) {
        TravelPackage p = packages.findById(packageId)
                .orElseThrow(() -> new IllegalArgumentException("Package not found."));
        Departure d = departures.findById(departureId)
                .orElseThrow(() -> new IllegalArgumentException("Departure not found."));
        if (!d.getTravelPackage().getId().equals(packageId)) {
            throw new IllegalArgumentException("Selected departure does not belong to this package.");
        }
        if (adults < 1 || adults > 20 || children < 0 || children > 20) {
            throw new IllegalArgumentException("Invalid number of travelers.");
        }

        int seatsLeft = d.getSeatsLeft();
        boolean future = d.getStartDate().isAfter(LocalDate.now().minusDays(1));

        BigDecimal unitAdult = d.getPriceOverride() != null ? d.getPriceOverride() : p.getBasePrice();
        BigDecimal unitChild = unitAdult
                .multiply(BigDecimal.valueOf(100L - p.getChildDiscountPercent()))
                .divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);

        BigDecimal subtotal = unitAdult.multiply(BigDecimal.valueOf(adults))
                .add(unitChild.multiply(BigDecimal.valueOf(children)));
        BigDecimal taxes = subtotal.multiply(TAX_RATE).setScale(2, RoundingMode.HALF_UP);
        BigDecimal total = subtotal.add(taxes);

        String message = null;
        if (!p.isActive()) {
            message = "This package is currently unavailable.";
        } else if (!future) {
            message = "This departure has already started.";
        } else if (seatsLeft < adults + children) {
            message = "Only " + seatsLeft + " seat(s) left on this departure.";
        }

        boolean bookable = message == null;
        return new Quote(unitAdult, unitChild, subtotal, taxes, total, seatsLeft, bookable, message);
    }

    @Transactional
    public Booking create(User user, BookingForm form) {
        Quote q = quote(form.getPackageId(), form.getDepartureId(), form.getAdults(), form.getChildren());
        if (!q.bookable()) {
            throw new IllegalArgumentException(q.message() != null ? q.message() : "This departure is no longer available.");
        }

        int adultCount = 0;
        int childCount = 0;
        for (TravelerForm tf : form.getTravelers()) {
            if (tf.getFullName() == null || tf.getFullName().isBlank()) {
                throw new IllegalArgumentException("Please provide the full name of every traveler.");
            }
            if (tf.getType() == TravelerType.ADULT) {
                adultCount++;
            } else {
                childCount++;
            }
        }
        if (adultCount != form.getAdults() || childCount != form.getChildren()) {
            throw new IllegalArgumentException("Traveler details do not match the selected adults/children.");
        }

        Departure d = departures.findById(form.getDepartureId()).orElseThrow();
        if (d.getSeatsLeft() < form.getAdults() + form.getChildren()) {
            throw new IllegalArgumentException("Not enough seats left on this departure.");
        }

        Booking b = new Booking();
        b.setReference(nextReference());
        b.setUser(user);
        b.setTravelPackage(d.getTravelPackage());
        b.setDeparture(d);
        b.setAdults(form.getAdults());
        b.setChildren(form.getChildren());
        b.setTravelersCount(form.getAdults() + form.getChildren());
        b.setContactEmail(form.getContactEmail().trim());
        b.setContactPhone(form.getContactPhone().trim());
        b.setSpecialRequests(form.getSpecialRequests());
        b.setUnitAdult(q.unitAdult());
        b.setUnitChild(q.unitChild());
        b.setSubtotal(q.subtotal());
        b.setTaxes(q.taxes());
        b.setTotalAmount(q.total());
        b.setCurrency("USD");
        b.setStatus(BookingStatus.AWAITING_PAYMENT);

        for (TravelerForm tf : form.getTravelers()) {
            Traveler t = new Traveler();
            t.setFullName(tf.getFullName().trim());
            t.setType(tf.getType());
            t.setPassportNumber(tf.getPassportNumber());
            t.setNationality(tf.getNationality());
            b.addTraveler(t);
        }

        // reserve seats
        d.setSeatsBooked(d.getSeatsBooked() + b.getTravelersCount());
        departures.save(d);

        Booking saved = bookings.save(b);
        notifications.notify(user, "Booking received",
                "Booking " + saved.getReference() + " for \"" + saved.getTravelPackage().getTitle()
                        + "\" was created and is awaiting your payment.",
                "/booking/" + saved.getReference());
        return saved;
    }

    private String nextReference() {
        for (int attempt = 0; attempt < 20; attempt++) {
            String candidate = "TA-" + Year.now().getValue() + "-"
                    + String.format("%06d", RANDOM.nextInt(1_000_000));
            if (bookings.findByReference(candidate).isEmpty()) {
                return candidate;
            }
        }
        throw new IllegalStateException("Could not allocate a booking reference.");
    }

    @Transactional(readOnly = true)
    public Booking byReferenceForUser(String reference, User user, boolean isAdmin) {
        Booking b = bookings.findByReference(reference)
                .orElseThrow(() -> new IllegalArgumentException("Booking not found."));
        if (!isAdmin && !b.getUser().getId().equals(user.getId())) {
            throw new AccessDeniedException("This booking belongs to another account.");
        }
        return b;
    }

    @Transactional(readOnly = true)
    public Booking byId(Long id) {
        return bookings.findById(id).orElseThrow(() -> new IllegalArgumentException("Booking not found."));
    }

    @Transactional
    public Booking submitPayment(String reference, User user, PaymentForm form) {
        Booking b = byReferenceForUser(reference, user, false);
        if (!(b.getStatus() == BookingStatus.AWAITING_PAYMENT
                || b.getStatus() == BookingStatus.PAYMENT_SUBMITTED
                || b.getStatus() == BookingStatus.REJECTED)) {
            throw new IllegalArgumentException("This booking is not awaiting payment.");
        }

        Payment p = new Payment();
        p.setBooking(b);
        p.setMethod(com.voyara.travel.entity.PaymentMethod.BANK_TRANSFER);
        p.setAmount(form.getAmount());
        p.setReference(form.getReference().trim());
        p.setStatus(PaymentStatus.SUBMITTED);
        payments.save(p);

        b.setStatus(BookingStatus.PAYMENT_SUBMITTED);
        bookings.save(b);

        notifications.notify(b.getUser(), "Payment submitted",
                "We received the payment details for " + b.getReference() + " and will verify them shortly.",
                "/booking/" + b.getReference());
        return b;
    }

    @Transactional
    public Booking cancel(String reference, User user, boolean isAdmin) {
        Booking b = isAdmin ? bookings.findByReference(reference)
                .orElseThrow(() -> new IllegalArgumentException("Booking not found."))
                : byReferenceForUser(reference, user, false);
        return cancelInternal(b, isAdmin);
    }

    @Transactional
    public Booking cancelById(Long id, boolean isAdmin) {
        Booking b = byId(id);
        return cancelInternal(b, isAdmin);
    }

    private Booking cancelInternal(Booking b, boolean isAdmin) {
        if (!CANCELLABLE.contains(b.getStatus())) {
            throw new IllegalArgumentException("This booking can no longer be cancelled.");
        }
        Departure d = b.getDeparture();
        d.setSeatsBooked(Math.max(0, d.getSeatsBooked() - b.getTravelersCount()));
        departures.save(d);

        b.setStatus(BookingStatus.CANCELLED);
        bookings.save(b);
        notifications.notify(b.getUser(), "Booking cancelled",
                "Booking " + b.getReference() + " was cancelled." + (isAdmin ? "" : " Any verified payment will be reviewed for a refund."),
                "/booking/" + b.getReference());
        return b;
    }

    // ---------- admin actions ----------

    @Transactional
    public void verifyPayment(Long paymentId, User admin, boolean approve, String reason) {
        Payment p = payments.findById(paymentId)
                .orElseThrow(() -> new IllegalArgumentException("Payment not found."));
        if (p.getStatus() != PaymentStatus.SUBMITTED) {
            throw new IllegalArgumentException("This payment has already been processed.");
        }
        Booking b = p.getBooking();
        p.setVerifiedBy(admin);
        p.setVerifiedAt(java.time.LocalDateTime.now());
        if (approve) {
            p.setStatus(PaymentStatus.VERIFIED);
            b.setStatus(BookingStatus.CONFIRMED);
            notifications.notify(b.getUser(), "Booking confirmed",
                    "Your payment for " + b.getReference() + " was verified. Your trip \""
                            + b.getTravelPackage().getTitle() + "\" is confirmed!",
                    "/booking/" + b.getReference());
        } else {
            p.setStatus(PaymentStatus.REJECTED);
            p.setNotes(reason == null ? "Could not match the transaction." : reason);
            b.setStatus(BookingStatus.REJECTED);
            notifications.notify(b.getUser(), "Payment could not be verified",
                    "The payment details for " + b.getReference() + " could not be verified: "
                            + p.getNotes() + " Please check them and submit again, or contact us.",
                    "/booking/" + b.getReference());
        }
        payments.save(p);
        bookings.save(b);
    }

    @Transactional
    public void complete(Long id) {
        Booking b = byId(id);
        if (b.getStatus() != BookingStatus.CONFIRMED) {
            throw new IllegalArgumentException("Only confirmed bookings can be marked as completed.");
        }
        b.setStatus(BookingStatus.COMPLETED);
        bookings.save(b);
        notifications.notify(b.getUser(), "Trip completed",
                "Booking " + b.getReference() + " is complete. We would love to hear your feedback!",
                "/booking/" + b.getReference());
    }

    @Transactional
    public void refund(Long id) {
        Booking b = byId(id);
        if (!(b.getStatus() == BookingStatus.CONFIRMED || b.getStatus() == BookingStatus.COMPLETED)) {
            throw new IllegalArgumentException("Only confirmed/completed bookings can be refunded.");
        }
        b.setStatus(BookingStatus.REFUNDED);
        bookings.save(b);
        notifications.notify(b.getUser(), "Refund processed",
                "Booking " + b.getReference() + " has been refunded via bank transfer.",
                "/booking/" + b.getReference());
    }

    // ---------- queries ----------

    @Transactional(readOnly = true)
    public Page<Booking> forUser(Long userId, Pageable pageable) {
        return bookings.findByUserIdOrderByCreatedAtDesc(userId, pageable);
    }

    @Transactional(readOnly = true)
    public Page<Booking> adminSearch(BookingStatus status, String q, Pageable pageable) {
        String query = (q == null || q.isBlank()) ? null : q.trim();
        return bookings.adminSearch(status, query, PageRequest(pageable));
    }

    private static org.springframework.data.domain.PageRequest PageRequest(Pageable pageable) {
        return org.springframework.data.domain.PageRequest.of(Math.max(0, pageable.getPageNumber()),
                Math.min(Math.max(1, pageable.getPageSize()), 100),
                org.springframework.data.domain.Sort.by(org.springframework.data.domain.Sort.Direction.DESC, "createdAt"));
    }

    @Transactional(readOnly = true)
    public List<Booking> recent(int limit) {
        return bookings.findTop5ByOrderByCreatedAtDesc().subList(0, Math.min(limit, 5));
    }

    @Transactional(readOnly = true)
    public List<Payment> paymentsFor(Long bookingId) {
        return payments.findByBookingIdOrderBySubmittedAtDesc(bookingId);
    }

    @Transactional(readOnly = true)
    public long countByStatus(BookingStatus status) {
        return bookings.countByStatus(status);
    }
}
