package com.voyara.travel.web;

import com.voyara.travel.entity.Departure;
import com.voyara.travel.entity.Destination;
import com.voyara.travel.entity.TravelPackage;
import com.voyara.travel.service.BookingService;
import com.voyara.travel.service.BookingService.Quote;
import com.voyara.travel.service.CatalogService;
import com.voyara.travel.service.ContentService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Controller
public class CatalogController {

    private final CatalogService catalog;
    private final ContentService content;
    private final BookingService bookings;

    public CatalogController(CatalogService catalog, ContentService content, BookingService bookings) {
        this.catalog = catalog;
        this.content = content;
        this.bookings = bookings;
    }

    // ---------- destinations ----------

    @GetMapping("/destinations")
    public String destinations(@RequestParam(defaultValue = "0") int page, Model model) {
        Page<Destination> destinations = catalog.activeDestinations(PageRequest.of(Math.max(0, page), 9));
        model.addAttribute("destinations", destinations);
        return "destinations";
    }

    @GetMapping("/destinations/{slug}")
    public String destination(@PathVariable String slug, Model model) {
        Destination destination = catalog.activeDestination(slug)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        List<TravelPackage> packages = catalog
                .searchPackages(null, slug, null, null, PageRequest.of(0, 6)).getContent();
        model.addAttribute("destination", destination);
        model.addAttribute("destinationPackages", packages);
        return "destination";
    }

    // ---------- packages ----------

    @GetMapping("/packages")
    public String packages(@RequestParam(required = false) String q,
                           @RequestParam(required = false) String destination,
                           @RequestParam(required = false) String category,
                           @RequestParam(required = false) String sort,
                           @RequestParam(defaultValue = "0") int page,
                           Model model) {
        Page<TravelPackage> result = catalog.searchPackages(q, destination, category, sort,
                PageRequest.of(Math.max(0, page), 9));
        model.addAttribute("packages", result);
        model.addAttribute("q", q == null ? "" : q);
        model.addAttribute("destinationSel", destination == null ? "" : destination);
        model.addAttribute("categorySel", category == null ? "" : category);
        model.addAttribute("sortSel", sort == null ? "" : sort);
        model.addAttribute("destinations", catalog.activeDestinations());
        model.addAttribute("categories", catalog.activeCategories());
        return "packages";
    }

    @GetMapping("/packages/{slug}")
    public String packageDetail(@PathVariable String slug, Model model) {
        TravelPackage pkg = catalog.activePackage(slug)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        List<Departure> departures = catalog.futureDepartures(pkg.getId());
        com.voyara.travel.service.BookingService.Quote firstQuote = null;
        if (!departures.isEmpty()) {
            try {
                firstQuote = bookings.quote(pkg.getId(), departures.get(0).getId(), 1, 0);
            } catch (IllegalArgumentException ignored) {
                firstQuote = null;
            }
        }
        model.addAttribute("pkg", pkg);
        model.addAttribute("departures", departures);
        model.addAttribute("quote", firstQuote);
        model.addAttribute("related", catalog.relatedPackages(pkg));
        model.addAttribute("reviews", content.approvedForPackage(pkg.getId()));
        return "package-detail";
    }
}
