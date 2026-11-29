package com.voyara.travel.service;

import com.voyara.travel.entity.Departure;
import com.voyara.travel.entity.TravelPackage;
import com.voyara.travel.repository.BookingRepository;
import com.voyara.travel.repository.DepartureRepository;
import com.voyara.travel.repository.PaymentRepository;
import com.voyara.travel.repository.TravelPackageRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

/**
 * SE3002 Software Quality Engineering - Assignment 3 (Task 2: White-Box Testing)
 * Basis Path Unit Tests for BookingService.quote(Long, Long, int, int)
 *
 * CFG Metrics:
 *   Nodes (N) = 19, Edges (E) = 26, Predicate Nodes (P) = 8
 *   Cyclomatic Complexity V(G) = E - N + 2 = 26 - 19 + 2 = 9 (P + 1 = 9)
 *   Independent Basis Paths Covered: WB-01 through WB-09 (100% branch coverage)
 */
@ExtendWith(MockitoExtension.class)
class BookingServiceQuoteWhiteBoxTest {

    @Mock private BookingRepository bookings;
    @Mock private PaymentRepository payments;
    @Mock private TravelPackageRepository packages;
    @Mock private DepartureRepository departures;
    @Mock private NotificationService notifications;

    private BookingService bookingService;
    private TravelPackage baliPackage;
    private Departure futureDeparture;

    @BeforeEach
    void setUp() {
        bookingService = new BookingService(bookings, payments, packages, departures, notifications);

        baliPackage = new TravelPackage();
        baliPackage.setId(1L);
        baliPackage.setTitle("Bali Temples & Rice Terraces");
        baliPackage.setBasePrice(new BigDecimal("1290.00"));
        baliPackage.setChildDiscountPercent(30);
        baliPackage.setActive(true);

        futureDeparture = new Departure();
        futureDeparture.setId(1L);
        futureDeparture.setTravelPackage(baliPackage);
        futureDeparture.setStartDate(LocalDate.now().plusDays(35));
        futureDeparture.setEndDate(LocalDate.now().plusDays(41));
        futureDeparture.setSeatsTotal(12);
        futureDeparture.setSeatsBooked(0);
        futureDeparture.setPriceOverride(null);
    }

