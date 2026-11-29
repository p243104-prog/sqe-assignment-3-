package com.voyara.travel.service;

import com.voyara.travel.entity.BookingStatus;
import com.voyara.travel.entity.InquiryStatus;
import com.voyara.travel.entity.PaymentStatus;
import com.voyara.travel.repository.BookingRepository;
import com.voyara.travel.repository.BlogPostRepository;
import com.voyara.travel.repository.DestinationRepository;
import com.voyara.travel.repository.InquiryRepository;
import com.voyara.travel.repository.PaymentRepository;
import com.voyara.travel.repository.TravelPackageRepository;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Aggregated numbers for the admin dashboard. */
@Service
public class StatsService {

    private final BookingRepository bookings;
    private final PaymentRepository payments;
    private final DestinationRepository destinations;
    private final TravelPackageRepository packages;
    private final InquiryRepository inquiries;
    private final BlogPostRepository posts;
    private final UserService users;
    private final ContentService content;

    public StatsService(BookingRepository bookings,
                        PaymentRepository payments,
                        DestinationRepository destinations,
                        TravelPackageRepository packages,
                        InquiryRepository inquiries,
                        BlogPostRepository posts,
                        UserService users,
                        ContentService content) {
        this.bookings = bookings;
        this.payments = payments;
        this.destinations = destinations;
        this.packages = packages;
        this.inquiries = inquiries;
        this.posts = posts;
        this.users = users;
        this.content = content;
    }

    @Transactional(readOnly = true)
    public Map<String, Object> dashboard() {
        Map<String, Object> model = new LinkedHashMap<>();

        for (BookingStatus status : BookingStatus.values()) {
            model.put("bookings" + status.name(), bookings.countByStatus(status));
        }
        long bookingsTotal = 0;
        for (BookingStatus status : BookingStatus.values()) {
            bookingsTotal += (Long) model.get("bookings" + status.name());
        }
        model.put("bookingsTotal", bookingsTotal);

        model.put("revenueTotal", payments.totalVerifiedRevenue());
        LocalDate today = LocalDate.now();
        LocalDateTime monthStart = today.withDayOfMonth(1).atStartOfDay();
        model.put("revenueMonth", payments.revenueSince(monthStart));
        model.put("bookingsMonth", bookings.findByCreatedAtAfter(monthStart).size());

        model.put("destinationCount", destinations.countByActiveTrue());
        model.put("packageCount", packages.countByActiveTrue());
        model.put("userCount", users.count());
        model.put("subscriberCount", content.subscriberCount());
        model.put("newInquiries", inquiries.countByStatus(InquiryStatus.NEW));
        model.put("pendingPayments", payments.countByStatus(PaymentStatus.SUBMITTED));
        model.put("pendingReviews", content.pendingTestimonials());
        model.put("publishedPosts", posts.countByPublishedTrue());

        // bookings per month (last 6 months), computed in Java for cross-database compatibility
        LocalDateTime seriesStart = today.minusMonths(5).withDayOfMonth(1).atStartOfDay();
        Map<YearMonth, Long> perMonth = new LinkedHashMap<>();
        for (int i = 5; i >= 0; i--) {
            perMonth.put(YearMonth.from(today.minusMonths(i)), 0L);
        }
        for (var b : bookings.findByCreatedAtAfter(seriesStart)) {
            YearMonth key = YearMonth.from(b.getCreatedAt());
            perMonth.computeIfPresent(key, (k, v) -> v + 1);
        }
        long peak = perMonth.values().stream().mapToLong(Long::longValue).max().orElse(1);
        List<Map<String, Object>> series = new ArrayList<>();
        for (var entry : perMonth.entrySet()) {
            series.add(Map.of(
                    "label", entry.getKey().format(DateTimeFormatter.ofPattern("MMM yyyy")),
                    "count", entry.getValue(),
                    "max", Math.max(1, peak)));
        }
        model.put("monthlySeries", series);

        List<String[]> topDestinations = new ArrayList<>();
        for (Object[] row : bookings.topDestinations(PageRequest.of(0, 5))) {
            topDestinations.add(new String[]{String.valueOf(row[0]), String.valueOf(row[1])});
        }
        model.put("topDestinations", topDestinations);

        model.put("recentBookings", bookings.findTop5ByOrderByCreatedAtDesc());
        model.put("recentInquiries", inquiries.findAllByOrderByCreatedAtDesc(PageRequest.of(0, 5)).getContent());

        return model;
    }
}
