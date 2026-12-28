package com.eventhubindia.planner.entity;

import com.eventhubindia.catalog.entity.City;
import com.eventhubindia.catalog.entity.EventCategory;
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

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * A customer's event plan — the umbrella object the Planner module hangs
 * guests, budget items, and expenses off of. Maps to SRS 6.5 "events_plans".
 */
@Entity
@Table(name = "events_plans")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@EqualsAndHashCode(callSuper = false)
public class EventPlan extends BaseAuditEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "customer_id", nullable = false)
    private User customer;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "event_category_id", nullable = false)
    private EventCategory eventCategory;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "city_id")
    private City city;

    /**
     * Not in the original SRS column list but harmless and needed the moment
     * a customer has more than one plan (e.g. "Sister's Wedding" vs
     * "Diwali Office Party") — without it /planner/plans/mine is unusable.
     */
    @Column(name = "title")
    private String title;

    @Column(name = "event_date", nullable = false)
    private LocalDate eventDate;

    @Column(name = "budget_total", precision = 12, scale = 2)
    private BigDecimal budgetTotal;

    @Column(name = "guest_count_estimate")
    private Integer guestCountEstimate;
}
