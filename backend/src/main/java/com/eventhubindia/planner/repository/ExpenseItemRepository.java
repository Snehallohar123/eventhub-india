package com.eventhubindia.planner.repository;

import com.eventhubindia.planner.entity.ExpenseItem;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface ExpenseItemRepository extends JpaRepository<ExpenseItem, UUID> {

    List<ExpenseItem> findByPlanId(UUID planId);
}
