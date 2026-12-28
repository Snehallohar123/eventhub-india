CREATE TABLE events_plans (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    customer_id UUID NOT NULL REFERENCES users(id),
    event_category_id UUID NOT NULL REFERENCES event_categories(id),
    city_id UUID REFERENCES cities(id),
    title VARCHAR(255),
    event_date DATE NOT NULL,
    budget_total NUMERIC(12,2),
    guest_count_estimate INT,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    created_by UUID,
    updated_by UUID,
    deleted_at TIMESTAMPTZ
);

CREATE TABLE budget_items (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    plan_id UUID NOT NULL REFERENCES events_plans(id),
    category_label VARCHAR(255) NOT NULL,
    planned_amount NUMERIC(12,2) NOT NULL,
    actual_amount NUMERIC(12,2) NOT NULL DEFAULT 0,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    created_by UUID,
    updated_by UUID,
    deleted_at TIMESTAMPTZ
);

CREATE TABLE guests (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    plan_id UUID NOT NULL REFERENCES events_plans(id),
    name VARCHAR(255) NOT NULL,
    phone VARCHAR(20),
    side VARCHAR(20) NOT NULL CHECK (side IN ('BRIDE','GROOM','HOST','OTHER')),
    rsvp_status VARCHAR(20) NOT NULL DEFAULT 'PENDING' CHECK (rsvp_status IN ('PENDING','CONFIRMED','DECLINED')),
    plus_ones INT NOT NULL DEFAULT 0,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    created_by UUID,
    updated_by UUID,
    deleted_at TIMESTAMPTZ
);

CREATE TABLE expense_items (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    plan_id UUID NOT NULL REFERENCES events_plans(id),
    description VARCHAR(255) NOT NULL,
    amount NUMERIC(12,2) NOT NULL,
    paid BOOLEAN NOT NULL DEFAULT false,
    due_date DATE,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    created_by UUID,
    updated_by UUID,
    deleted_at TIMESTAMPTZ
);

CREATE INDEX idx_events_plans_customer ON events_plans(customer_id) WHERE deleted_at IS NULL;
CREATE INDEX idx_budget_items_plan ON budget_items(plan_id) WHERE deleted_at IS NULL;
CREATE INDEX idx_guests_plan ON guests(plan_id) WHERE deleted_at IS NULL;
CREATE INDEX idx_expense_items_plan ON expense_items(plan_id) WHERE deleted_at IS NULL;
