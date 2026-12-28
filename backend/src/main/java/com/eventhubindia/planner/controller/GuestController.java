package com.eventhubindia.planner.controller;

import com.eventhubindia.common.response.ApiResponse;
import com.eventhubindia.planner.dto.GuestDtos;
import com.eventhubindia.planner.service.GuestService;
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
@RequestMapping("/api/v1/planner/plans/{planId}/guests")
@RequiredArgsConstructor
@Tag(name = "Planner - Guests", description = "Guest list management + the Guest Calculator AI feature")
public class GuestController {

    private final GuestService guestService;

    @PostMapping
    @Operation(summary = "Add a guest to a plan")
    public ResponseEntity<ApiResponse<GuestDtos.Response>> add(
            Authentication authentication, @PathVariable UUID planId, @Valid @RequestBody GuestDtos.CreateRequest request
    ) {
        var response = guestService.add(PlannerController.currentUserId(authentication), planId, request);
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.success(response));
    }

    @GetMapping
    @Operation(summary = "List guests on a plan")
    public ResponseEntity<ApiResponse<List<GuestDtos.Response>>> list(Authentication authentication, @PathVariable UUID planId) {
        return ResponseEntity.ok(ApiResponse.success(guestService.list(PlannerController.currentUserId(authentication), planId)));
    }

    @PutMapping("/{guestId}")
    @Operation(summary = "Update a guest (e.g. record RSVP)")
    public ResponseEntity<ApiResponse<GuestDtos.Response>> update(
            Authentication authentication, @PathVariable UUID planId, @PathVariable UUID guestId,
            @RequestBody GuestDtos.UpdateRequest request
    ) {
        var response = guestService.update(PlannerController.currentUserId(authentication), planId, guestId, request);
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    @DeleteMapping("/{guestId}")
    @Operation(summary = "Remove a guest")
    public ResponseEntity<ApiResponse<Void>> delete(
            Authentication authentication, @PathVariable UUID planId, @PathVariable UUID guestId
    ) {
        guestService.delete(PlannerController.currentUserId(authentication), planId, guestId);
        return ResponseEntity.ok(ApiResponse.success("Guest removed", null));
    }

    @GetMapping("/summary")
    @Operation(summary = "Guest Calculator: RSVP headcount projection for this plan")
    public ResponseEntity<ApiResponse<GuestDtos.SummaryResponse>> summary(Authentication authentication, @PathVariable UUID planId) {
        return ResponseEntity.ok(ApiResponse.success(guestService.summary(PlannerController.currentUserId(authentication), planId)));
    }
}
