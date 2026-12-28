package com.eventhubindia.review.controller;

import com.eventhubindia.common.response.ApiResponse;
import com.eventhubindia.review.dto.ReviewDtos;
import com.eventhubindia.review.service.ReviewService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/reviews")
@RequiredArgsConstructor
@Tag(name = "Reviews", description = "Ratings and reviews (only allowed after a booking is COMPLETED)")
public class ReviewController {

    private final ReviewService reviewService;

    @PostMapping
    @Operation(summary = "Leave a review for a completed booking (customer)")
    public ResponseEntity<ApiResponse<ReviewDtos.Response>> create(
            Authentication authentication,
            @Valid @RequestBody ReviewDtos.CreateRequest request
    ) {
        var review = reviewService.create(currentUserId(authentication), request);
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.success(review));
    }

    @GetMapping("/vendor/{vendorId}")
    @Operation(summary = "Get all reviews for a vendor (public)")
    public ResponseEntity<ApiResponse<Page<ReviewDtos.Response>>> getForVendor(
            @PathVariable UUID vendorId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size
    ) {
        return ResponseEntity.ok(ApiResponse.success(reviewService.getForVendor(vendorId, PageRequest.of(page, size))));
    }

    private UUID currentUserId(Authentication authentication) {
        return UUID.fromString(authentication.getName());
    }
}
