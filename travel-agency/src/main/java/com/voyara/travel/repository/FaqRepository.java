package com.voyara.travel.repository;

import com.voyara.travel.entity.Faq;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface FaqRepository extends JpaRepository<Faq, Long> {

    List<Faq> findByActiveTrueOrderBySortOrderAsc();

    List<Faq> findAllByOrderBySortOrderAsc();
}
