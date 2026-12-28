package com.eventhubindia.catalog.repository;

import com.eventhubindia.catalog.entity.State;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface StateRepository extends JpaRepository<State, UUID> {
}
