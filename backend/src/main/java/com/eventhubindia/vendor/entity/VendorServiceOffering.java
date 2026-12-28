package com.eventhubindia.vendor.entity;

import com.eventhubindia.catalog.entity.ServiceEntity;
import com.eventhubindia.common.entity.BaseAuditEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.util.ArrayList;
import java.util.List;

/**
 * Represents "this vendor offers this catalog Service" (e.g. this vendor
 * offers Photography). VendorListing rows underneath this represent the
 * actual sellable line items (e.g. "Candid Photography - Half Day").
 */
@Entity
@Table(name = "vendor_services")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@EqualsAndHashCode(callSuper = false)
public class VendorServiceOffering extends BaseAuditEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "vendor_id", nullable = false)
    private VendorProfile vendor;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "service_id", nullable = false)
    private ServiceEntity service;

    @Column(name = "description")
    private String description;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "translations", columnDefinition = "jsonb")
    private String translations;

    @Column(name = "is_active", nullable = false)
    @Builder.Default
    private boolean active = true;

    /**
     * Read-only navigation used by VendorSearchService's Specification joins
     * (serviceOfferings.join("listings")). Listings are created/saved directly
     * via VendorListingRepository, not cascaded from here.
     */
    @OneToMany(mappedBy = "vendorService", fetch = FetchType.LAZY)
    @Builder.Default
    private List<VendorListing> listings = new ArrayList<>();
}
