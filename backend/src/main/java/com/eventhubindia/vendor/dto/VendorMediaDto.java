package com.eventhubindia.vendor.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.util.UUID;

@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class VendorMediaDto {

    private UUID id;
    private String mediaType;
    private String url;
    private boolean cover;
    private int sortOrder;
}
