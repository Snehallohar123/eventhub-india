package com.eventhubindia.vendor.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.UUID;

public class VendorListingDtos {

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    public static class CreateRequest {
        @NotNull(message = "vendorServiceId is required")
        private UUID vendorServiceId;

        @NotBlank(message = "Title is required")
        private String title;

        private String description;

        @NotNull(message = "basePrice is required")
        @DecimalMin(value = "0.0", inclusive = true, message = "basePrice cannot be negative")
        private BigDecimal basePrice;

        @NotBlank(message = "priceUnit is required")
        private String priceUnit;

        private BigDecimal minPrice;
        private BigDecimal maxPrice;
    }

    @Getter
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Response {
        private UUID id;
        private UUID vendorServiceId;
        private String title;
        private String description;
        private BigDecimal basePrice;
        private String priceUnit;
        private BigDecimal minPrice;
        private BigDecimal maxPrice;
        private boolean active;
    }
}
