package com.eventhubindia.planner.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

public class ExpenseItemDtos {

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    public static class CreateRequest {
        @NotBlank(message = "description is required")
        private String description;

        @NotNull(message = "amount is required")
        @PositiveOrZero
        private BigDecimal amount;

        private boolean paid;
        private LocalDate dueDate;
    }

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    public static class UpdateRequest {
        private String description;
        private BigDecimal amount;
        private Boolean paid;
        private LocalDate dueDate;
    }

    @Getter
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Response {
        private UUID id;
        private String description;
        private BigDecimal amount;
        private boolean paid;
        private LocalDate dueDate;
        private boolean overdue;
    }

    /** Backs the "Expense Calculator" AI feature: /planner/plans/{id}/expenses/summary */
    @Getter
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class SummaryResponse {
        private BigDecimal budgetTotal;
        private BigDecimal totalPlanned;
        private BigDecimal totalActualSpent;
        private BigDecimal totalPaid;
        private BigDecimal totalDue;
        private BigDecimal remainingBudget;
        private java.util.List<String> overBudgetCategories;
    }
}
