package com.eventhubindia.admin.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.OffsetDateTime;
import java.util.UUID;

public class AdminDtos {

    // ---------- Vendor approval ----------

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    public static class VendorRejectRequest {
        @NotBlank(message = "A reason is required when rejecting a vendor")
        private String reason;
    }

    @Getter
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class PendingVendorDto {
        private UUID id;
        private String businessName;
        private String userEmail;
        private String cityName;
        private OffsetDateTime submittedAt;
    }

    // ---------- User management ----------

    @Getter
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class UserSummaryDto {
        private UUID id;
        private String fullName;
        private String email;
        private String phone;
        private String status;
        private java.util.List<String> roles;
    }

    // ---------- Support tickets ----------

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    public static class CreateTicketRequest {
        @NotBlank(message = "Subject is required")
        private String subject;
        private String description;
    }

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    public static class TicketMessageRequest {
        @NotBlank(message = "Message cannot be empty")
        private String message;
    }

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    public static class TicketStatusUpdateRequest {
        @NotBlank(message = "status is required")
        private String status;
    }

    @Getter
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class TicketDto {
        private UUID id;
        private String subject;
        private String description;
        private String status;
        private String raisedByName;
        private String assignedAdminName;
    }

    @Getter
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class TicketMessageDto {
        private UUID id;
        private String senderName;
        private String message;
        private OffsetDateTime sentAt;
    }

    // ---------- Platform config ----------

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    public static class CommissionUpdateRequest {
        @NotBlank(message = "commissionPercent is required")
        private String commissionPercent;
    }
}
