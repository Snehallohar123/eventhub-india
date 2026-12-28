package com.eventhubindia.admin.repository;

import com.eventhubindia.admin.entity.PlatformConfig;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface PlatformConfigRepository extends JpaRepository<PlatformConfig, UUID> {

    Optional<PlatformConfig> findByKey(String key);
}
