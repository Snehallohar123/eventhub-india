package com.eventhubindia.chat.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.OffsetDateTime;
import java.util.UUID;

public class ChatDtos {

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    public static class StartThreadRequest {
        @NotNull(message = "vendorId is required")
        private UUID vendorId;
    }

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    public static class SendMessageRequest {
        @NotBlank(message = "message cannot be empty")
        private String message;
        private String attachmentUrl;
    }

    @Getter
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ThreadResponse {
        private UUID id;
        private UUID customerId;
        private String customerName;
        private UUID vendorId;
        private String vendorBusinessName;
        private String lastMessage;
        private OffsetDateTime lastMessageAt;
    }

    @Getter
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class MessageResponse {
        private UUID id;
        private UUID threadId;
        private UUID senderId;
        private String senderName;
        private String message;
        private String attachmentUrl;
        private OffsetDateTime sentAt;
    }
}
