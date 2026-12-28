package com.eventhubindia.wishlist.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.UUID;

public class WishlistDtos {

    @Getter
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Response {
        private UUID id;
        private UUID vendorId;
        private String vendorBusinessName;
        private String cityName;
        private BigDecimal avgRating;
        private boolean verified;
        private OffsetDateTime savedAt;
    }
}
