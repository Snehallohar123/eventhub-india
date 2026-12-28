package com.eventhubindia.booking.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class CreateBookingRequest {

    @NotNull(message = "vendorId is required")
    private UUID vendorId;

    private UUID eventCategoryId;

    @NotNull(message = "eventDate is required")
    @FutureOrPresent(message = "eventDate cannot be in the past")
    private LocalDate eventDate;

    private UUID cityId;

    private String notes;

    @NotEmpty(message = "A booking needs at least one item (listing or package)")
    private List<@Valid ItemRequest> items;

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ItemRequest {
        /** Exactly one of vendorListingId / vendorPackageId must be set. */
        private UUID vendorListingId;
        private UUID vendorPackageId;
        private int quantity = 1;
    }
}
