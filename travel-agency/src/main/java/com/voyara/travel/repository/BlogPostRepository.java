package com.voyara.travel.repository;

import com.voyara.travel.entity.BlogPost;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface BlogPostRepository extends JpaRepository<BlogPost, Long> {

    Page<BlogPost> findByPublishedTrueOrderByPublishedAtDesc(Pageable pageable);

    List<BlogPost> findTop3ByPublishedTrueOrderByPublishedAtDesc();

    Optional<BlogPost> findBySlugAndPublishedTrue(String slug);

    List<BlogPost> findTop3ByPublishedTrueAndIdNotOrderByPublishedAtDesc(Long id);

    long countByPublishedTrue();

    Page<BlogPost> findAllByOrderByCreatedAtDesc(Pageable pageable);
}
