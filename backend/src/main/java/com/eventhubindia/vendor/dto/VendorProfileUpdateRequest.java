package com.eventhubindia.vendor.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class VendorProfileUpdateRequest {

    private String businessName;
    private String gstNumber;
    private String panNumber;
    private UUID cityId;
    private String address;
    private Double latitude;
    private Double longitude;
    private String bankAccountNumber;
    private String bankIfsc;
}
