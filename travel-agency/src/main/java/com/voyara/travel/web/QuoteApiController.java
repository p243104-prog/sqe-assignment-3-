package com.voyara.travel.web;

import com.voyara.travel.service.BookingService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/** Server-side price quote API. The browser may only DISPLAY this - never submit it. */
@RestController
public class QuoteApiController {

    private final BookingService bookings;

    public QuoteApiController(BookingService bookings) {
        this.bookings = bookings;
    }

    @GetMapping("/api/quote")
    public ResponseEntity<?> quote(@RequestParam Long packageId,
                                   @RequestParam Long departureId,
                                   @RequestParam(defaultValue = "1") int adults,
                                   @RequestParam(defaultValue = "0") int children) {
        try {
            BookingService.Quote quote = bookings.quote(packageId, departureId, adults, children);
            return ResponseEntity.ok(quote);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }
}
