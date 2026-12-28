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
public class VendorProfileDto {

    private UUID id;
    private String businessName;
    private String gstNumber;
    private String panNumber;
    private UUID cityId;
    private String cityName;
    private String address;
    private Double latitude;
    private Double longitude;
    private String verificationStatus;
    private BigDecimal avgRating;
    private int totalReviews;
}
