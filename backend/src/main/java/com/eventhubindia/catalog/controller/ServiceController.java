package com.eventhubindia.catalog.controller;

import com.eventhubindia.catalog.dto.ServiceDto;
import com.eventhubindia.catalog.dto.ServiceUpsertRequest;
import com.eventhubindia.catalog.service.CatalogService;
import com.eventhubindia.common.response.ApiResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/catalog/services")
@RequiredArgsConstructor
@Tag(name = "Catalog - Services", description = "Decoration, Catering, DJ, Photography, etc.")
public class ServiceController {

    private final CatalogService catalogService;

    @GetMapping
    @Operation(summary = "List active services, optionally filtered by event category")
    public ResponseEntity<ApiResponse<List<ServiceDto>>> list(
            @RequestParam(required = false) UUID eventCategoryId) {
        List<ServiceDto> services = eventCategoryId != null
                ? catalogService.getServicesForEventCategory(eventCategoryId)
                : catalogService.getActiveServices();
        return ResponseEntity.ok(ApiResponse.success(services));
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN','SUPER_ADMIN')")
    @Operation(summary = "Create a new service")
    public ResponseEntity<ApiResponse<ServiceDto>> create(@Valid @RequestBody ServiceUpsertRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Service created", catalogService.createService(request)));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','SUPER_ADMIN')")
    @Operation(summary = "Update a service")
    public ResponseEntity<ApiResponse<ServiceDto>> update(
            @PathVariable UUID id, @Valid @RequestBody ServiceUpsertRequest request) {
        return ResponseEntity.ok(ApiResponse.success("Service updated", catalogService.updateService(id, request)));
    }
}
