package com.voyara.travel.service;

import com.voyara.travel.dto.AdminForms.DestinationForm;
import com.voyara.travel.dto.AdminForms.DepartureRowForm;
import com.voyara.travel.dto.AdminForms.ItineraryDayForm;
import com.voyara.travel.dto.AdminForms.PackageForm;
import com.voyara.travel.entity.Category;
import com.voyara.travel.entity.Destination;
import com.voyara.travel.entity.DestinationImage;
import com.voyara.travel.entity.Departure;
import com.voyara.travel.entity.PackageImage;
import com.voyara.travel.entity.PackageItineraryDay;
import com.voyara.travel.entity.TravelPackage;
import com.voyara.travel.repository.CategoryRepository;
import com.voyara.travel.repository.DestinationRepository;
import com.voyara.travel.repository.DepartureRepository;
import com.voyara.travel.repository.TravelPackageRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

@Service
public class CatalogService {

    private final DestinationRepository destinations;
    private final CategoryRepository categories;
    private final TravelPackageRepository packages;
    private final DepartureRepository departures;

    public CatalogService(DestinationRepository destinations,
                          CategoryRepository categories,
                          TravelPackageRepository packages,
                          DepartureRepository departures) {
        this.destinations = destinations;
        this.categories = categories;
        this.packages = packages;
        this.departures = departures;
    }

    // ---------- destinations ----------

    @Transactional(readOnly = true)
    public List<Destination> activeDestinations() {
        return destinations.findByActiveTrueOrderByNameAsc();
    }

    @Transactional(readOnly = true)
    public Page<Destination> activeDestinations(Pageable pageable) {
        return destinations.findByActiveTrue(pageable);
    }

    @Transactional(readOnly = true)
    public List<Destination> featuredDestinations() {
        return destinations.findTop6ByActiveTrueAndFeaturedTrueOrderByNameAsc();
    }

    @Transactional(readOnly = true)
    public Optional<Destination> activeDestination(String slug) {
        return destinations.findBySlugAndActiveTrue(slug);
    }

    @Transactional(readOnly = true)
    public Page<Destination> allDestinations(Pageable pageable) {
        return destinations.findAll(pageable);
    }

    @Transactional(readOnly = true)
    public Destination destination(Long id) {
        return destinations.findById(id).orElseThrow(() -> new IllegalArgumentException("Destination not found"));
    }

    @Transactional(readOnly = true)
    public long destinationCount() {
        return destinations.countByActiveTrue();
    }

    @Transactional
    public void saveDestination(DestinationForm form) {
        Destination d = form.getId() == null ? new Destination() : destination(form.getId());
        d.setName(form.getName().trim());
        String slug = form.getSlug() == null || form.getSlug().isBlank() ? slugify(form.getName()) : slugify(form.getSlug());
        d.setSlug(slug);
        d.setCountry(form.getCountry().trim());
        d.setContinent(form.getContinent() == null ? "" : form.getContinent().trim());
        d.setSummary(form.getSummary().trim());
        d.setDescription(form.getDescription());
        d.setCardImageUrl(nullSafe(form.getCardImageUrl()));
        d.setHeroImageUrl(nullSafe(form.getHeroImageUrl()));
        d.setBestSeason(nullSafe(form.getBestSeason()));
        d.setLanguage(nullSafe(form.getLanguage()));
        d.setCurrency(nullSafe(form.getCurrency()));
        d.setFeatured(form.isFeatured());
        d.setActive(form.isActive());

        d.getImages().clear();
        int order = 0;
        for (String url : lines(form.getGalleryUrls())) {
            DestinationImage img = new DestinationImage();
            img.setUrl(url);
            img.setSortOrder(order++);
            d.addImage(img);
        }
        destinations.save(d);
    }

    @Transactional
    public void toggleDestination(Long id) {
        Destination d = destination(id);
        d.setActive(!d.isActive());
        destinations.save(d);
    }

    @Transactional
    public void deleteDestination(Long id) {
        destinations.deleteById(id);
    }

    // ---------- categories ----------

