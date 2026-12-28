package com.eventhubindia.booking.entity;

import com.eventhubindia.common.entity.BaseAuditEntity;
import com.eventhubindia.vendor.entity.VendorListing;
import com.eventhubindia.vendor.entity.VendorPackage;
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

import java.math.BigDecimal;

@Entity
@Table(name = "booking_items")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@EqualsAndHashCode(callSuper = false)
public class BookingItem extends BaseAuditEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "booking_id", nullable = false)
    private Booking booking;

    /** Exactly one of vendorListing / vendorPackage is set, never both. */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "vendor_listing_id")
    private VendorListing vendorListing;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "vendor_package_id")
    private VendorPackage vendorPackage;

    @Column(name = "quantity", nullable = false)
    @Builder.Default
    private int quantity = 1;

    @Column(name = "unit_price", nullable = false, precision = 12, scale = 2)
    private BigDecimal unitPrice;

    @Column(name = "subtotal", nullable = false, precision = 12, scale = 2)
    private BigDecimal subtotal;
}
