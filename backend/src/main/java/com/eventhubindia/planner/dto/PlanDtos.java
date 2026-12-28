package com.eventhubindia.planner.dto;

import jakarta.validation.constraints.FutureOrPresent;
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

public class PlanDtos {

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    public static class CreateRequest {
        private String title;

        @NotNull(message = "eventCategoryId is required")
        private UUID eventCategoryId;

        private UUID cityId;

        @NotNull(message = "eventDate is required")
        @FutureOrPresent(message = "eventDate cannot be in the past")
        private LocalDate eventDate;

        @PositiveOrZero(message = "budgetTotal cannot be negative")
        private BigDecimal budgetTotal;

        @PositiveOrZero(message = "guestCountEstimate cannot be negative")
        private Integer guestCountEstimate;
    }

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    public static class UpdateRequest {
        private String title;
        private UUID cityId;
        private LocalDate eventDate;
        private BigDecimal budgetTotal;
        private Integer guestCountEstimate;
    }

    @Getter
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Response {
        private UUID id;
        private String title;
        private UUID eventCategoryId;
        private String eventCategoryName;
        private UUID cityId;
        private String cityName;
        private LocalDate eventDate;
        private BigDecimal budgetTotal;
        private Integer guestCountEstimate;
        private long daysUntilEvent;
    }
}
