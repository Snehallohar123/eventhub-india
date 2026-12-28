package com.eventhubindia.catalog.controller;

import com.eventhubindia.catalog.dto.CityDto;
import com.eventhubindia.catalog.dto.StateDto;
import com.eventhubindia.catalog.service.CatalogService;
import com.eventhubindia.common.response.ApiResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/catalog")
@RequiredArgsConstructor
@Tag(name = "Catalog - Locations", description = "States, cities, and villages served")
public class LocationController {

    private final CatalogService catalogService;

    @GetMapping("/states")
    @Operation(summary = "List all states")
    public ResponseEntity<ApiResponse<List<StateDto>>> states() {
        return ResponseEntity.ok(ApiResponse.success(catalogService.getAllStates()));
    }

    @GetMapping("/cities")
    @Operation(summary = "List cities, optionally filtered by state")
    public ResponseEntity<ApiResponse<List<CityDto>>> cities(@RequestParam(required = false) UUID stateId) {
        return ResponseEntity.ok(ApiResponse.success(catalogService.getCitiesByState(stateId)));
    }
}
