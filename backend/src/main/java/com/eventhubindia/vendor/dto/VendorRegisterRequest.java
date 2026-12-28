package com.eventhubindia.vendor.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class VendorRegisterRequest {

    @NotBlank(message = "Business name is required")
    private String businessName;

    private String gstNumber;

    private String panNumber;

    private UUID cityId;

    private String address;

    private Double latitude;

    private Double longitude;
}
