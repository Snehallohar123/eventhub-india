package com.eventhubindia.catalog.entity;

import com.eventhubindia.common.entity.BaseAuditEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.util.HashSet;
import java.util.Set;

/**
 * A bookable service type: Decoration, Catering, DJ, Photography, etc.
 * Named ServiceEntity (not "Service") to avoid clashing with the java.lang
 * naming convention Spring/Java developers associate with @Service-annotated classes.
 */
@Entity
@Table(name = "services")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@EqualsAndHashCode(callSuper = false)
public class ServiceEntity extends BaseAuditEntity {

    @Column(name = "name", nullable = false)
    private String name;

    @Column(name = "slug", nullable = false, unique = true)
    private String slug;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "translations", columnDefinition = "jsonb")
    private String translations;

    @Column(name = "is_active", nullable = false)
    @Builder.Default
    private boolean active = true;

    /** A service (e.g. "Photography") can apply to multiple event categories (Wedding, Birthday, Corporate...). */
    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(
            name = "service_event_categories",
            joinColumns = @JoinColumn(name = "service_id"),
            inverseJoinColumns = @JoinColumn(name = "event_category_id")
    )
    @Builder.Default
    private Set<EventCategory> eventCategories = new HashSet<>();
}
