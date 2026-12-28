package com.eventhubindia.planner.service;

import com.eventhubindia.planner.dto.AiDtos;
import com.eventhubindia.planner.dto.PlanDtos;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

/**
 * "AI Event Planner": the composed feature. Given a category, city,
 * budget, date and guest count, it produces a budget breakdown, a prep
 * timeline, and a shortlist of matching vendors in one call — and
 * optionally creates the EventPlan + BudgetItem rows so the customer
 * doesn't have to re-enter anything they already told the API.
 */
@Service
@RequiredArgsConstructor
public class AiPlannerService {

    private final PlannerService plannerService;
    private final BudgetEstimateService budgetEstimateService;
    private final TimelineGeneratorService timelineGeneratorService;
    private final VendorRecommendationService vendorRecommendationService;

    @Transactional
    public AiDtos.GeneratePlanResponse generate(UUID customerUserId, AiDtos.GeneratePlanRequest request) {
        UUID createdPlanId = null;

        if (request.isCreatePlan()) {
            PlanDtos.CreateRequest planRequest = new PlanDtos.CreateRequest(
                    request.getTitle(),
                    request.getEventCategoryId(),
                    request.getCityId(),
                    request.getEventDate(),
                    request.getBudgetTotal(),
                    request.getGuestCount()
            );
            createdPlanId = plannerService.create(customerUserId, planRequest).getId();
        }

        AiDtos.BudgetEstimateRequest budgetRequest = new AiDtos.BudgetEstimateRequest(
                request.getEventCategoryId(), request.getBudgetTotal(), request.getGuestCount(), createdPlanId
        );
        AiDtos.BudgetEstimateResponse budgetEstimate =
                budgetEstimateService.estimate(customerUserId.toString(), budgetRequest);

        AiDtos.TimelineResponse timeline = timelineGeneratorService.generate(
                new AiDtos.TimelineRequest(request.getEventCategoryId(), request.getEventDate())
        );

        AiDtos.VendorRecommendationRequest vendorRequest = new AiDtos.VendorRecommendationRequest(
                request.getEventCategoryId(), null, request.getCityId(), request.getBudgetTotal(), 5
        );
        var topVendors = vendorRecommendationService.recommendVendors(vendorRequest);

        return AiDtos.GeneratePlanResponse.builder()
                .createdPlanId(createdPlanId)
                .budgetEstimate(budgetEstimate)
                .timeline(timeline)
                .topVendors(topVendors)
                .build();
    }
}
