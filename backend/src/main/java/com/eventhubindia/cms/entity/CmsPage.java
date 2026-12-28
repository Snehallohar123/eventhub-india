package com.eventhubindia.cms.entity;

import com.eventhubindia.common.entity.BaseAuditEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

/** Static pages (About, Terms, Privacy...). Maps to SRS 6.6 "cms_pages". */
@Entity
@Table(name = "cms_pages")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@EqualsAndHashCode(callSuper = false)
public class CmsPage extends BaseAuditEntity {

    @Column(name = "slug", nullable = false, unique = true)
    private String slug;

    @Column(name = "title", nullable = false)
    private String title;

    // Plain @Column, no @Lob: with Hibernate 6 + PostgreSQL, @Lob on a
    // String maps to Types.CLOB, which the PG dialect resolves to an
    // "oid" large-object column — a mismatch against the plain TEXT
    // column the migration creates. TEXT needs no special annotation.
    @Column(name = "content", nullable = false, columnDefinition = "TEXT")
    private String content;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "translations", columnDefinition = "jsonb")
    private String translations;

    @Column(name = "published", nullable = false)
    @Builder.Default
    private boolean published = false;
}
