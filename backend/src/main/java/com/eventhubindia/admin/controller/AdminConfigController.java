package com.eventhubindia.admin.controller;

import com.eventhubindia.admin.dto.AdminDtos;
import com.eventhubindia.admin.service.PlatformConfigService;
import com.eventhubindia.common.response.ApiResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/admin/config")
@RequiredArgsConstructor
@Tag(name = "Admin - Config", description = "Platform configuration (commission %, etc.)")
public class AdminConfigController {

    private final PlatformConfigService platformConfigService;

    @GetMapping("/commission")
    @Operation(summary = "Get the current default commission percent")
    public ResponseEntity<ApiResponse<String>> getCommission() {
        return ResponseEntity.ok(ApiResponse.success(platformConfigService.getCommissionPercent()));
    }

    @PutMapping("/commission")
    @Operation(summary = "Update the default commission percent stored in platform_config "
            + "(NOTE: BookingService currently reads its default from application.yml at startup, "
            + "not live from this table - see PlatformConfigService for details on wiring this up fully)")
    public ResponseEntity<ApiResponse<Void>> updateCommission(@Valid @RequestBody AdminDtos.CommissionUpdateRequest request) {
        platformConfigService.updateCommissionPercent(request.getCommissionPercent());
        return ResponseEntity.ok(ApiResponse.success("Commission percent updated", null));
    }
}
