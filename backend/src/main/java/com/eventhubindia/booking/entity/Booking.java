package com.eventhubindia.booking.entity;

import com.eventhubindia.catalog.entity.City;
import com.eventhubindia.catalog.entity.EventCategory;
import com.eventhubindia.common.entity.BaseAuditEntity;
import com.eventhubindia.user.entity.User;
import com.eventhubindia.vendor.entity.VendorProfile;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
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
import java.time.LocalDate;

@Entity
@Table(name = "bookings")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@EqualsAndHashCode(callSuper = false)
public class Booking extends BaseAuditEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "customer_id", nullable = false)
    private User customer;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "vendor_id", nullable = false)
    private VendorProfile vendor;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "event_category_id")
    private EventCategory eventCategory;

    @Column(name = "event_date", nullable = false)
    private LocalDate eventDate;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "city_id")
    private City city;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    @Builder.Default
    private BookingStatus status = BookingStatus.REQUESTED;

    @Column(name = "total_amount", nullable = false, precision = 12, scale = 2)
    private BigDecimal totalAmount;

    @Column(name = "advance_amount", precision = 12, scale = 2)
    private BigDecimal advanceAmount;

    /**
     * Commission % is snapshotted onto the booking at creation time (rather
     * than always reading the platform's current config) so that later
     * changes to the platform commission rate never retroactively alter
     * the economics of a booking that's already in progress.
     */
    @Column(name = "commission_percent", nullable = false, precision = 5, scale = 2)
    private BigDecimal commissionPercent;

    @Column(name = "commission_amount", precision = 12, scale = 2)
    private BigDecimal commissionAmount;

    @Column(name = "vendor_payout_amount", precision = 12, scale = 2)
    private BigDecimal vendorPayoutAmount;

    @Column(name = "notes")
    private String notes;

    public enum BookingStatus {
        REQUESTED, ACCEPTED, REJECTED, CONFIRMED, COMPLETED, CANCELLED, EXPIRED
    }
}
