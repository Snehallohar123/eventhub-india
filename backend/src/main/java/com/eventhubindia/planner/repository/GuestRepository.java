package com.eventhubindia.planner.repository;

import com.eventhubindia.planner.entity.Guest;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface GuestRepository extends JpaRepository<Guest, UUID> {

    List<Guest> findByPlanId(UUID planId);
}
