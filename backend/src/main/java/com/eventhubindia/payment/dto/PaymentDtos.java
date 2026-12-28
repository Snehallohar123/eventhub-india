package com.eventhubindia.payment.dto;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.UUID;

public class PaymentDtos {

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    public static class CreateOrderRequest {
        @NotNull(message = "bookingId is required")
        private UUID bookingId;

        /** If omitted, the full booking totalAmount is charged. */
        private BigDecimal amount;
    }

    @Getter
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class OrderResponse {
        private String razorpayOrderId;
        private String razorpayKeyId;
        private BigDecimal amount;
        private String currency;
        private UUID paymentRecordId;
    }

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    public static class VerifyPaymentRequest {
        @NotNull(message = "razorpayOrderId is required")
        private String razorpayOrderId;
        @NotNull(message = "razorpayPaymentId is required")
        private String razorpayPaymentId;
        @NotNull(message = "razorpaySignature is required")
        private String razorpaySignature;
    }

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    public static class RefundRequest {
        @NotNull(message = "amount is required")
        private BigDecimal amount;
        private String reason;
    }

    @Getter
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class PaymentDto {
        private UUID id;
        private UUID bookingId;
        private BigDecimal amount;
        private String currency;
        private String status;
        private String method;
    }

    @Getter
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class InvoiceDto {
        private UUID id;
        private UUID bookingId;
        private String invoiceNumber;
        private String pdfUrl;
    }
}
