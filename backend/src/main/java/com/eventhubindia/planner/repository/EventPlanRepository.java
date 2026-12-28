package com.eventhubindia.planner.repository;

import com.eventhubindia.planner.entity.EventPlan;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface EventPlanRepository extends JpaRepository<EventPlan, UUID> {

    List<EventPlan> findByCustomerIdOrderByEventDateAsc(UUID customerId);
}
