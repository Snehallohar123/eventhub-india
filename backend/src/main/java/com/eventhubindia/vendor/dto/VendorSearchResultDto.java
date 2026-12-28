package com.eventhubindia.vendor.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.UUID;

@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class VendorSearchResultDto {

    private UUID id;
    private String businessName;
    private String cityName;
    private BigDecimal avgRating;
    private int totalReviews;
    private String verificationStatus;
    private String coverImageUrl;
    private BigDecimal startingPrice;
}
