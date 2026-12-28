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
public class EventCategoryDto {
    private UUID id;
    private String name;
    private String slug;
    private String iconUrl;
    private boolean active;
}
