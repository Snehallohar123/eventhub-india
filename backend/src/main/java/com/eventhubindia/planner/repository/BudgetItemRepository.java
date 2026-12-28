package com.eventhubindia.planner.repository;

import com.eventhubindia.planner.entity.BudgetItem;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface BudgetItemRepository extends JpaRepository<BudgetItem, UUID> {

    List<BudgetItem> findByPlanId(UUID planId);
}
