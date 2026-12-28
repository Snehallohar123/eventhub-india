package com.eventhubindia.planner.service;

import com.eventhubindia.common.exception.ResourceNotFoundException;
import com.eventhubindia.planner.dto.BudgetItemDtos;
import com.eventhubindia.planner.dto.ExpenseItemDtos;
import com.eventhubindia.planner.entity.BudgetItem;
import com.eventhubindia.planner.entity.EventPlan;
import com.eventhubindia.planner.entity.ExpenseItem;
import com.eventhubindia.planner.repository.BudgetItemRepository;
import com.eventhubindia.planner.repository.ExpenseItemRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ExpenseItemService {

    private final ExpenseItemRepository expenseItemRepository;
    private final BudgetItemRepository budgetItemRepository;
    private final PlannerService plannerService;

    @Transactional
    public ExpenseItemDtos.Response add(UUID customerUserId, UUID planId, ExpenseItemDtos.CreateRequest request) {
        EventPlan plan = plannerService.loadOwnedPlanEntity(customerUserId, planId);

        ExpenseItem item = ExpenseItem.builder()
                .plan(plan)
                .description(request.getDescription())
                .amount(request.getAmount())
                .paid(request.isPaid())
                .dueDate(request.getDueDate())
                .build();

        return toDto(expenseItemRepository.save(item));
    }

    @Transactional(readOnly = true)
    public List<ExpenseItemDtos.Response> list(UUID customerUserId, UUID planId) {
        plannerService.loadOwnedPlanEntity(customerUserId, planId);
        return expenseItemRepository.findByPlanId(planId).stream().map(this::toDto).toList();
    }

    @Transactional
    public ExpenseItemDtos.Response update(UUID customerUserId, UUID planId, UUID itemId, ExpenseItemDtos.UpdateRequest request) {
        plannerService.loadOwnedPlanEntity(customerUserId, planId);
        ExpenseItem item = loadItemInPlan(planId, itemId);

        if (request.getDescription() != null) item.setDescription(request.getDescription());
        if (request.getAmount() != null) item.setAmount(request.getAmount());
        if (request.getPaid() != null) item.setPaid(request.getPaid());
        if (request.getDueDate() != null) item.setDueDate(request.getDueDate());

        return toDto(expenseItemRepository.save(item));
    }

    @Transactional
    public void delete(UUID customerUserId, UUID planId, UUID itemId) {
        plannerService.loadOwnedPlanEntity(customerUserId, planId);
        ExpenseItem item = loadItemInPlan(planId, itemId);
        item.markDeleted();
        expenseItemRepository.save(item);
    }

    /** Powers the "Expense Calculator" AI feature. */
    @Transactional(readOnly = true)
    public ExpenseItemDtos.SummaryResponse summary(UUID customerUserId, UUID planId) {
        EventPlan plan = plannerService.loadOwnedPlanEntity(customerUserId, planId);

        List<BudgetItem> budgetItems = budgetItemRepository.findByPlanId(planId);
        List<ExpenseItem> expenses = expenseItemRepository.findByPlanId(planId);

        BigDecimal totalPlanned = budgetItems.stream()
                .map(BudgetItem::getPlannedAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal totalActual = expenses.stream()
                .map(ExpenseItem::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal totalPaid = expenses.stream()
                .filter(ExpenseItem::isPaid)
                .map(ExpenseItem::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal totalDue = totalActual.subtract(totalPaid);

        BigDecimal budgetTotal = plan.getBudgetTotal() != null ? plan.getBudgetTotal() : totalPlanned;
        BigDecimal remaining = budgetTotal.subtract(totalActual);

        List<String> overBudget = budgetItems.stream()
                .filter(b -> b.getActualAmount() != null && b.getActualAmount().compareTo(b.getPlannedAmount()) > 0)
                .map(BudgetItem::getCategoryLabel)
                .toList();

        return ExpenseItemDtos.SummaryResponse.builder()
                .budgetTotal(budgetTotal)
                .totalPlanned(totalPlanned)
                .totalActualSpent(totalActual)
                .totalPaid(totalPaid)
                .totalDue(totalDue)
                .remainingBudget(remaining)
                .overBudgetCategories(overBudget)
                .build();
    }

    private ExpenseItem loadItemInPlan(UUID planId, UUID itemId) {
        ExpenseItem item = expenseItemRepository.findById(itemId)
                .orElseThrow(() -> new ResourceNotFoundException("Expense item not found"));
        if (!item.getPlan().getId().equals(planId)) {
            throw new ResourceNotFoundException("Expense item not found on this plan");
        }
        return item;
    }

    private ExpenseItemDtos.Response toDto(ExpenseItem item) {
        boolean overdue = !item.isPaid() && item.getDueDate() != null && item.getDueDate().isBefore(LocalDate.now());
        return ExpenseItemDtos.Response.builder()
                .id(item.getId())
                .description(item.getDescription())
                .amount(item.getAmount())
                .paid(item.isPaid())
                .dueDate(item.getDueDate())
                .overdue(overdue)
                .build();
    }
}
