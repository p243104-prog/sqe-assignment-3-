package com.voyara.travel.repository;

import com.voyara.travel.entity.Category;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface CategoryRepository extends JpaRepository<Category, Long> {

    List<Category> findByActiveTrueOrderBySortOrderAscNameAsc();

    List<Category> findAllByOrderBySortOrderAsc();

    Optional<Category> findBySlugAndActiveTrue(String slug);

    Optional<Category> findBySlug(String slug);
}
