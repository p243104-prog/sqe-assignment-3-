package com.voyara.travel.repository;

import com.voyara.travel.entity.Booking;
import com.voyara.travel.entity.BookingStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface BookingRepository extends JpaRepository<Booking, Long> {

    Optional<Booking> findByReference(String reference);

    Page<Booking> findByUserIdOrderByCreatedAtDesc(Long userId, Pageable pageable);

    Page<Booking> findByStatusOrderByCreatedAtDesc(BookingStatus status, Pageable pageable);

    List<Booking> findTop5ByOrderByCreatedAtDesc();

    List<Booking> findByCreatedAtAfter(LocalDateTime after);

    long countByStatus(BookingStatus status);

    /** Most-booked destinations: [destinationName, bookingCount]. */
    @Query("SELECT d.name, COUNT(b) FROM Booking b JOIN b.travelPackage p JOIN p.destination d " +
            "GROUP BY d.name ORDER BY COUNT(b) DESC")
    List<Object[]> topDestinations(Pageable pageable);

    /** Admin search: optional status filter + keyword over reference/contact email. */
    @Query("SELECT b FROM Booking b WHERE (:status IS NULL OR b.status = :status) " +
            "AND (:q IS NULL OR LOWER(b.reference) LIKE LOWER(CONCAT('%', :q, '%')) " +
            "     OR LOWER(b.contactEmail) LIKE LOWER(CONCAT('%', :q, '%')))")
    Page<Booking> adminSearch(@Param("status") BookingStatus status,
                              @Param("q") String q,
                              Pageable pageable);
}
