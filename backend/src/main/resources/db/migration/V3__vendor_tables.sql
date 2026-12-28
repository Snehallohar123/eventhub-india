CREATE TABLE vendor_profiles (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    user_id UUID NOT NULL UNIQUE REFERENCES users(id) ON DELETE CASCADE,
    business_name VARCHAR(255) NOT NULL,
    gst_number VARCHAR(20),
    pan_number VARCHAR(20),
    city_id UUID REFERENCES cities(id),
    address TEXT,
    latitude DOUBLE PRECISION,
    longitude DOUBLE PRECISION,
    verification_status VARCHAR(20) NOT NULL DEFAULT 'PENDING',
    verification_notes TEXT,
    avg_rating NUMERIC(3,2) NOT NULL DEFAULT 0,
    total_reviews INT NOT NULL DEFAULT 0,
    bank_account_number VARCHAR(30),
    bank_ifsc VARCHAR(15),
    razorpay_contact_id VARCHAR(100),
    razorpay_fund_account_id VARCHAR(100),
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    created_by UUID,
    updated_by UUID,
    deleted_at TIMESTAMPTZ
);

CREATE TABLE vendor_documents (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    vendor_id UUID NOT NULL REFERENCES vendor_profiles(id) ON DELETE CASCADE,
    doc_type VARCHAR(30) NOT NULL,
    file_url_s3 TEXT NOT NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'PENDING',
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    created_by UUID,
    updated_by UUID,
    deleted_at TIMESTAMPTZ
);

CREATE TABLE vendor_services (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    vendor_id UUID NOT NULL REFERENCES vendor_profiles(id) ON DELETE CASCADE,
    service_id UUID NOT NULL REFERENCES services(id),
    description TEXT,
    translations JSONB,
    is_active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    created_by UUID,
    updated_by UUID,
    deleted_at TIMESTAMPTZ
);

CREATE TABLE vendor_listings (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    vendor_service_id UUID NOT NULL REFERENCES vendor_services(id) ON DELETE CASCADE,
    title VARCHAR(255) NOT NULL,
    description TEXT,
    base_price NUMERIC(12,2) NOT NULL,
    price_unit VARCHAR(20) NOT NULL,
    min_price NUMERIC(12,2),
    max_price NUMERIC(12,2),
    translations JSONB,
    is_active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    created_by UUID,
    updated_by UUID,
    deleted_at TIMESTAMPTZ
);

CREATE TABLE vendor_packages (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    vendor_id UUID NOT NULL REFERENCES vendor_profiles(id) ON DELETE CASCADE,
    name VARCHAR(255) NOT NULL,
    description TEXT,
    total_price NUMERIC(12,2) NOT NULL DEFAULT 0,
    translations JSONB,
    is_active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    created_by UUID,
    updated_by UUID,
    deleted_at TIMESTAMPTZ
);

CREATE TABLE vendor_package_items (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    package_id UUID NOT NULL REFERENCES vendor_packages(id) ON DELETE CASCADE,
    vendor_listing_id UUID NOT NULL REFERENCES vendor_listings(id) ON DELETE CASCADE,
    quantity INT NOT NULL DEFAULT 1,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    created_by UUID,
    updated_by UUID,
    deleted_at TIMESTAMPTZ
);

CREATE TABLE vendor_media (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    vendor_id UUID NOT NULL REFERENCES vendor_profiles(id) ON DELETE CASCADE,
    media_type VARCHAR(10) NOT NULL,
    cloudinary_url TEXT NOT NULL,
    cloudinary_public_id VARCHAR(255),
    is_cover BOOLEAN NOT NULL DEFAULT FALSE,
    sort_order INT NOT NULL DEFAULT 0,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    created_by UUID,
    updated_by UUID,
    deleted_at TIMESTAMPTZ
);

CREATE TABLE vendor_availability (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    vendor_id UUID NOT NULL REFERENCES vendor_profiles(id) ON DELETE CASCADE,
    date DATE NOT NULL,
    is_available BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    created_by UUID,
    updated_by UUID,
    deleted_at TIMESTAMPTZ,
    UNIQUE (vendor_id, date)
);

-- Indexes for the common access/search patterns
CREATE INDEX idx_vendor_profiles_city ON vendor_profiles(city_id) WHERE deleted_at IS NULL;
CREATE INDEX idx_vendor_profiles_status ON vendor_profiles(verification_status) WHERE deleted_at IS NULL;
CREATE INDEX idx_vendor_documents_vendor ON vendor_documents(vendor_id) WHERE deleted_at IS NULL;
CREATE INDEX idx_vendor_services_vendor ON vendor_services(vendor_id) WHERE deleted_at IS NULL;
CREATE INDEX idx_vendor_services_service ON vendor_services(service_id) WHERE deleted_at IS NULL;
CREATE INDEX idx_vendor_listings_vendor_service ON vendor_listings(vendor_service_id) WHERE deleted_at IS NULL;
CREATE INDEX idx_vendor_listings_price ON vendor_listings(base_price) WHERE deleted_at IS NULL;
CREATE INDEX idx_vendor_packages_vendor ON vendor_packages(vendor_id) WHERE deleted_at IS NULL;
CREATE INDEX idx_vendor_package_items_package ON vendor_package_items(package_id) WHERE deleted_at IS NULL;
CREATE INDEX idx_vendor_media_vendor ON vendor_media(vendor_id) WHERE deleted_at IS NULL;
CREATE INDEX idx_vendor_availability_vendor_date ON vendor_availability(vendor_id, date) WHERE deleted_at IS NULL;
