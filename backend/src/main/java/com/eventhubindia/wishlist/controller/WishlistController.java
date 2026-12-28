package com.eventhubindia.wishlist.controller;

import com.eventhubindia.common.response.ApiResponse;
import com.eventhubindia.wishlist.dto.WishlistDtos;
import com.eventhubindia.wishlist.service.WishlistService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/wishlist")
@RequiredArgsConstructor
@Tag(name = "Wishlist", description = "Customer's saved/favourited vendors")
public class WishlistController {

    private final WishlistService wishlistService;

    @PostMapping("/{vendorId}")
    @Operation(summary = "Save a vendor to the wishlist")
    public ResponseEntity<ApiResponse<WishlistDtos.Response>> add(
            Authentication authentication, @PathVariable UUID vendorId
    ) {
        var response = wishlistService.add(currentUserId(authentication), vendorId);
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.success(response));
    }

    @DeleteMapping("/{vendorId}")
    @Operation(summary = "Remove a vendor from the wishlist")
    public ResponseEntity<ApiResponse<Void>> remove(
            Authentication authentication, @PathVariable UUID vendorId
    ) {
        wishlistService.remove(currentUserId(authentication), vendorId);
        return ResponseEntity.ok(ApiResponse.success("Removed from wishlist", null));
    }

    @GetMapping
    @Operation(summary = "List the current customer's wishlist")
    public ResponseEntity<ApiResponse<List<WishlistDtos.Response>>> list(Authentication authentication) {
        return ResponseEntity.ok(ApiResponse.success(wishlistService.list(currentUserId(authentication))));
    }

    private static UUID currentUserId(Authentication authentication) {
        return UUID.fromString(authentication.getName());
    }
}
