package com.eventhubindia.planner.service;

import com.eventhubindia.catalog.entity.EventCategory;
import com.eventhubindia.catalog.repository.EventCategoryRepository;
import com.eventhubindia.common.exception.ResourceNotFoundException;
import com.eventhubindia.planner.dto.AiDtos;
import com.eventhubindia.planner.entity.BudgetItem;
import com.eventhubindia.planner.entity.EventPlan;
import com.eventhubindia.planner.repository.BudgetItemRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * "Budget Calculator" AI feature: rule-based percentage-allocation
 * templates per event type, common in Indian event-planning practice
 * (wedding vendors quote venue/catering as the two dominant line items,
 * for example). Not a call to an external model — see AiDtos note.
 */
@Service
@RequiredArgsConstructor
public class BudgetEstimateService {

    private final EventCategoryRepository eventCategoryRepository;
    private final BudgetItemRepository budgetItemRepository;
    private final PlannerService plannerService;

    private static final Map<String, Integer> WEDDING = orderedMap(
            "Venue", 30, "Catering", 25, "Decoration", 15,
            "Photography & Video", 10, "Attire & Jewellery", 8,
            "Entertainment", 5, "Miscellaneous", 7
    );

    private static final Map<String, Integer> BIRTHDAY = orderedMap(
            "Venue", 20, "Catering", 30, "Decoration", 20,
            "Entertainment", 15, "Photography", 10, "Miscellaneous", 5
    );

    private static final Map<String, Integer> CORPORATE = orderedMap(
            "Venue", 25, "Catering", 25, "AV & Technology", 15,
            "Decoration", 10, "Photography", 10, "Miscellaneous", 15
    );

    private static final Map<String, Integer> GENERIC = orderedMap(
            "Venue", 25, "Catering", 25, "Decoration", 15,
            "Entertainment", 10, "Photography", 10, "Miscellaneous", 15
    );

    private static final java.util.Set<String> PER_GUEST_CATEGORIES =
            java.util.Set.of("Catering");

    @Transactional
    public AiDtos.BudgetEstimateResponse estimate(String actingUserId, AiDtos.BudgetEstimateRequest request) {
        EventCategory category = eventCategoryRepository.findById(request.getEventCategoryId())
                .orElseThrow(() -> new ResourceNotFoundException("Event category not found"));

        String profileKey = resolveProfileKey(category.getSlug());
        Map<String, Integer> profile = switch (profileKey) {
            case "WEDDING" -> WEDDING;
            case "BIRTHDAY" -> BIRTHDAY;
            case "CORPORATE" -> CORPORATE;
            default -> GENERIC;
        };

        List<AiDtos.BudgetEstimateLine> lines = profile.entrySet().stream()
                .map(e -> buildLine(e.getKey(), e.getValue(), request.getBudgetTotal(), request.getGuestCount()))
                .toList();

        boolean persisted = false;
        if (request.getPlanId() != null) {
            EventPlan plan = plannerService.loadOwnedPlanEntity(
                    java.util.UUID.fromString(actingUserId), request.getPlanId());
            for (AiDtos.BudgetEstimateLine line : lines) {
                budgetItemRepository.save(BudgetItem.builder()
                        .plan(plan)
                        .categoryLabel(line.getCategoryLabel())
                        .plannedAmount(line.getSuggestedAmount())
                        .actualAmount(BigDecimal.ZERO)
                        .build());
            }
            persisted = true;
        }

        return AiDtos.BudgetEstimateResponse.builder()
                .profileUsed(profileKey)
                .lines(lines)
                .persistedToPlan(persisted)
                .build();
    }

    private AiDtos.BudgetEstimateLine buildLine(String label, int percent, BigDecimal budgetTotal, Integer guestCount) {
        BigDecimal amount = budgetTotal
                .multiply(BigDecimal.valueOf(percent))
                .divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);

        BigDecimal perGuest = null;
        if (guestCount != null && guestCount > 0 && PER_GUEST_CATEGORIES.contains(label)) {
            perGuest = amount.divide(BigDecimal.valueOf(guestCount), 2, RoundingMode.HALF_UP);
        }

        return AiDtos.BudgetEstimateLine.builder()
                .categoryLabel(label)
                .percentOfBudget(percent)
                .suggestedAmount(amount)
                .perGuestAmount(perGuest)
                .build();
    }

    private String resolveProfileKey(String slug) {
        if (slug == null) return "GENERIC";
        String s = slug.toLowerCase();
        if (s.contains("wedding") || s.contains("engagement") || s.contains("sangeet")) return "WEDDING";
        if (s.contains("birthday") || s.contains("anniversary")) return "BIRTHDAY";
        if (s.contains("corporate") || s.contains("conference") || s.contains("business")) return "CORPORATE";
        return "GENERIC";
    }

    private static Map<String, Integer> orderedMap(Object... kv) {
        Map<String, Integer> map = new LinkedHashMap<>();
        for (int i = 0; i < kv.length; i += 2) {
            map.put((String) kv[i], (Integer) kv[i + 1]);
        }
        return map;
    }
}
