CREATE TABLE bookings (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    customer_id UUID NOT NULL REFERENCES users(id),
    vendor_id UUID NOT NULL REFERENCES vendor_profiles(id),
    event_category_id UUID REFERENCES event_categories(id),
    event_date DATE NOT NULL,
    city_id UUID REFERENCES cities(id),
    status VARCHAR(20) NOT NULL DEFAULT 'REQUESTED',
    total_amount NUMERIC(12,2) NOT NULL DEFAULT 0,
    advance_amount NUMERIC(12,2),
    commission_percent NUMERIC(5,2) NOT NULL,
    commission_amount NUMERIC(12,2),
    vendor_payout_amount NUMERIC(12,2),
    notes TEXT,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    created_by UUID,
    updated_by UUID,
    deleted_at TIMESTAMPTZ
);

CREATE TABLE booking_items (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    booking_id UUID NOT NULL REFERENCES bookings(id) ON DELETE CASCADE,
    vendor_listing_id UUID REFERENCES vendor_listings(id),
    vendor_package_id UUID REFERENCES vendor_packages(id),
    quantity INT NOT NULL DEFAULT 1,
    unit_price NUMERIC(12,2) NOT NULL,
    subtotal NUMERIC(12,2) NOT NULL,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    created_by UUID,
    updated_by UUID,
    deleted_at TIMESTAMPTZ,
    CONSTRAINT chk_booking_item_exactly_one_reference CHECK (
        (vendor_listing_id IS NOT NULL AND vendor_package_id IS NULL)
        OR (vendor_listing_id IS NULL AND vendor_package_id IS NOT NULL)
    )
);

CREATE INDEX idx_bookings_customer ON bookings(customer_id) WHERE deleted_at IS NULL;
CREATE INDEX idx_bookings_vendor ON bookings(vendor_id) WHERE deleted_at IS NULL;
CREATE INDEX idx_bookings_vendor_status ON bookings(vendor_id, status) WHERE deleted_at IS NULL;
CREATE INDEX idx_bookings_customer_status ON bookings(customer_id, status) WHERE deleted_at IS NULL;
CREATE INDEX idx_booking_items_booking ON booking_items(booking_id) WHERE deleted_at IS NULL;
