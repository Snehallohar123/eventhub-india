package com.eventhubindia.planner.controller;

import com.eventhubindia.common.response.ApiResponse;
import com.eventhubindia.planner.dto.PlanDtos;
import com.eventhubindia.planner.service.PlannerService;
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

// Note: consistent with BookingController/ChatController elsewhere in this
// codebase, ownership (not role) is what's enforced — any authenticated
// user can call these, but PlannerService.loadOwnedPlan() guarantees a
// caller only ever sees/modifies plans where they are the customer_id.
@RestController
@RequestMapping("/api/v1/planner/plans")
@RequiredArgsConstructor
@Tag(name = "Planner - Plans", description = "Event plan CRUD (customer-owned)")
public class PlannerController {

    private final PlannerService plannerService;

    @PostMapping
    @Operation(summary = "Create a new event plan")
    public ResponseEntity<ApiResponse<PlanDtos.Response>> create(
            Authentication authentication, @Valid @RequestBody PlanDtos.CreateRequest request
    ) {
        var response = plannerService.create(currentUserId(authentication), request);
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.success(response));
    }

    @GetMapping("/mine")
    @Operation(summary = "List the current customer's event plans")
    public ResponseEntity<ApiResponse<List<PlanDtos.Response>>> listMine(Authentication authentication) {
        return ResponseEntity.ok(ApiResponse.success(plannerService.listMine(currentUserId(authentication))));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get one event plan (owner only)")
    public ResponseEntity<ApiResponse<PlanDtos.Response>> getById(
            Authentication authentication, @PathVariable UUID id
    ) {
        return ResponseEntity.ok(ApiResponse.success(plannerService.getById(currentUserId(authentication), id)));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update an event plan")
    public ResponseEntity<ApiResponse<PlanDtos.Response>> update(
            Authentication authentication, @PathVariable UUID id, @RequestBody PlanDtos.UpdateRequest request
    ) {
        return ResponseEntity.ok(ApiResponse.success(plannerService.update(currentUserId(authentication), id, request)));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete (soft) an event plan")
    public ResponseEntity<ApiResponse<Void>> delete(Authentication authentication, @PathVariable UUID id) {
        plannerService.delete(currentUserId(authentication), id);
        return ResponseEntity.ok(ApiResponse.success("Plan deleted", null));
    }

    static UUID currentUserId(Authentication authentication) {
        return UUID.fromString(authentication.getName());
    }
}
