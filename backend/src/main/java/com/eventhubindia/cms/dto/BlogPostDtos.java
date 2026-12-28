package com.eventhubindia.cms.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.OffsetDateTime;
import java.util.UUID;

public class BlogPostDtos {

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

        private String coverImage;
        private String translations;

        /** If true, publishedAt is set to now; otherwise the post is saved as a draft. */
        private boolean publishNow;
    }

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    public static class UpdateRequest {
        private String title;
        private String content;
        private String coverImage;
        private String translations;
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
        private String coverImage;
        private String translations;
        private String authorName;
        private OffsetDateTime publishedAt;
        private boolean published;
    }
}
