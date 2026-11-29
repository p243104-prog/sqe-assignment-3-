package com.voyara.travel.repository;

import com.voyara.travel.entity.Payment;
import com.voyara.travel.entity.PaymentStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface PaymentRepository extends JpaRepository<Payment, Long> {

    List<Payment> findByBookingIdOrderBySubmittedAtDesc(Long bookingId);

    Page<Payment> findAllByOrderBySubmittedAtDesc(Pageable pageable);

    Page<Payment> findByStatusOrderBySubmittedAtDesc(PaymentStatus status, Pageable pageable);

    long countByStatus(PaymentStatus status);

    @Query("SELECT COALESCE(SUM(p.amount), 0) FROM Payment p WHERE p.status = 'VERIFIED'")
    BigDecimal totalVerifiedRevenue();

    @Query("SELECT COALESCE(SUM(p.amount), 0) FROM Payment p WHERE p.status = 'VERIFIED' AND p.verifiedAt >= :from")
    BigDecimal revenueSince(@Param("from") LocalDateTime from);
}