    @Transactional(readOnly = true)
    public List<Category> activeCategories() {
        return categories.findByActiveTrueOrderBySortOrderAscNameAsc();
    }

    @Transactional(readOnly = true)
    public List<Category> allCategories() {
        return categories.findAllByOrderBySortOrderAsc();
    }

    // ---------- packages ----------

    @Transactional(readOnly = true)
    public Page<TravelPackage> searchPackages(String q, String destinationSlug, String categorySlug, String sort, Pageable pageable) {
        String query = blankToNull(q);
        String dest = blankToNull(destinationSlug);
        String cat = blankToNull(categorySlug);
        Sort resolved = switch (sort == null ? "" : sort) {
            case "price_asc" -> Sort.by(Sort.Direction.ASC, "basePrice");
            case "price_desc" -> Sort.by(Sort.Direction.DESC, "basePrice");
            case "duration" -> Sort.by(Sort.Direction.ASC, "durationDays");
            default -> Sort.by(Sort.Direction.DESC, "createdAt");
        };
        return packages.search(query, dest, cat, PageRequestBuilder.of(pageable.getPageNumber(), pageable.getPageSize(), resolved));
    }

    @Transactional(readOnly = true)
    public List<TravelPackage> featuredPackages() {
        List<TravelPackage> result = new ArrayList<>(packages.findTop6ByActiveTrueAndFeaturedTrueOrderByCreatedAtDesc());
        if (result.size() < 6) {
            for (TravelPackage p : packages.findTop6ByActiveTrueOrderByCreatedAtDesc()) {
                if (result.size() >= 6) {
                    break;
                }
                if (result.stream().noneMatch(x -> x.getId().equals(p.getId()))) {
                    result.add(p);
                }
            }
        }
        return result;
    }

    @Transactional(readOnly = true)
    public Optional<TravelPackage> activePackage(String slug) {
        return packages.findBySlugAndActiveTrue(slug);
    }

    @Transactional(readOnly = true)
    public TravelPackage packageById(Long id) {
        return packages.findById(id).orElseThrow(() -> new IllegalArgumentException("Package not found"));
    }

    @Transactional(readOnly = true)
    public Page<TravelPackage> allPackages(Pageable pageable) {
        return packages.findAll(pageable);
    }

    @Transactional(readOnly = true)
    public long packageCount() {
        return packages.countByActiveTrue();
    }

    @Transactional(readOnly = true)
    public List<Departure> futureDepartures(Long packageId) {
        return departures.findByTravelPackageIdAndStartDateAfterOrderByStartDateAsc(packageId, LocalDate.now().minusDays(1));
    }

    @Transactional(readOnly = true)
    public List<Departure> allDepartures(Long packageId) {
        return departures.findByTravelPackageIdOrderByStartDateAsc(packageId);
    }

    @Transactional(readOnly = true)
    public List<TravelPackage> relatedPackages(TravelPackage p) {
        return packages.findTop3ByActiveTrueAndDestinationIdAndIdNotOrderByCreatedAtDesc(p.getDestination().getId(), p.getId());
    }

