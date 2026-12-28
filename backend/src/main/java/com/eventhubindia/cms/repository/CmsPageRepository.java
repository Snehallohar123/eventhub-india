package com.eventhubindia.cms.repository;

import com.eventhubindia.cms.entity.CmsPage;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface CmsPageRepository extends JpaRepository<CmsPage, UUID> {
    Optional<CmsPage> findBySlug(String slug);
    Optional<CmsPage> findBySlugAndPublishedTrue(String slug);
    boolean existsBySlug(String slug);
}
