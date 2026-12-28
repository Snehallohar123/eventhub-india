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
public class VendorDocumentDto {

    private UUID id;
    private String docType;
    private String fileUrl;
    private String status;
}
