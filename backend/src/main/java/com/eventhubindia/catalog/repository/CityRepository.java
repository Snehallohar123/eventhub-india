package com.eventhubindia.catalog.repository;

import com.eventhubindia.catalog.entity.City;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface CityRepository extends JpaRepository<City, UUID> {

    List<City> findByStateId(UUID stateId);
}
