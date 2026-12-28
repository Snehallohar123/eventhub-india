package com.eventhubindia.catalog.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.util.UUID;

@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CityDto {
    private UUID id;
    private String name;
    private UUID stateId;
    private String stateName;
    private boolean isVillage;
}
