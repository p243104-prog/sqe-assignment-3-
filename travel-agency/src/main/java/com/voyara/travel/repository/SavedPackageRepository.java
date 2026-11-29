package com.voyara.travel.repository;

import com.voyara.travel.entity.SavedPackage;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface SavedPackageRepository extends JpaRepository<SavedPackage, Long> {

    List<SavedPackage> findByUserIdOrderBySavedAtDesc(Long userId);

    Optional<SavedPackage> findByUserIdAndTravelPackageId(Long userId, Long packageId);

    boolean existsByUserId(Long userId);
}
