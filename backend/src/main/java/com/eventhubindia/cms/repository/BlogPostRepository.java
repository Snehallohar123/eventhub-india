package com.eventhubindia.cms.repository;

import com.eventhubindia.cms.entity.BlogPost;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.OffsetDateTime;
import java.util.Optional;
import java.util.UUID;

public interface BlogPostRepository extends JpaRepository<BlogPost, UUID> {
    Optional<BlogPost> findBySlug(String slug);
    Optional<BlogPost> findBySlugAndPublishedAtIsNotNullAndPublishedAtLessThanEqual(String slug, OffsetDateTime now);
    Page<BlogPost> findByPublishedAtIsNotNullAndPublishedAtLessThanEqualOrderByPublishedAtDesc(OffsetDateTime now, Pageable pageable);
    Page<BlogPost> findAllByOrderByCreatedAtDesc(Pageable pageable);
    boolean existsBySlug(String slug);
}
