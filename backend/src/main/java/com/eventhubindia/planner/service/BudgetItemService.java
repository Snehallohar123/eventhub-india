package com.eventhubindia.planner.service;

import com.eventhubindia.common.exception.ResourceNotFoundException;
import com.eventhubindia.planner.dto.BudgetItemDtos;
import com.eventhubindia.planner.entity.BudgetItem;
import com.eventhubindia.planner.entity.EventPlan;
import com.eventhubindia.planner.repository.BudgetItemRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class BudgetItemService {

    private final BudgetItemRepository budgetItemRepository;
    private final PlannerService plannerService;

    @Transactional
    public BudgetItemDtos.Response add(UUID customerUserId, UUID planId, BudgetItemDtos.CreateRequest request) {
        EventPlan plan = plannerService.loadOwnedPlanEntity(customerUserId, planId);

        BudgetItem item = BudgetItem.builder()
                .plan(plan)
                .categoryLabel(request.getCategoryLabel())
                .plannedAmount(request.getPlannedAmount())
                .actualAmount(request.getActualAmount() != null ? request.getActualAmount() : BigDecimal.ZERO)
                .build();

        return toDto(budgetItemRepository.save(item));
    }

    @Transactional(readOnly = true)
    public List<BudgetItemDtos.Response> list(UUID customerUserId, UUID planId) {
        plannerService.loadOwnedPlanEntity(customerUserId, planId);
        return budgetItemRepository.findByPlanId(planId).stream().map(this::toDto).toList();
    }

    @Transactional
    public BudgetItemDtos.Response update(UUID customerUserId, UUID planId, UUID itemId, BudgetItemDtos.UpdateRequest request) {
        plannerService.loadOwnedPlanEntity(customerUserId, planId);
        BudgetItem item = loadItemInPlan(planId, itemId);

        if (request.getCategoryLabel() != null) item.setCategoryLabel(request.getCategoryLabel());
        if (request.getPlannedAmount() != null) item.setPlannedAmount(request.getPlannedAmount());
        if (request.getActualAmount() != null) item.setActualAmount(request.getActualAmount());

        return toDto(budgetItemRepository.save(item));
    }

    @Transactional
    public void delete(UUID customerUserId, UUID planId, UUID itemId) {
        plannerService.loadOwnedPlanEntity(customerUserId, planId);
        BudgetItem item = loadItemInPlan(planId, itemId);
        item.markDeleted();
        budgetItemRepository.save(item);
    }

    private BudgetItem loadItemInPlan(UUID planId, UUID itemId) {
        BudgetItem item = budgetItemRepository.findById(itemId)
                .orElseThrow(() -> new ResourceNotFoundException("Budget item not found"));
        if (!item.getPlan().getId().equals(planId)) {
            throw new ResourceNotFoundException("Budget item not found on this plan");
        }
        return item;
    }

    private BudgetItemDtos.Response toDto(BudgetItem item) {
        BigDecimal actual = item.getActualAmount() != null ? item.getActualAmount() : BigDecimal.ZERO;
        return BudgetItemDtos.Response.builder()
                .id(item.getId())
                .categoryLabel(item.getCategoryLabel())
                .plannedAmount(item.getPlannedAmount())
                .actualAmount(actual)
                .variance(item.getPlannedAmount().subtract(actual))
                .build();
    }
}
