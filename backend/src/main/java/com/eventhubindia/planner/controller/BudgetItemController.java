package com.eventhubindia.planner.controller;

import com.eventhubindia.common.response.ApiResponse;
import com.eventhubindia.planner.dto.BudgetItemDtos;
import com.eventhubindia.planner.service.BudgetItemService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/planner/plans/{planId}/budget-items")
@RequiredArgsConstructor
@Tag(name = "Planner - Budget Items", description = "Manual budget line items for a plan")
public class BudgetItemController {

    private final BudgetItemService budgetItemService;

    @PostMapping
    @Operation(summary = "Add a budget line item")
    public ResponseEntity<ApiResponse<BudgetItemDtos.Response>> add(
            Authentication authentication, @PathVariable UUID planId, @Valid @RequestBody BudgetItemDtos.CreateRequest request
    ) {
        var response = budgetItemService.add(PlannerController.currentUserId(authentication), planId, request);
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.success(response));
    }

    @GetMapping
    @Operation(summary = "List budget items on a plan")
    public ResponseEntity<ApiResponse<List<BudgetItemDtos.Response>>> list(Authentication authentication, @PathVariable UUID planId) {
        return ResponseEntity.ok(ApiResponse.success(budgetItemService.list(PlannerController.currentUserId(authentication), planId)));
    }

    @PutMapping("/{itemId}")
    @Operation(summary = "Update a budget item")
    public ResponseEntity<ApiResponse<BudgetItemDtos.Response>> update(
            Authentication authentication, @PathVariable UUID planId, @PathVariable UUID itemId,
            @RequestBody BudgetItemDtos.UpdateRequest request
    ) {
        var response = budgetItemService.update(PlannerController.currentUserId(authentication), planId, itemId, request);
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    @DeleteMapping("/{itemId}")
    @Operation(summary = "Remove a budget item")
    public ResponseEntity<ApiResponse<Void>> delete(
            Authentication authentication, @PathVariable UUID planId, @PathVariable UUID itemId
    ) {
        budgetItemService.delete(PlannerController.currentUserId(authentication), planId, itemId);
        return ResponseEntity.ok(ApiResponse.success("Budget item removed", null));
    }
}
