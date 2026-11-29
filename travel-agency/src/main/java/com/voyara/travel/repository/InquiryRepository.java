package com.voyara.travel.repository;

import com.voyara.travel.entity.Inquiry;
import com.voyara.travel.entity.InquiryStatus;
import com.voyara.travel.entity.InquiryType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface InquiryRepository extends JpaRepository<Inquiry, Long> {

    Page<Inquiry> findByTypeOrderByCreatedAtDesc(InquiryType type, Pageable pageable);

    Page<Inquiry> findByStatusOrderByCreatedAtDesc(InquiryStatus status, Pageable pageable);

    Page<Inquiry> findAllByOrderByCreatedAtDesc(Pageable pageable);

    long countByStatus(InquiryStatus status);
}
