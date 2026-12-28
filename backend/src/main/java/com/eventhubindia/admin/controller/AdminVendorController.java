package com.eventhubindia.admin.controller;

import com.eventhubindia.admin.dto.AdminDtos;
import com.eventhubindia.admin.service.AdminVendorService;
import com.eventhubindia.common.response.ApiResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/admin/vendors")
@RequiredArgsConstructor
@Tag(name = "Admin - Vendors", description = "Vendor KYC approval (ADMIN/SUPER_ADMIN only)")
public class AdminVendorController {

    private final AdminVendorService adminVendorService;

    @GetMapping("/pending")
    @Operation(summary = "List vendors pending KYC verification")
    public ResponseEntity<ApiResponse<Page<AdminDtos.PendingVendorDto>>> getPending(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size
    ) {
        return ResponseEntity.ok(ApiResponse.success(adminVendorService.getPendingVendors(PageRequest.of(page, size))));
    }

    @PatchMapping("/{id}/approve")
    @Operation(summary = "Approve a vendor's KYC, marking them VERIFIED")
    public ResponseEntity<ApiResponse<Void>> approve(Authentication authentication, @PathVariable UUID id) {
        adminVendorService.approve(currentUserId(authentication), id);
        return ResponseEntity.ok(ApiResponse.success("Vendor approved", null));
    }

    @PatchMapping("/{id}/reject")
    @Operation(summary = "Reject a vendor's KYC with a reason")
    public ResponseEntity<ApiResponse<Void>> reject(
            Authentication authentication,
            @PathVariable UUID id,
            @Valid @RequestBody AdminDtos.VendorRejectRequest request
    ) {
        adminVendorService.reject(currentUserId(authentication), id, request.getReason());
        return ResponseEntity.ok(ApiResponse.success("Vendor rejected", null));
    }

    private UUID currentUserId(Authentication authentication) {
        return UUID.fromString(authentication.getName());
    }
}
