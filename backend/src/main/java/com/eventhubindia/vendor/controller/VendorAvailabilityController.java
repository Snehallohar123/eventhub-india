package com.eventhubindia.vendor.controller;

import com.eventhubindia.common.response.ApiResponse;
import com.eventhubindia.vendor.dto.VendorAvailabilityDtos;
import com.eventhubindia.vendor.service.VendorAvailabilityService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/vendors")
@RequiredArgsConstructor
@Tag(name = "Vendor - Availability", description = "Vendor booking calendar")
public class VendorAvailabilityController {

    private final VendorAvailabilityService vendorAvailabilityService;

    @PutMapping("/me/availability")
    @Operation(summary = "Set the current vendor's availability for one or more dates")
    public ResponseEntity<ApiResponse<Void>> setAvailability(
            Authentication authentication,
            @Valid @RequestBody VendorAvailabilityDtos.SetAvailabilityRequest request
    ) {
        vendorAvailabilityService.setAvailability(currentUserId(authentication), request);
        return ResponseEntity.ok(ApiResponse.success("Availability updated", null));
    }

    @GetMapping("/{vendorId}/availability")
    @Operation(summary = "Get a vendor's availability for a date range")
    public ResponseEntity<ApiResponse<List<VendorAvailabilityDtos.Response>>> getAvailability(
            @PathVariable UUID vendorId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate start,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate end
    ) {
        return ResponseEntity.ok(ApiResponse.success(vendorAvailabilityService.getAvailability(vendorId, start, end)));
    }

    private UUID currentUserId(Authentication authentication) {
        return UUID.fromString(authentication.getName());
    }
}
