package com.eventhubindia.planner.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

/**
 * Request/response shapes for every /api/v1/planner/ai/** endpoint.
 *
 * Important honesty note (see PLANNER_AI_APPROACH.md shipped alongside this
 * module): none of these call an external LLM — the project has no AI SDK
 * dependency in pom.xml and no API key configured. Every "AI" feature here
 * is a deterministic recommendation/scoring/template engine. That's a
 * legitimate and common way to implement these features, and it's callable
 * synchronously with no external cost or latency — but it should be
 * described to users as "smart suggestions", not marketed as generative AI.
 */
public class AiDtos {

    // ---------- Vendor Recommendation ----------

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    public static class VendorRecommendationRequest {
        private UUID eventCategoryId;
        private UUID serviceId;
        private UUID cityId;
        @PositiveOrZero
        private BigDecimal budgetTotal;
        @PositiveOrZero
        private Integer maxResults;
    }

    @Getter
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class RecommendedVendor {
        private UUID vendorId;
        private String businessName;
        private String cityName;
        private BigDecimal avgRating;
        private int totalReviews;
        private boolean verified;
        /** 0-100 composite score: rating weight + verification + review volume. */
        private int matchScore;
    }

    // ---------- Package Recommendation ----------

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    public static class PackageRecommendationRequest {
        private UUID cityId;
        @NotNull(message = "budgetTotal is required")
        @PositiveOrZero
        private BigDecimal budgetTotal;
        @PositiveOrZero
        private Integer maxResults;
    }

    @Getter
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class RecommendedPackage {
        private UUID packageId;
        private String packageName;
        private UUID vendorId;
        private String vendorBusinessName;
        private BigDecimal totalPrice;
        private BigDecimal vendorAvgRating;
        /** How close totalPrice is to the requested budget, 0-100 (100 = exact match). */
        private int budgetFitPercent;
    }

    // ---------- Budget Estimate (Budget Calculator) ----------

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    public static class BudgetEstimateRequest {
        @NotNull(message = "eventCategoryId is required")
        private UUID eventCategoryId;
        @NotNull(message = "budgetTotal is required")
        @PositiveOrZero
        private BigDecimal budgetTotal;
        @PositiveOrZero
        private Integer guestCount;
        /** If set, persists the estimate as BudgetItem rows on this plan. */
        private UUID planId;
    }

    @Getter
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class BudgetEstimateLine {
        private String categoryLabel;
        private int percentOfBudget;
        private BigDecimal suggestedAmount;
        private BigDecimal perGuestAmount; // null if not a per-guest category or guestCount not given
    }

    @Getter
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class BudgetEstimateResponse {
        private String profileUsed; // e.g. "WEDDING", "BIRTHDAY", "CORPORATE", "GENERIC"
        private List<BudgetEstimateLine> lines;
        private boolean persistedToPlan;
    }

    // ---------- Timeline Generator ----------

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    public static class TimelineRequest {
        @NotNull(message = "eventCategoryId is required")
        private UUID eventCategoryId;
        @NotNull(message = "eventDate is required")
        private LocalDate eventDate;
    }

    @Getter
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class TimelineMilestone {
        private String task;
        private LocalDate targetDate;
        private boolean overdue;
    }

    @Getter
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class TimelineResponse {
        private String profileUsed;
        private List<TimelineMilestone> milestones;
    }

    // ---------- Smart Search ----------

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    public static class SmartSearchRequest {
        /** Free-text matched against vendor business name and offered service names. */
        private String keyword;
        private UUID cityId;
        private UUID serviceId;
        private BigDecimal minBudget;
        private BigDecimal maxBudget;
        @PositiveOrZero
        private Integer maxResults;
    }

    // reuses RecommendedVendor for results

    // ---------- AI Event Planner (composed) ----------

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    public static class GeneratePlanRequest {
        @NotNull(message = "eventCategoryId is required")
        private UUID eventCategoryId;
        private UUID cityId;
        @NotNull(message = "eventDate is required")
        private LocalDate eventDate;
        @NotNull(message = "budgetTotal is required")
        @PositiveOrZero
        private BigDecimal budgetTotal;
        @PositiveOrZero
        private Integer guestCount;
        private String title;
        /** If true, creates the EventPlan + BudgetItems rows; if false, this is a dry-run preview. */
        private boolean createPlan;
    }

    @Getter
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class GeneratePlanResponse {
        private UUID createdPlanId; // null if createPlan was false
        private BudgetEstimateResponse budgetEstimate;
        private TimelineResponse timeline;
        private List<RecommendedVendor> topVendors;
    }
}
