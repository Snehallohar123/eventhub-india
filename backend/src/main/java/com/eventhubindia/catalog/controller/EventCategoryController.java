package com.eventhubindia.catalog.controller;

import com.eventhubindia.catalog.dto.EventCategoryDto;
import com.eventhubindia.catalog.dto.EventCategoryUpsertRequest;
import com.eventhubindia.catalog.service.CatalogService;
import com.eventhubindia.common.response.ApiResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/catalog/event-categories")
@RequiredArgsConstructor
@Tag(name = "Catalog - Event Categories", description = "Wedding, Birthday, Corporate, etc.")
public class EventCategoryController {

    private final CatalogService catalogService;

    @GetMapping
    @Operation(summary = "List all active event categories (public)")
    public ResponseEntity<ApiResponse<List<EventCategoryDto>>> list() {
        return ResponseEntity.ok(ApiResponse.success(catalogService.getActiveEventCategories()));
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN','SUPER_ADMIN')")
    @Operation(summary = "Create a new event category")
    public ResponseEntity<ApiResponse<EventCategoryDto>> create(@Valid @RequestBody EventCategoryUpsertRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Event category created", catalogService.createEventCategory(request)));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','SUPER_ADMIN')")
    @Operation(summary = "Update an event category")
    public ResponseEntity<ApiResponse<EventCategoryDto>> update(
            @PathVariable UUID id, @Valid @RequestBody EventCategoryUpsertRequest request) {
        return ResponseEntity.ok(ApiResponse.success("Event category updated", catalogService.updateEventCategory(id, request)));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','SUPER_ADMIN')")
    @Operation(summary = "Deactivate (soft-remove) an event category")
    public ResponseEntity<ApiResponse<Void>> deactivate(@PathVariable UUID id) {
        catalogService.deactivateEventCategory(id);
        return ResponseEntity.ok(ApiResponse.success("Event category deactivated", null));
    }
}
