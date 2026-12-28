package com.eventhubindia.vendor.controller;

import com.eventhubindia.common.response.ApiResponse;
import com.eventhubindia.vendor.dto.VendorDocumentDto;
import com.eventhubindia.vendor.dto.VendorProfileDto;
import com.eventhubindia.vendor.dto.VendorProfileUpdateRequest;
import com.eventhubindia.vendor.dto.VendorRegisterRequest;
import com.eventhubindia.vendor.service.VendorService;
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
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/vendors")
@RequiredArgsConstructor
@Tag(name = "Vendor - Profile", description = "Vendor registration, profile, and KYC document management")
public class VendorController {

    private final VendorService vendorService;

    @PostMapping("/register")
    @Operation(summary = "Register the current account as a vendor (adds VENDOR role and creates a vendor profile)")
    public ResponseEntity<ApiResponse<VendorProfileDto>> register(
            Authentication authentication,
            @Valid @RequestBody VendorRegisterRequest request
    ) {
        VendorProfileDto profile = vendorService.register(currentUserId(authentication), request);
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.success("Vendor profile created", profile));
    }

    @GetMapping("/me")
    @Operation(summary = "Get the current vendor's own profile")
    public ResponseEntity<ApiResponse<VendorProfileDto>> getMyProfile(Authentication authentication) {
        return ResponseEntity.ok(ApiResponse.success(vendorService.getMyProfile(currentUserId(authentication))));
    }

    @PutMapping("/me")
    @Operation(summary = "Update the current vendor's profile")
    public ResponseEntity<ApiResponse<VendorProfileDto>> updateMyProfile(
            Authentication authentication,
            @RequestBody VendorProfileUpdateRequest request
    ) {
        VendorProfileDto updated = vendorService.updateMyProfile(currentUserId(authentication), request);
        return ResponseEntity.ok(ApiResponse.success("Profile updated", updated));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get a vendor's public profile by id")
    public ResponseEntity<ApiResponse<VendorProfileDto>> getById(@PathVariable UUID id) {
        return ResponseEntity.ok(ApiResponse.success(vendorService.getById(id)));
    }

    @PostMapping(value = "/me/documents", consumes = "multipart/form-data")
    @Operation(summary = "Upload a KYC document (GST, PAN, AADHAAR, SHOP_LICENSE)")
    public ResponseEntity<ApiResponse<VendorDocumentDto>> uploadDocument(
            Authentication authentication,
            @RequestParam String docType,
            @RequestParam MultipartFile file
    ) {
        VendorDocumentDto document = vendorService.uploadDocument(currentUserId(authentication), docType, file);
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.success("Document uploaded", document));
    }

    @GetMapping("/me/documents")
    @Operation(summary = "List the current vendor's uploaded KYC documents")
    public ResponseEntity<ApiResponse<List<VendorDocumentDto>>> getMyDocuments(Authentication authentication) {
        return ResponseEntity.ok(ApiResponse.success(vendorService.getMyDocuments(currentUserId(authentication))));
    }

    @GetMapping("/me/verification-status")
    @Operation(summary = "Check the current vendor's KYC verification status")
    public ResponseEntity<ApiResponse<String>> getVerificationStatus(Authentication authentication) {
        return ResponseEntity.ok(ApiResponse.success(vendorService.getMyVerificationStatus(currentUserId(authentication))));
    }

    private UUID currentUserId(Authentication authentication) {
        return UUID.fromString(authentication.getName());
    }
}
