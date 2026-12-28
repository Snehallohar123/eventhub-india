package com.eventhubindia.catalog.entity;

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

@Entity
@Table(name = "states")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@EqualsAndHashCode(callSuper = false)
public class State extends BaseAuditEntity {

    @Column(name = "name", nullable = false)
    private String name;

    /**
     * Per-language display name overrides, e.g. {"hi": "महाराष्ट्र", "mr": "महाराष्ट्र"}.
     * Falls back to `name` (English) if a language key is absent.
     * Stored as raw JSON text; Hibernate 6's native JdbcTypeCode maps it to
     * the Postgres `jsonb` column without needing an extra library.
     */
    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "translations", columnDefinition = "jsonb")
    private String translations;
}
