package com.eventhubindia.vendor.controller;

import com.eventhubindia.common.response.ApiResponse;
import com.eventhubindia.vendor.dto.VendorMediaDto;
import com.eventhubindia.vendor.service.VendorMediaService;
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
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/vendors")
@RequiredArgsConstructor
@Tag(name = "Vendor - Media", description = "Photo/video gallery uploads (Cloudinary)")
public class VendorMediaController {

    private final VendorMediaService vendorMediaService;

    @PostMapping(value = "/me/media", consumes = "multipart/form-data")
    @Operation(summary = "Upload a photo or video to the current vendor's gallery")
    public ResponseEntity<ApiResponse<VendorMediaDto>> upload(
            Authentication authentication,
            @RequestParam MultipartFile file,
            @RequestParam(defaultValue = "false") boolean setCover
    ) {
        VendorMediaDto media = vendorMediaService.upload(currentUserId(authentication), file, setCover);
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.success("Media uploaded", media));
    }

    @GetMapping("/{vendorId}/media")
    @Operation(summary = "Get a vendor's photo/video gallery")
    public ResponseEntity<ApiResponse<List<VendorMediaDto>>> getGallery(@PathVariable UUID vendorId) {
        return ResponseEntity.ok(ApiResponse.success(vendorMediaService.getGallery(vendorId)));
    }

    @DeleteMapping("/me/media/{mediaId}")
    @Operation(summary = "Delete a media item from the current vendor's gallery")
    public ResponseEntity<ApiResponse<Void>> delete(Authentication authentication, @PathVariable UUID mediaId) {
        vendorMediaService.delete(currentUserId(authentication), mediaId);
        return ResponseEntity.ok(ApiResponse.success("Media deleted", null));
    }

    private UUID currentUserId(Authentication authentication) {
        return UUID.fromString(authentication.getName());
    }
}