    @Test
    @DisplayName("WB-01: N1 -> N2 -> N19 (Package not found throws IllegalArgumentException)")
    void wb01_packageNotFound() {
        when(packages.findById(999L)).thenReturn(Optional.empty());
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> bookingService.quote(999L, 1L, 1, 0));
        assertEquals("Package not found.", ex.getMessage());
    }

    @Test
    @DisplayName("WB-02: N1 -> N3 -> N4 -> N19 (Departure not found throws IllegalArgumentException)")
    void wb02_departureNotFound() {
        when(packages.findById(1L)).thenReturn(Optional.of(baliPackage));
        when(departures.findById(999L)).thenReturn(Optional.empty());
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> bookingService.quote(1L, 999L, 1, 0));
        assertEquals("Departure not found.", ex.getMessage());
    }

    @Test
    @DisplayName("WB-03: N1 -> N3 -> N5 -> N6 -> N19 (Departure belongs to another package)")
    void wb03_departurePackageMismatch() {
        TravelPackage otherPkg = new TravelPackage();
        otherPkg.setId(2L);
        Departure mismatchedDep = new Departure();
        mismatchedDep.setId(4L);
        mismatchedDep.setTravelPackage(otherPkg);

        when(packages.findById(1L)).thenReturn(Optional.of(baliPackage));
        when(departures.findById(4L)).thenReturn(Optional.of(mismatchedDep));

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> bookingService.quote(1L, 4L, 1, 0));
        assertEquals("Selected departure does not belong to this package.", ex.getMessage());
    }

    @Test
    @DisplayName("WB-04: N1 -> N3 -> N5 -> N7 -> N8 -> N19 (Invalid traveler counts)")
    void wb04_invalidTravelerCount() {
        when(packages.findById(1L)).thenReturn(Optional.of(baliPackage));
        when(departures.findById(1L)).thenReturn(Optional.of(futureDeparture));

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> bookingService.quote(1L, 1L, 0, 0));
        assertEquals("Invalid number of travelers.", ex.getMessage());
    }

    @Test
    @DisplayName("WB-05: N1..N9 -> N11 -> N12 -> N13 -> N18 -> N19 (Inactive package)")
    void wb05_inactivePackage() {
        baliPackage.setActive(false);
        when(packages.findById(1L)).thenReturn(Optional.of(baliPackage));
        when(departures.findById(1L)).thenReturn(Optional.of(futureDeparture));

        BookingService.Quote q = bookingService.quote(1L, 1L, 1, 0);
        assertFalse(q.bookable());
        assertEquals("This package is currently unavailable.", q.message());
    }

    @Test
    @DisplayName("WB-06: N1..N9 -> N11 -> N12 -> N14 -> N15 -> N18 -> N19 (Past departure)")
    void wb06_pastDeparture() {
        futureDeparture.setStartDate(LocalDate.now().minusDays(2));
        when(packages.findById(1L)).thenReturn(Optional.of(baliPackage));
        when(departures.findById(1L)).thenReturn(Optional.of(futureDeparture));

        BookingService.Quote q = bookingService.quote(1L, 1L, 1, 0);
        assertFalse(q.bookable());
        assertEquals("This departure has already started.", q.message());
    }

    @Test
    @DisplayName("WB-07: N1..N9 -> N11 -> N12 -> N14 -> N16 -> N17 -> N18 -> N19 (Insufficient seats)")
    void wb07_insufficientSeats() {
        when(packages.findById(1L)).thenReturn(Optional.of(baliPackage));
        when(departures.findById(1L)).thenReturn(Optional.of(futureDeparture));

        BookingService.Quote q = bookingService.quote(1L, 1L, 13, 0);
        assertFalse(q.bookable());
        assertEquals("Only 12 seat(s) left on this departure.", q.message());
    }

    @Test
    @DisplayName("WB-08: N1..N9 -> N11 -> N12 -> N14 -> N16 -> N18 -> N19 (Base price, 2A + 1C)")
    void wb08_validQuoteWithBasePriceAndChildDiscount() {
        when(packages.findById(1L)).thenReturn(Optional.of(baliPackage));
        when(departures.findById(1L)).thenReturn(Optional.of(futureDeparture));

        BookingService.Quote q = bookingService.quote(1L, 1L, 2, 1);
        assertTrue(q.bookable());
        assertNull(q.message());
        assertEquals(new BigDecimal("1290.00"), q.unitAdult());
        assertEquals(new BigDecimal("903.00"), q.unitChild());
        assertEquals(new BigDecimal("3483.00"), q.subtotal());
        assertEquals(new BigDecimal("174.15"), q.taxes());
        assertEquals(new BigDecimal("3657.15"), q.total());
    }

    @Test
    @DisplayName("WB-09: N1..N9 -> N10 -> N12 -> N14 -> N16 -> N18 -> N19 (Departure priceOverride)")
    void wb09_validQuoteWithDeparturePriceOverride() {
        futureDeparture.setPriceOverride(new BigDecimal("1450.00"));
        when(packages.findById(1L)).thenReturn(Optional.of(baliPackage));
        when(departures.findById(1L)).thenReturn(Optional.of(futureDeparture));

        BookingService.Quote q = bookingService.quote(1L, 1L, 1, 0);
        assertTrue(q.bookable());
        assertNull(q.message());
        assertEquals(new BigDecimal("1450.00"), q.unitAdult());
        assertEquals(new BigDecimal("1015.00"), q.unitChild());
        assertEquals(new BigDecimal("1450.00"), q.subtotal());
        assertEquals(new BigDecimal("72.50"), q.taxes());
        assertEquals(new BigDecimal("1522.50"), q.total());
    }
}
