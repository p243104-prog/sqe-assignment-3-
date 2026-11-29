package com.voyara.travel.repository;

import com.voyara.travel.entity.TravelPackage;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface TravelPackageRepository extends JpaRepository<TravelPackage, Long> {

    Optional<TravelPackage> findBySlugAndActiveTrue(String slug);

    Optional<TravelPackage> findBySlug(String slug);

    List<TravelPackage> findTop6ByActiveTrueAndFeaturedTrueOrderByCreatedAtDesc();

    List<TravelPackage> findTop6ByActiveTrueOrderByCreatedAtDesc();

    List<TravelPackage> findTop3ByActiveTrueAndDestinationIdAndIdNotOrderByCreatedAtDesc(Long destinationId, Long excludeId);

    long countByActiveTrue();

    /**
     * Public catalog search with optional keyword / destination / category filters.
     * Null parameters deactivate the corresponding condition.
     */
    @Query("SELECT p FROM TravelPackage p JOIN p.destination d JOIN p.category c " +
            "WHERE p.active = true " +
            "AND (:q IS NULL OR LOWER(p.title) LIKE LOWER(CONCAT('%', :q, '%')) " +
            "     OR LOWER(p.summary) LIKE LOWER(CONCAT('%', :q, '%')) " +
            "     OR LOWER(d.name) LIKE LOWER(CONCAT('%', :q, '%'))) " +
            "AND (:destSlug IS NULL OR d.slug = :destSlug) " +
            "AND (:catSlug IS NULL OR c.slug = :catSlug)")
    Page<TravelPackage> search(@Param("q") String q,
                               @Param("destSlug") String destSlug,
                               @Param("catSlug") String catSlug,
                               Pageable pageable);
}
