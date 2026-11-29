package com.voyara.travel.repository;

import com.voyara.travel.entity.NewsletterSubscriber;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface NewsletterSubscriberRepository extends JpaRepository<NewsletterSubscriber, Long> {

    boolean existsByEmailIgnoreCase(String email);

    Optional<NewsletterSubscriber> findByEmailIgnoreCase(String email);

    Page<NewsletterSubscriber> findAllByOrderByCreatedAtDesc(Pageable pageable);

    long countByActiveTrue();
}
