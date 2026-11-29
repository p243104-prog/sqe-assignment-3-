package com.voyara.travel.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/** Admin form beans (mutable, server-side validated). */
public final class AdminForms {

    private AdminForms() {
    }

    public static class DestinationForm {
        private Long id;

        @NotBlank
        @Size(max = 120)
        private String name = "";

        @Size(max = 140)
        private String slug = "";

        @NotBlank
        @Size(max = 80)
        private String country = "";

        @Size(max = 80)
        private String continent = "";

        @NotBlank
        @Size(max = 500)
        private String summary = "";

        @NotBlank
        private String description = "";

        @Size(max = 1000)
        private String cardImageUrl = "";

        @Size(max = 1000)
        private String heroImageUrl = "";

        @Size(max = 120)
        private String bestSeason = "";

        @Size(max = 80)
        private String language = "";

        @Size(max = 40)
        private String currency = "";

        private boolean featured;

        private boolean active = true;

        /** One image URL per line - parsed into gallery images. */
        private String galleryUrls = "";

        public Long getId() { return id; }
        public void setId(Long id) { this.id = id; }
        public String getName() { return name; }
        public void setName(String name) { this.name = name; }
        public String getSlug() { return slug; }
        public void setSlug(String slug) { this.slug = slug; }
        public String getCountry() { return country; }
        public void setCountry(String country) { this.country = country; }
        public String getContinent() { return continent; }
        public void setContinent(String continent) { this.continent = continent; }
        public String getSummary() { return summary; }
        public void setSummary(String summary) { this.summary = summary; }
        public String getDescription() { return description; }
        public void setDescription(String description) { this.description = description; }
        public String getCardImageUrl() { return cardImageUrl; }
        public void setCardImageUrl(String cardImageUrl) { this.cardImageUrl = cardImageUrl; }
        public String getHeroImageUrl() { return heroImageUrl; }
        public void setHeroImageUrl(String heroImageUrl) { this.heroImageUrl = heroImageUrl; }
        public String getBestSeason() { return bestSeason; }
        public void setBestSeason(String bestSeason) { this.bestSeason = bestSeason; }
        public String getLanguage() { return language; }
        public void setLanguage(String language) { this.language = language; }
        public String getCurrency() { return currency; }
        public void setCurrency(String currency) { this.currency = currency; }
        public boolean isFeatured() { return featured; }
        public void setFeatured(boolean featured) { this.featured = featured; }
        public boolean isActive() { return active; }
        public void setActive(boolean active) { this.active = active; }
        public String getGalleryUrls() { return galleryUrls; }
        public void setGalleryUrls(String galleryUrls) { this.galleryUrls = galleryUrls; }
    }

    public static class ItineraryDayForm {
        @Min(1)
        @Max(60)
        private Integer dayNumber = 1;

        @Size(max = 160)
        private String title = "";

        private String description = "";

        public Integer getDayNumber() { return dayNumber; }
        public void setDayNumber(Integer dayNumber) { this.dayNumber = dayNumber; }
        public String getTitle() { return title; }
        public void setTitle(String title) { this.title = title; }
        public String getDescription() { return description; }
        public void setDescription(String description) { this.description = description; }
    }

    public static class DepartureRowForm {
        private Long id;

        private LocalDate startDate;

        private LocalDate endDate;

        @Min(0)
        @Max(100)
        private Integer seatsTotal = 10;

        /** Kept as string so blank values are allowed (falls back to package price). */
        private String priceOverride = "";

        public Long getId() { return id; }
        public void setId(Long id) { this.id = id; }
        public LocalDate getStartDate() { return startDate; }
        public void setStartDate(LocalDate startDate) { this.startDate = startDate; }
        public LocalDate getEndDate() { return endDate; }
        public void setEndDate(LocalDate endDate) { this.endDate = endDate; }
        public Integer getSeatsTotal() { return seatsTotal; }
        public void setSeatsTotal(Integer seatsTotal) { this.seatsTotal = seatsTotal; }
        public String getPriceOverride() { return priceOverride; }
        public void setPriceOverride(String priceOverride) { this.priceOverride = priceOverride; }
    }

    public static class PackageForm {
        private Long id;

        @NotBlank
        @Size(max = 160)
        private String title = "";

        @Size(max = 170)
        private String slug = "";

        @NotNull
        private Long destinationId;

        @NotNull
        private Long categoryId;

        @NotBlank
        @Size(max = 500)
        private String summary = "";

        @NotBlank
        private String description = "";

        @Min(1)
        @Max(90)
        private int durationDays = 1;

        @Min(0)
        @Max(89)
        private int durationNights = 1;

        @NotNull
        @DecimalMin("0.01")
        private BigDecimal basePrice;

        @Min(0)
        @Max(60)
        private int childDiscountPercent = 30;

        @Min(1)
        @Max(100)
        private int maxGroupSize = 12;

        @Size(max = 1000)
        private String cardImageUrl = "";

        @Size(max = 1000)
        private String heroImageUrl = "";

        @NotBlank
        private String includes = "";

        @NotBlank
        private String excludes = "";

        private boolean featured;

