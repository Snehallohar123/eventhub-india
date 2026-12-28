package com.eventhubindia.wishlist.entity;

import com.eventhubindia.common.entity.BaseAuditEntity;
import com.eventhubindia.user.entity.User;
import com.eventhubindia.vendor.entity.VendorProfile;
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

/**
 * Maps to SRS 6.5 "wishlists" — customer's saved/favourited vendors.
 * Uniqueness of (customer_id, vendor_id) is enforced by a partial unique
 * index in the Flyway migration (scoped to deleted_at IS NULL), not a
 * JPA-level @UniqueConstraint — see V13__wishlist_table.sql for why a
 * plain table-level constraint would break the remove-then-re-add flow.
 */
@Entity
@Table(name = "wishlists")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@EqualsAndHashCode(callSuper = false)
public class Wishlist extends BaseAuditEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "customer_id", nullable = false)
    private User customer;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "vendor_id", nullable = false)
    private VendorProfile vendor;
}
