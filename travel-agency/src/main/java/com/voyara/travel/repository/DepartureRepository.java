package com.voyara.travel.repository;

import com.voyara.travel.entity.Departure;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;

public interface DepartureRepository extends JpaRepository<Departure, Long> {

    List<Departure> findByTravelPackageIdAndStartDateAfterOrderByStartDateAsc(Long packageId, LocalDate today);

    List<Departure> findByTravelPackageIdOrderByStartDateAsc(Long packageId);
}