        private boolean active = true;

        @Valid
        private List<ItineraryDayForm> itinerary = new ArrayList<>();

        @Valid
        private List<DepartureRowForm> departures = new ArrayList<>();

        private String galleryUrls = "";

        public Long getId() { return id; }
        public void setId(Long id) { this.id = id; }
        public String getTitle() { return title; }
        public void setTitle(String title) { this.title = title; }
        public String getSlug() { return slug; }
        public void setSlug(String slug) { this.slug = slug; }
        public Long getDestinationId() { return destinationId; }
        public void setDestinationId(Long destinationId) { this.destinationId = destinationId; }
        public Long getCategoryId() { return categoryId; }
        public void setCategoryId(Long categoryId) { this.categoryId = categoryId; }
        public String getSummary() { return summary; }
        public void setSummary(String summary) { this.summary = summary; }
        public String getDescription() { return description; }
        public void setDescription(String description) { this.description = description; }
        public int getDurationDays() { return durationDays; }
        public void setDurationDays(int durationDays) { this.durationDays = durationDays; }
        public int getDurationNights() { return durationNights; }
        public void setDurationNights(int durationNights) { this.durationNights = durationNights; }
        public BigDecimal getBasePrice() { return basePrice; }
        public void setBasePrice(BigDecimal basePrice) { this.basePrice = basePrice; }
        public int getChildDiscountPercent() { return childDiscountPercent; }
        public void setChildDiscountPercent(int childDiscountPercent) { this.childDiscountPercent = childDiscountPercent; }
        public int getMaxGroupSize() { return maxGroupSize; }
        public void setMaxGroupSize(int maxGroupSize) { this.maxGroupSize = maxGroupSize; }
        public String getCardImageUrl() { return cardImageUrl; }
        public void setCardImageUrl(String cardImageUrl) { this.cardImageUrl = cardImageUrl; }
        public String getHeroImageUrl() { return heroImageUrl; }
        public void setHeroImageUrl(String heroImageUrl) { this.heroImageUrl = heroImageUrl; }
        public String getIncludes() { return includes; }
        public void setIncludes(String includes) { this.includes = includes; }
        public String getExcludes() { return excludes; }
        public void setExcludes(String excludes) { this.excludes = excludes; }
        public boolean isFeatured() { return featured; }
        public void setFeatured(boolean featured) { this.featured = featured; }
        public boolean isActive() { return active; }
        public void setActive(boolean active) { this.active = active; }
        public List<ItineraryDayForm> getItinerary() { return itinerary; }
        public void setItinerary(List<ItineraryDayForm> itinerary) { this.itinerary = itinerary; }
        public List<DepartureRowForm> getDepartures() { return departures; }
        public void setDepartures(List<DepartureRowForm> departures) { this.departures = departures; }
        public String getGalleryUrls() { return galleryUrls; }
        public void setGalleryUrls(String galleryUrls) { this.galleryUrls = galleryUrls; }
    }

    public static class BlogForm {
        private Long id;

        @NotBlank
        @Size(max = 200)
        private String title = "";

        @Size(max = 210)
        private String slug = "";

        @Size(max = 60)
        private String category = "";

        @NotBlank
        @Size(max = 500)
        private String excerpt = "";

        @NotBlank
        private String content = "";

        @Size(max = 1000)
        private String coverImageUrl = "";

        @NotBlank
        @Size(max = 120)
        private String authorName = "";

        private boolean published;

        public Long getId() { return id; }
        public void setId(Long id) { this.id = id; }
        public String getTitle() { return title; }
        public void setTitle(String title) { this.title = title; }
        public String getSlug() { return slug; }
        public void setSlug(String slug) { this.slug = slug; }
        public String getCategory() { return category; }
        public void setCategory(String category) { this.category = category; }
        public String getExcerpt() { return excerpt; }
        public void setExcerpt(String excerpt) { this.excerpt = excerpt; }
        public String getContent() { return content; }
        public void setContent(String content) { this.content = content; }
        public String getCoverImageUrl() { return coverImageUrl; }
        public void setCoverImageUrl(String coverImageUrl) { this.coverImageUrl = coverImageUrl; }
        public String getAuthorName() { return authorName; }
        public void setAuthorName(String authorName) { this.authorName = authorName; }
        public boolean isPublished() { return published; }
        public void setPublished(boolean published) { this.published = published; }
    }

    public static class FaqForm {
        private Long id;

        @NotBlank
        @Size(max = 300)
        private String question = "";

        @NotBlank
        private String answer = "";

        @Min(0)
        private int sortOrder;

        private boolean active = true;

        public Long getId() { return id; }
        public void setId(Long id) { this.id = id; }
        public String getQuestion() { return question; }
        public void setQuestion(String question) { this.question = question; }
        public String getAnswer() { return answer; }
        public void setAnswer(String answer) { this.answer = answer; }
        public int getSortOrder() { return sortOrder; }
        public void setSortOrder(int sortOrder) { this.sortOrder = sortOrder; }
        public boolean isActive() { return active; }
        public void setActive(boolean active) { this.active = active; }
    }
}
