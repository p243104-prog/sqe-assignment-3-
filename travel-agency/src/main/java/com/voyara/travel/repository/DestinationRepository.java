package com.voyara.travel.repository;

import com.voyara.travel.entity.Destination;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface DestinationRepository extends JpaRepository<Destination, Long> {

    List<Destination> findByActiveTrueOrderByNameAsc();

    Page<Destination> findByActiveTrue(Pageable pageable);

    Optional<Destination> findBySlugAndActiveTrue(String slug);

    Optional<Destination> findBySlug(String slug);

    List<Destination> findTop6ByActiveTrueAndFeaturedTrueOrderByNameAsc();

    long countByActiveTrue();
}
