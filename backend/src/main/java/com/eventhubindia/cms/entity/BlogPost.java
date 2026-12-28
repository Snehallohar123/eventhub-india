package com.eventhubindia.cms.entity;

import com.eventhubindia.common.entity.BaseAuditEntity;
import com.eventhubindia.user.entity.User;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.OffsetDateTime;

/**
 * Maps to SRS 6.6 "blog_posts". publishedAt is null while the post is a
 * draft — that's the publish flag, matching the SRS column list exactly
 * rather than adding a separate boolean.
 */
@Entity
@Table(name = "blog_posts")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@EqualsAndHashCode(callSuper = false)
public class BlogPost extends BaseAuditEntity {

    @Column(name = "slug", nullable = false, unique = true)
    private String slug;

    @Column(name = "title", nullable = false)
    private String title;

    // No @Lob — see CmsPage.content for why (Hibernate 6 + PG @Lob-on-String
    // mismatch against a plain TEXT column).
    @Column(name = "content", nullable = false, columnDefinition = "TEXT")
    private String content;

    @Column(name = "cover_image")
    private String coverImage;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "author_id", nullable = false)
    private User author;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "translations", columnDefinition = "jsonb")
    private String translations;

    @Column(name = "published_at")
    private OffsetDateTime publishedAt;

    public boolean isPublished() {
        return publishedAt != null && !publishedAt.isAfter(OffsetDateTime.now());
    }
}
