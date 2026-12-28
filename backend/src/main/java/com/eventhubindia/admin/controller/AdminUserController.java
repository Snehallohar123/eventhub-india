package com.eventhubindia.admin.controller;

import com.eventhubindia.admin.dto.AdminDtos;
import com.eventhubindia.admin.service.AdminUserService;
import com.eventhubindia.common.response.ApiResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/admin/users")
@RequiredArgsConstructor
@Tag(name = "Admin - Users", description = "User management (ADMIN/SUPER_ADMIN only)")
public class AdminUserController {

    private final AdminUserService adminUserService;

    @GetMapping
    @Operation(summary = "List all users")
    public ResponseEntity<ApiResponse<Page<AdminDtos.UserSummaryDto>>> getAll(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size
    ) {
        return ResponseEntity.ok(ApiResponse.success(adminUserService.getAllUsers(PageRequest.of(page, size))));
    }

    @PatchMapping("/{id}/suspend")
    @Operation(summary = "Suspend a user account")
    public ResponseEntity<ApiResponse<Void>> suspend(@PathVariable UUID id) {
        adminUserService.suspend(id);
        return ResponseEntity.ok(ApiResponse.success("User suspended", null));
    }

    @PatchMapping("/{id}/reactivate")
    @Operation(summary = "Reactivate a suspended user account")
    public ResponseEntity<ApiResponse<Void>> reactivate(@PathVariable UUID id) {
        adminUserService.reactivate(id);
        return ResponseEntity.ok(ApiResponse.success("User reactivated", null));
    }
}
