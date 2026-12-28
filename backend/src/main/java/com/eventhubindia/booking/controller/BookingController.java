package com.eventhubindia.booking.controller;

import com.eventhubindia.booking.dto.BookingRejectRequest;
import com.eventhubindia.booking.dto.BookingResponseDto;
import com.eventhubindia.booking.dto.CreateBookingRequest;
import com.eventhubindia.booking.service.BookingService;
import com.eventhubindia.common.response.ApiResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/bookings")
@RequiredArgsConstructor
@Tag(name = "Bookings", description = "Booking creation and lifecycle (request -> accept/reject -> confirm -> complete/cancel)")
public class BookingController {

    private final BookingService bookingService;

    @PostMapping
    @Operation(summary = "Create a booking request for a vendor (customer)")
    public ResponseEntity<ApiResponse<BookingResponseDto>> create(
            Authentication authentication,
            @Valid @RequestBody CreateBookingRequest request
    ) {
        BookingResponseDto booking = bookingService.create(currentUserId(authentication), request);
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.success("Booking requested", booking));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get a booking by id")
    public ResponseEntity<ApiResponse<BookingResponseDto>> getById(@PathVariable UUID id) {
        return ResponseEntity.ok(ApiResponse.success(bookingService.getById(id)));
    }

    @GetMapping("/mine")
    @Operation(summary = "List the current customer's bookings")
    public ResponseEntity<ApiResponse<Page<BookingResponseDto>>> getMine(
            Authentication authentication,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size
    ) {
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt"));
        return ResponseEntity.ok(ApiResponse.success(bookingService.getForCustomer(currentUserId(authentication), pageable)));
    }

    @GetMapping("/vendor")
    @Operation(summary = "List the current vendor's incoming bookings")
    public ResponseEntity<ApiResponse<Page<BookingResponseDto>>> getForVendor(
            Authentication authentication,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size
    ) {
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt"));
        return ResponseEntity.ok(ApiResponse.success(bookingService.getForVendor(currentUserId(authentication), pageable)));
    }

    @PatchMapping("/{id}/accept")
    @Operation(summary = "Vendor accepts a booking request")
    public ResponseEntity<ApiResponse<BookingResponseDto>> accept(Authentication authentication, @PathVariable UUID id) {
        return ResponseEntity.ok(ApiResponse.success(bookingService.accept(currentUserId(authentication), id)));
    }

    @PatchMapping("/{id}/reject")
    @Operation(summary = "Vendor rejects a booking request")
    public ResponseEntity<ApiResponse<BookingResponseDto>> reject(
            Authentication authentication,
            @PathVariable UUID id,
            @RequestBody(required = false) BookingRejectRequest request
    ) {
        String reason = request != null ? request.getReason() : null;
        return ResponseEntity.ok(ApiResponse.success(bookingService.reject(currentUserId(authentication), id, reason)));
    }

    @PatchMapping("/{id}/confirm")
    @Operation(summary = "Vendor confirms an accepted booking (e.g. after advance payment)")
    public ResponseEntity<ApiResponse<BookingResponseDto>> confirm(Authentication authentication, @PathVariable UUID id) {
        return ResponseEntity.ok(ApiResponse.success(bookingService.confirm(currentUserId(authentication), id)));
    }

    @PatchMapping("/{id}/complete")
    @Operation(summary = "Vendor marks a confirmed booking as completed (after the event)")
    public ResponseEntity<ApiResponse<BookingResponseDto>> complete(Authentication authentication, @PathVariable UUID id) {
        return ResponseEntity.ok(ApiResponse.success(bookingService.complete(currentUserId(authentication), id)));
    }

    @PatchMapping("/{id}/cancel")
    @Operation(summary = "Customer cancels their own booking")
    public ResponseEntity<ApiResponse<BookingResponseDto>> cancel(Authentication authentication, @PathVariable UUID id) {
        return ResponseEntity.ok(ApiResponse.success(bookingService.cancelByCustomer(currentUserId(authentication), id)));
    }

    private UUID currentUserId(Authentication authentication) {
        return UUID.fromString(authentication.getName());
    }
}
