package com.voyara.travel.dto;

import com.voyara.travel.entity.TravelerType;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/** Public-facing form beans (mutable, server-side validated). */
public final class Forms {

    private Forms() {
    }

    public static class RegisterForm {
        @NotBlank
        @Size(max = 120)
        private String fullName = "";

        @NotBlank
        @Email
        @Size(max = 150)
        private String email = "";

        @NotBlank
        @Size(min = 8, max = 100)
        private String password = "";

        @NotBlank
        private String confirmPassword = "";

        @Size(max = 40)
        private String phone = "";

        public String getFullName() { return fullName; }
        public void setFullName(String fullName) { this.fullName = fullName; }
        public String getEmail() { return email; }
        public void setEmail(String email) { this.email = email; }
        public String getPassword() { return password; }
        public void setPassword(String password) { this.password = password; }
        public String getConfirmPassword() { return confirmPassword; }
        public void setConfirmPassword(String confirmPassword) { this.confirmPassword = confirmPassword; }
        public String getPhone() { return phone; }
        public void setPhone(String phone) { this.phone = phone; }
    }

    public static class ProfileForm {
        @NotBlank
        @Size(max = 120)
        private String fullName = "";

        @Size(max = 40)
        private String phone = "";

        public String getFullName() { return fullName; }
        public void setFullName(String fullName) { this.fullName = fullName; }
        public String getPhone() { return phone; }
        public void setPhone(String phone) { this.phone = phone; }
    }

    public static class PasswordForm {
        @NotBlank
        private String currentPassword = "";

        @NotBlank
        @Size(min = 8, max = 100)
        private String newPassword = "";

        @NotBlank
        private String confirmPassword = "";

        public String getCurrentPassword() { return currentPassword; }
        public void setCurrentPassword(String currentPassword) { this.currentPassword = currentPassword; }
        public String getNewPassword() { return newPassword; }
        public void setNewPassword(String newPassword) { this.newPassword = newPassword; }
        public String getConfirmPassword() { return confirmPassword; }
        public void setConfirmPassword(String confirmPassword) { this.confirmPassword = confirmPassword; }
    }

    public static class TravelerForm {
        @NotBlank
        @Size(max = 120)
        private String fullName = "";

        private TravelerType type = TravelerType.ADULT;

        @Size(max = 40)
        private String passportNumber = "";

        @Size(max = 80)
        private String nationality = "";

        public String getFullName() { return fullName; }
        public void setFullName(String fullName) { this.fullName = fullName; }
        public TravelerType getType() { return type; }
        public void setType(TravelerType type) { this.type = type; }
        public String getPassportNumber() { return passportNumber; }
        public void setPassportNumber(String passportNumber) { this.passportNumber = passportNumber; }
        public String getNationality() { return nationality; }
        public void setNationality(String nationality) { this.nationality = nationality; }
    }

    public static class BookingForm {
        @NotNull
        private Long packageId;

        @NotNull
        private Long departureId;

        @Min(1)
        @Max(20)
        private int adults = 1;

        @Min(0)
        @Max(20)
        private int children = 0;

        @NotBlank
        @Email
        @Size(max = 150)
        private String contactEmail = "";

        @NotBlank
        @Size(max = 40)
        private String contactPhone = "";

        @Size(max = 2000)
        private String specialRequests = "";

        @Valid
        private List<TravelerForm> travelers = new ArrayList<>();

        public Long getPackageId() { return packageId; }
        public void setPackageId(Long packageId) { this.packageId = packageId; }
        public Long getDepartureId() { return departureId; }
        public void setDepartureId(Long departureId) { this.departureId = departureId; }
        public int getAdults() { return adults; }
        public void setAdults(int adults) { this.adults = adults; }
        public int getChildren() { return children; }
        public void setChildren(int children) { this.children = children; }
        public String getContactEmail() { return contactEmail; }
        public void setContactEmail(String contactEmail) { this.contactEmail = contactEmail; }
        public String getContactPhone() { return contactPhone; }
        public void setContactPhone(String contactPhone) { this.contactPhone = contactPhone; }
        public String getSpecialRequests() { return specialRequests; }
        public void setSpecialRequests(String specialRequests) { this.specialRequests = specialRequests; }
        public List<TravelerForm> getTravelers() { return travelers; }
        public void setTravelers(List<TravelerForm> travelers) { this.travelers = travelers; }
    }

    public static class PaymentForm {
        @NotBlank
        @Size(min = 4, max = 100)
        private String reference = "";

        @NotNull
        @Positive
        private BigDecimal amount;

        public String getReference() { return reference; }
        public void setReference(String reference) { this.reference = reference; }
        public BigDecimal getAmount() { return amount; }
        public void setAmount(BigDecimal amount) { this.amount = amount; }
    }

    public static class InquiryForm {
        @NotBlank
        @Size(max = 120)
        private String name = "";

        @NotBlank
        @Email
        @Size(max = 150)
        private String email = "";

        @Size(max = 40)
        private String phone = "";

        @Size(max = 200)
        private String subject = "";

        @NotBlank
        @Size(max = 5000)
        private String message = "";

        private LocalDate travelDate;

        @Size(max = 60)
        private String budgetRange = "";

        @Min(1)
        @Max(50)
        private Integer partySize;

        @Size(max = 120)
        private String destinationInterest = "";

        public String getName() { return name; }
        public void setName(String name) { this.name = name; }
        public String getEmail() { return email; }
        public void setEmail(String email) { this.email = email; }
        public String getPhone() { return phone; }
        public void setPhone(String phone) { this.phone = phone; }
        public String getSubject() { return subject; }
        public void setSubject(String subject) { this.subject = subject; }
        public String getMessage() { return message; }
        public void setMessage(String message) { this.message = message; }
        public LocalDate getTravelDate() { return travelDate; }
        public void setTravelDate(LocalDate travelDate) { this.travelDate = travelDate; }
        public String getBudgetRange() { return budgetRange; }
        public void setBudgetRange(String budgetRange) { this.budgetRange = budgetRange; }
        public Integer getPartySize() { return partySize; }
        public void setPartySize(Integer partySize) { this.partySize = partySize; }
        public String getDestinationInterest() { return destinationInterest; }
        public void setDestinationInterest(String destinationInterest) { this.destinationInterest = destinationInterest; }
    }

    public static class TestimonialForm {
        @Min(1)
        @Max(5)
        private int rating = 5;

        @NotBlank
        @Size(max = 2000)
        private String content = "";

        @Size(max = 120)
        private String authorLocation = "";

        public int getRating() { return rating; }
        public void setRating(int rating) { this.rating = rating; }
        public String getContent() { return content; }
        public void setContent(String content) { this.content = content; }
        public String getAuthorLocation() { return authorLocation; }
        public void setAuthorLocation(String authorLocation) { this.authorLocation = authorLocation; }
    }
}
