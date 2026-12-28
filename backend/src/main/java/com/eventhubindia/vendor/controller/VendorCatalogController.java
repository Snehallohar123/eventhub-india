package com.eventhubindia.vendor.controller;

import com.eventhubindia.common.response.ApiResponse;
import com.eventhubindia.vendor.dto.VendorListingDtos;
import com.eventhubindia.vendor.dto.VendorPackageDtos;
import com.eventhubindia.vendor.dto.VendorServiceOfferingDtos;
import com.eventhubindia.vendor.service.VendorCatalogService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/vendors")
@RequiredArgsConstructor
@Tag(name = "Vendor - Catalog", description = "A vendor's service offerings, priced listings, and packages")
public class VendorCatalogController {

    private final VendorCatalogService vendorCatalogService;

    @PostMapping("/me/services")
    @Operation(summary = "Add a catalog service the current vendor offers (e.g. Photography)")
    public ResponseEntity<ApiResponse<VendorServiceOfferingDtos.Response>> addServiceOffering(
            Authentication authentication,
            @Valid @RequestBody VendorServiceOfferingDtos.CreateRequest request
    ) {
        var result = vendorCatalogService.addServiceOffering(currentUserId(authentication), request);
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.success(result));
    }

    @GetMapping("/{vendorId}/services")
    @Operation(summary = "List a vendor's service offerings")
    public ResponseEntity<ApiResponse<List<VendorServiceOfferingDtos.Response>>> getServiceOfferings(@PathVariable UUID vendorId) {
        return ResponseEntity.ok(ApiResponse.success(vendorCatalogService.getServiceOfferings(vendorId)));
    }

    @PostMapping("/me/listings")
    @Operation(summary = "Add a priced listing under one of the current vendor's service offerings")
    public ResponseEntity<ApiResponse<VendorListingDtos.Response>> addListing(
            Authentication authentication,
            @Valid @RequestBody VendorListingDtos.CreateRequest request
    ) {
        var result = vendorCatalogService.addListing(currentUserId(authentication), request);
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.success(result));
    }

    @GetMapping("/{vendorId}/listings")
    @Operation(summary = "List a vendor's priced listings")
    public ResponseEntity<ApiResponse<List<VendorListingDtos.Response>>> getListings(@PathVariable UUID vendorId) {
        return ResponseEntity.ok(ApiResponse.success(vendorCatalogService.getListingsForVendor(vendorId)));
    }

    @PostMapping("/me/packages")
    @Operation(summary = "Create a package bundling several of the current vendor's listings")
    public ResponseEntity<ApiResponse<VendorPackageDtos.Response>> createPackage(
            Authentication authentication,
            @Valid @RequestBody VendorPackageDtos.CreateRequest request
    ) {
        var result = vendorCatalogService.createPackage(currentUserId(authentication), request);
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.success(result));
    }

    @GetMapping("/{vendorId}/packages")
    @Operation(summary = "List a vendor's packages")
    public ResponseEntity<ApiResponse<List<VendorPackageDtos.Response>>> getPackages(@PathVariable UUID vendorId) {
        return ResponseEntity.ok(ApiResponse.success(vendorCatalogService.getPackagesForVendor(vendorId)));
    }

    private UUID currentUserId(Authentication authentication) {
        return UUID.fromString(authentication.getName());
    }
}
