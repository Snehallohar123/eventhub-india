package com.eventhubindia.catalog.repository;

import com.eventhubindia.catalog.entity.ServiceEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ServiceRepository extends JpaRepository<ServiceEntity, UUID> {

    Optional<ServiceEntity> findBySlug(String slug);

    List<ServiceEntity> findByActiveTrue();

    List<ServiceEntity> findByEventCategories_Id(UUID eventCategoryId);
}
