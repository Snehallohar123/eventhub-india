CREATE TABLE wishlists (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    customer_id UUID NOT NULL REFERENCES users(id),
    vendor_id UUID NOT NULL REFERENCES vendor_profiles(id),
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    created_by UUID,
    updated_by UUID,
    deleted_at TIMESTAMPTZ
);

-- Partial (not table-level) unique index: a table-level UNIQUE constraint
-- doesn't know about soft-delete, so remove-then-re-add of the same vendor
-- would hit a duplicate-key error at the DB even though the app-level
-- existsByCustomerIdAndVendorId() check (which respects @SQLRestriction
-- deleted_at IS NULL) says the slot is free. Scoping the uniqueness to
-- deleted_at IS NULL fixes that.
CREATE UNIQUE INDEX uq_wishlist_customer_vendor_active
    ON wishlists(customer_id, vendor_id) WHERE deleted_at IS NULL;

CREATE INDEX idx_wishlists_customer ON wishlists(customer_id) WHERE deleted_at IS NULL;