    @Transactional
    public void savePackage(PackageForm form) {
        TravelPackage p = form.getId() == null ? new TravelPackage() : packageById(form.getId());
        Destination destination = destinations.findById(form.getDestinationId())
                .orElseThrow(() -> new IllegalArgumentException("Please select a valid destination."));
        Category category = categories.findById(form.getCategoryId())
                .orElseThrow(() -> new IllegalArgumentException("Please select a valid category."));

        p.setTitle(form.getTitle().trim());
        String slug = form.getSlug() == null || form.getSlug().isBlank() ? slugify(form.getTitle()) : slugify(form.getSlug());
        p.setSlug(slug);
        p.setDestination(destination);
        p.setCategory(category);
        p.setSummary(form.getSummary().trim());
        p.setDescription(form.getDescription());
        p.setDurationDays(form.getDurationDays());
        p.setDurationNights(form.getDurationNights());
        p.setBasePrice(form.getBasePrice());
        p.setChildDiscountPercent(form.getChildDiscountPercent());
        p.setMaxGroupSize(form.getMaxGroupSize());
        p.setCardImageUrl(nullSafe(form.getCardImageUrl()));
        p.setHeroImageUrl(nullSafe(form.getHeroImageUrl()));
        p.setIncludes(form.getIncludes());
        p.setExcludes(form.getExcludes());
        p.setFeatured(form.isFeatured());
        p.setActive(form.isActive());

        // gallery images: full replace
        p.getImages().clear();
        int order = 0;
        for (String url : lines(form.getGalleryUrls())) {
            PackageImage img = new PackageImage();
            img.setUrl(url);
            img.setSortOrder(order++);
            p.addImage(img);
        }

        // itinerary: full replace
        p.getItinerary().clear();
        for (ItineraryDayForm row : form.getItinerary()) {
            if (row == null || row.getTitle() == null || row.getTitle().isBlank()) {
                continue;
            }
            PackageItineraryDay day = new PackageItineraryDay();
            day.setDayNumber(row.getDayNumber() == null ? p.getItinerary().size() + 1 : row.getDayNumber());
            day.setTitle(row.getTitle().trim());
            day.setDescription(row.getDescription() == null ? "" : row.getDescription());
            p.addItineraryDay(day);
        }

        TravelPackage saved = packages.save(p);

        // departures: upsert rows, remove rows that disappeared
        List<Long> keepIds = new ArrayList<>();
        for (DepartureRowForm row : form.getDepartures()) {
            if (row == null || row.getStartDate() == null) {
                continue;
            }
            Departure d = row.getId() != null ? departures.findById(row.getId()).orElse(null) : null;
            if (d == null || !d.getTravelPackage().getId().equals(saved.getId())) {
                d = new Departure();
                d.setTravelPackage(saved);
                d.setSeatsBooked(0);
            }
            d.setStartDate(row.getStartDate());
            d.setEndDate(row.getEndDate() != null ? row.getEndDate() : row.getStartDate().plusDays(Math.max(0, form.getDurationDays() - 1)));
            d.setSeatsTotal(row.getSeatsTotal() == null ? 0 : row.getSeatsTotal());
            d.setPriceOverride(parsePrice(row.getPriceOverride()));
            departures.save(d);
            keepIds.add(d.getId());
        }
        for (Departure existing : departures.findByTravelPackageIdOrderByStartDateAsc(saved.getId())) {
            if (!keepIds.contains(existing.getId())) {
                departures.delete(existing);
            }
        }
    }

    @Transactional
    public void togglePackage(Long id) {
        TravelPackage p = packageById(id);
        p.setActive(!p.isActive());
        packages.save(p);
    }

    @Transactional
    public void deletePackage(Long id) {
        packages.deleteById(id);
    }

    // ---------- helpers ----------

    public static String slugify(String input) {
        String s = input == null ? "" : input.trim().toLowerCase(Locale.ROOT);
        s = s.replaceAll("[^a-z0-9]+", "-");
        s = s.replaceAll("^-+|-+$", "");
        return s.length() == 0 ? "item" : s.substring(0, Math.min(s.length(), 160));
    }

    private static List<String> lines(String block) {
        List<String> out = new ArrayList<>();
        if (block == null) {
            return out;
        }
        for (String line : block.split("\\r?\\n")) {
            String url = line.trim();
            if (!url.isEmpty()) {
                out.add(url);
            }
        }
        return out;
    }

    private static String nullSafe(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }

    private static BigDecimal parsePrice(String value) {
        try {
            if (value == null || value.isBlank()) {
                return null;
            }
            return new BigDecimal(value.trim());
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private static String blankToNull(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }

    /** Small helper to combine page info with a sort order. */
    public static final class PageRequestBuilder {
        private PageRequestBuilder() {
        }

        public static org.springframework.data.domain.PageRequest of(int page, int size, Sort sort) {
            int safePage = Math.max(0, page);
            int safeSize = Math.min(Math.max(1, size), 100);
            return org.springframework.data.domain.PageRequest.of(safePage, safeSize, sort);
        }
    }
}
