package com.eventhubindia.payment.controller;

import com.eventhubindia.common.response.ApiResponse;
import com.eventhubindia.payment.dto.PaymentDtos;
import com.eventhubindia.payment.service.InvoiceService;
import com.eventhubindia.payment.service.PaymentService;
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

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/payments")
@RequiredArgsConstructor
@Tag(name = "Payments", description = "Razorpay order creation, verification, invoices, refunds")
public class PaymentController {

    private final PaymentService paymentService;
    private final InvoiceService invoiceService;

    @PostMapping("/orders")
    @Operation(summary = "Create a Razorpay order for a booking (customer)")
    public ResponseEntity<ApiResponse<PaymentDtos.OrderResponse>> createOrder(
            Authentication authentication,
            @Valid @RequestBody PaymentDtos.CreateOrderRequest request
    ) {
        var order = paymentService.createOrder(currentUserId(authentication), request);
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.success(order));
    }

    @PostMapping("/verify")
    @Operation(summary = "Verify a completed Razorpay payment (called by frontend after checkout success)")
    public ResponseEntity<ApiResponse<PaymentDtos.PaymentDto>> verify(@Valid @RequestBody PaymentDtos.VerifyPaymentRequest request) {
        return ResponseEntity.ok(ApiResponse.success(paymentService.verifyPayment(request)));
    }

    @GetMapping("/{bookingId}/invoice")
    @Operation(summary = "Get the invoice for a booking (available once payment is verified)")
    public ResponseEntity<ApiResponse<PaymentDtos.InvoiceDto>> getInvoice(@PathVariable UUID bookingId) {
        return ResponseEntity.ok(ApiResponse.success(invoiceService.getForBooking(bookingId)));
    }

    @PostMapping("/{id}/refund")
    @Operation(summary = "Issue a refund for a payment (ADMIN only)")
    public ResponseEntity<ApiResponse<Void>> refund(
            Authentication authentication,
            @PathVariable UUID id,
            @Valid @RequestBody PaymentDtos.RefundRequest request
    ) {
        paymentService.refund(currentUserId(authentication), id, request);
        return ResponseEntity.ok(ApiResponse.success("Refund processed", null));
    }

    private UUID currentUserId(Authentication authentication) {
        return UUID.fromString(authentication.getName());
    }
}
