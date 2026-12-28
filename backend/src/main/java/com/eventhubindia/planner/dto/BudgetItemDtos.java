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
import java.util.UUID;

public class BudgetItemDtos {

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    public static class CreateRequest {
        @NotBlank(message = "categoryLabel is required")
        private String categoryLabel;

        @NotNull(message = "plannedAmount is required")
        @PositiveOrZero
        private BigDecimal plannedAmount;

        @PositiveOrZero
        private BigDecimal actualAmount;
    }

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    public static class UpdateRequest {
        private String categoryLabel;
        private BigDecimal plannedAmount;
        private BigDecimal actualAmount;
    }

    @Getter
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Response {
        private UUID id;
        private String categoryLabel;
        private BigDecimal plannedAmount;
        private BigDecimal actualAmount;
        private BigDecimal variance;
    }
}
