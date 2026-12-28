package com.eventhubindia.catalog.repository;

import com.eventhubindia.catalog.entity.EventCategory;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface EventCategoryRepository extends JpaRepository<EventCategory, UUID> {

    Optional<EventCategory> findBySlug(String slug);

    List<EventCategory> findByActiveTrue();
}
