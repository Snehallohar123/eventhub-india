package com.eventhubindia.planner.controller;

import com.eventhubindia.common.response.ApiResponse;
import com.eventhubindia.planner.dto.AiDtos;
import com.eventhubindia.planner.service.AiPlannerService;
import com.eventhubindia.planner.service.BudgetEstimateService;
import com.eventhubindia.planner.service.TimelineGeneratorService;
import com.eventhubindia.planner.service.VendorRecommendationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * All eight AI-features-list endpoints live here: AI Event Planner,
 * Budget Calculator, Vendor Recommendation, Package Recommendation,
 * Timeline Generator and Smart Search. (Guest Calculator and Expense
 * Calculator are plan-scoped, so they live as /summary endpoints on
 * GuestController and ExpenseItemController instead.)
 *
 * These are rule-based / scoring engines, not calls to an external LLM —
 * see the class-level note on AiDtos for why, and what it would take to
 * add real generative AI later.
 */
@RestController
@RequestMapping("/api/v1/planner/ai")
@RequiredArgsConstructor
@Tag(name = "Planner - AI", description = "Smart recommendations, budget/timeline generation (rule-based, see docs)")
public class PlannerAiController {

    private final VendorRecommendationService vendorRecommendationService;
    private final BudgetEstimateService budgetEstimateService;
    private final TimelineGeneratorService timelineGeneratorService;
    private final AiPlannerService aiPlannerService;

    @PostMapping("/recommend-vendors")
    @Operation(summary = "Vendor Recommendation: ranked vendor shortlist for a category/city/budget")
    public ResponseEntity<ApiResponse<List<AiDtos.RecommendedVendor>>> recommendVendors(
            @RequestBody AiDtos.VendorRecommendationRequest request
    ) {
        return ResponseEntity.ok(ApiResponse.success(vendorRecommendationService.recommendVendors(request)));
    }

    @PostMapping("/recommend-packages")
    @Operation(summary = "Package Recommendation: vendor packages ranked by fit to a target budget")
    public ResponseEntity<ApiResponse<List<AiDtos.RecommendedPackage>>> recommendPackages(
            @Valid @RequestBody AiDtos.PackageRecommendationRequest request
    ) {
        return ResponseEntity.ok(ApiResponse.success(vendorRecommendationService.recommendPackages(request)));
    }

    @PostMapping("/smart-search")
    @Operation(summary = "Smart Search: keyword + filters across vendors, ranked by match score")
    public ResponseEntity<ApiResponse<List<AiDtos.RecommendedVendor>>> smartSearch(
            @RequestBody AiDtos.SmartSearchRequest request
    ) {
        return ResponseEntity.ok(ApiResponse.success(vendorRecommendationService.smartSearch(request)));
    }

    @PostMapping("/budget-estimate")
    @Operation(summary = "Budget Calculator: percentage-based budget breakdown for an event category")
    public ResponseEntity<ApiResponse<AiDtos.BudgetEstimateResponse>> budgetEstimate(
            Authentication authentication, @Valid @RequestBody AiDtos.BudgetEstimateRequest request
    ) {
        var response = budgetEstimateService.estimate(authentication.getName(), request);
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    @PostMapping("/generate-timeline")
    @Operation(summary = "Timeline Generator: prep milestones counted back from the event date")
    public ResponseEntity<ApiResponse<AiDtos.TimelineResponse>> generateTimeline(
            @Valid @RequestBody AiDtos.TimelineRequest request
    ) {
        return ResponseEntity.ok(ApiResponse.success(timelineGeneratorService.generate(request)));
    }

    @PostMapping("/generate-plan")
    @Operation(summary = "AI Event Planner: composed budget + timeline + vendor shortlist, optionally saved as a plan")
    public ResponseEntity<ApiResponse<AiDtos.GeneratePlanResponse>> generatePlan(
            Authentication authentication, @Valid @RequestBody AiDtos.GeneratePlanRequest request
    ) {
        var response = aiPlannerService.generate(PlannerController.currentUserId(authentication), request);
        return ResponseEntity.ok(ApiResponse.success(response));
    }
}
