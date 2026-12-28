package com.eventhubindia.planner.controller;

import com.eventhubindia.common.response.ApiResponse;
import com.eventhubindia.planner.dto.ExpenseItemDtos;
import com.eventhubindia.planner.service.ExpenseItemService;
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
@RequestMapping("/api/v1/planner/plans/{planId}/expenses")
@RequiredArgsConstructor
@Tag(name = "Planner - Expenses", description = "Expense tracking + the Expense Calculator AI feature")
public class ExpenseItemController {

    private final ExpenseItemService expenseItemService;

    @PostMapping
    @Operation(summary = "Add an expense")
    public ResponseEntity<ApiResponse<ExpenseItemDtos.Response>> add(
            Authentication authentication, @PathVariable UUID planId, @Valid @RequestBody ExpenseItemDtos.CreateRequest request
    ) {
        var response = expenseItemService.add(PlannerController.currentUserId(authentication), planId, request);
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.success(response));
    }

    @GetMapping
    @Operation(summary = "List expenses on a plan")
    public ResponseEntity<ApiResponse<List<ExpenseItemDtos.Response>>> list(Authentication authentication, @PathVariable UUID planId) {
        return ResponseEntity.ok(ApiResponse.success(expenseItemService.list(PlannerController.currentUserId(authentication), planId)));
    }

    @PutMapping("/{expenseId}")
    @Operation(summary = "Update an expense (e.g. mark paid)")
    public ResponseEntity<ApiResponse<ExpenseItemDtos.Response>> update(
            Authentication authentication, @PathVariable UUID planId, @PathVariable UUID expenseId,
            @RequestBody ExpenseItemDtos.UpdateRequest request
    ) {
        var response = expenseItemService.update(PlannerController.currentUserId(authentication), planId, expenseId, request);
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    @DeleteMapping("/{expenseId}")
    @Operation(summary = "Remove an expense")
    public ResponseEntity<ApiResponse<Void>> delete(
            Authentication authentication, @PathVariable UUID planId, @PathVariable UUID expenseId
    ) {
        expenseItemService.delete(PlannerController.currentUserId(authentication), planId, expenseId);
        return ResponseEntity.ok(ApiResponse.success("Expense removed", null));
    }

    @GetMapping("/summary")
    @Operation(summary = "Expense Calculator: planned vs actual spend, remaining budget")
    public ResponseEntity<ApiResponse<ExpenseItemDtos.SummaryResponse>> summary(Authentication authentication, @PathVariable UUID planId) {
        return ResponseEntity.ok(ApiResponse.success(expenseItemService.summary(PlannerController.currentUserId(authentication), planId)));
    }
}
