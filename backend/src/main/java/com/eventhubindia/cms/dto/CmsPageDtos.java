package com.eventhubindia.cms.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.OffsetDateTime;
import java.util.UUID;

public class CmsPageDtos {

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    public static class CreateRequest {
        @NotBlank(message = "slug is required")
        private String slug;

        @NotBlank(message = "title is required")
        private String title;

        @NotBlank(message = "content is required")
        private String content;

        /** Raw JSON string, e.g. {"hi":{"title":"...","content":"..."}} */
        private String translations;

        private boolean published;
    }

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    public static class UpdateRequest {
        private String title;
        private String content;
        private String translations;
        private Boolean published;
    }

    @Getter
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Response {
        private UUID id;
        private String slug;
        private String title;
        private String content;
        private String translations;
        private boolean published;
        private OffsetDateTime updatedAt;
    }
}
