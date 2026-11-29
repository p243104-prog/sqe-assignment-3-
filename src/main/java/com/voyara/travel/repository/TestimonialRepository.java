package com.voyara.travel.repository;

import com.voyara.travel.entity.Testimonial;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface TestimonialRepository extends JpaRepository<Testimonial, Long> {

    List<Testimonial> findTop6ByApprovedTrueOrderByCreatedAtDesc();

    @Query("SELECT t FROM Testimonial t WHERE t.approved = true AND t.booking.travelPackage.id = :packageId " +
            "ORDER BY t.createdAt DESC")
    List<Testimonial> approvedForPackage(@Param("packageId") Long packageId);

    Page<Testimonial> findAllByOrderByCreatedAtDesc(Pageable pageable);

    long countByApprovedFalse();
}
