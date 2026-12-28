-- ============ STATES & CITIES ============

CREATE TABLE states (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    name VARCHAR(100) NOT NULL,
    translations JSONB,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    created_by UUID,
    updated_by UUID,
    deleted_at TIMESTAMPTZ
);

CREATE TABLE cities (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    state_id UUID NOT NULL REFERENCES states(id),
    name VARCHAR(150) NOT NULL,
    is_village BOOLEAN NOT NULL DEFAULT FALSE,
    translations JSONB,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    created_by UUID,
    updated_by UUID,
    deleted_at TIMESTAMPTZ
);

CREATE INDEX idx_cities_state ON cities(state_id) WHERE deleted_at IS NULL;
CREATE INDEX idx_cities_name ON cities(name) WHERE deleted_at IS NULL;

-- ============ EVENT CATEGORIES ============

CREATE TABLE event_categories (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    name VARCHAR(100) NOT NULL,
    slug VARCHAR(100) NOT NULL UNIQUE,
    icon_url VARCHAR(500),
    translations JSONB,
    is_active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    created_by UUID,
    updated_by UUID,
    deleted_at TIMESTAMPTZ
);

-- ============ SERVICES ============

CREATE TABLE services (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    name VARCHAR(150) NOT NULL,
    slug VARCHAR(150) NOT NULL UNIQUE,
    translations JSONB,
    is_active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    created_by UUID,
    updated_by UUID,
    deleted_at TIMESTAMPTZ
);

CREATE TABLE service_event_categories (
    service_id UUID NOT NULL REFERENCES services(id) ON DELETE CASCADE,
    event_category_id UUID NOT NULL REFERENCES event_categories(id) ON DELETE CASCADE,
    PRIMARY KEY (service_id, event_category_id)
);

CREATE INDEX idx_services_active ON services(is_active) WHERE deleted_at IS NULL;
CREATE INDEX idx_event_categories_active ON event_categories(is_active) WHERE deleted_at IS NULL;

-- ============ SEED: Event Categories ============

INSERT INTO event_categories (name, slug) VALUES
    ('Wedding', 'wedding'),
    ('Reception', 'reception'),
    ('Engagement', 'engagement'),
    ('Haldi', 'haldi'),
    ('Mehendi', 'mehendi'),
    ('Sangeet', 'sangeet'),
    ('Birthday', 'birthday'),
    ('Anniversary', 'anniversary'),
    ('Baby Shower', 'baby-shower'),
    ('Naming Ceremony', 'naming-ceremony'),
    ('Housewarming', 'housewarming'),
    ('Corporate Events', 'corporate-events'),
    ('College Events', 'college-events'),
    ('School Events', 'school-events'),
    ('Religious Events', 'religious-events'),
    ('Festival', 'festival');

-- ============ SEED: Services ============

INSERT INTO services (name, slug) VALUES
    ('Decoration', 'decoration'),
    ('Stage Decoration', 'stage-decoration'),
    ('Flower Decoration', 'flower-decoration'),
    ('Mandap Decoration', 'mandap-decoration'),
    ('Balloon Decoration', 'balloon-decoration'),
    ('Photography', 'photography'),
    ('Videography', 'videography'),
    ('Drone Photography', 'drone-photography'),
    ('DJ', 'dj'),
    ('Live Band', 'live-band'),
    ('Singer', 'singer'),
    ('Sound System', 'sound-system'),
    ('Lighting', 'lighting'),
    ('Makeup Artist', 'makeup-artist'),
    ('Beauty Parlour', 'beauty-parlour'),
    ('Hair Stylist', 'hair-stylist'),
    ('Mehendi Artist', 'mehendi-artist'),
    ('Dress Designer', 'dress-designer'),
    ('Dress Rental', 'dress-rental'),
    ('Jewelry', 'jewelry'),
    ('Artificial Jewelry', 'artificial-jewelry'),
    ('Cake Shop', 'cake-shop'),
    ('Gift Shop', 'gift-shop'),
    ('Return Gifts', 'return-gifts'),
    ('Sweet Shop', 'sweet-shop'),
    ('Catering', 'catering'),
    ('Cook', 'cook'),
    ('Flower Shop', 'flower-shop'),
    ('Invitation Cards', 'invitation-cards'),
    ('Digital Invitations', 'digital-invitations'),
    ('Hotels', 'hotels'),
    ('Marriage Hall', 'marriage-hall'),
    ('Banquet Hall', 'banquet-hall'),
    ('Resorts', 'resorts'),
    ('Luxury Cars', 'luxury-cars'),
    ('Bus Rental', 'bus-rental'),
    ('Tent House', 'tent-house'),
    ('Furniture Rental', 'furniture-rental'),
    ('Generator', 'generator'),
    ('Fireworks', 'fireworks'),
    ('Security', 'security'),
    ('Cleaning Service', 'cleaning-service'),
    ('Magician', 'magician'),
    ('Anchor', 'anchor'),
    ('Dance Group', 'dance-group'),
    ('Priest', 'priest'),
    ('Pooja Materials', 'pooja-materials'),
    ('Travel Agency', 'travel-agency');

-- ============ SEED: link every service to Wedding by default ============
-- (a reasonable default so search returns results immediately; other
--  event-category mappings can be refined later via the admin UI in Phase 3)

INSERT INTO service_event_categories (service_id, event_category_id)
SELECT s.id, ec.id
FROM services s
CROSS JOIN event_categories ec
WHERE ec.slug = 'wedding';

-- Photography, Videography, Catering, Decoration, DJ also apply broadly —
-- link them to Birthday, Corporate Events, and Anniversary as a sensible default.
INSERT INTO service_event_categories (service_id, event_category_id)
SELECT s.id, ec.id
FROM services s
CROSS JOIN event_categories ec
WHERE s.slug IN ('photography', 'videography', 'catering', 'decoration', 'dj', 'cake-shop', 'return-gifts', 'invitation-cards')
  AND ec.slug IN ('birthday', 'corporate-events', 'anniversary', 'baby-shower', 'naming-ceremony', 'housewarming');

-- ============ SEED: a starter set of states & major cities ============

INSERT INTO states (name) VALUES
    ('Maharashtra'), ('Delhi'), ('Karnataka'), ('Tamil Nadu'), ('Gujarat'),
    ('Rajasthan'), ('Uttar Pradesh'), ('West Bengal'), ('Telangana'), ('Punjab');

INSERT INTO cities (state_id, name, is_village)
SELECT id, 'Mumbai', FALSE FROM states WHERE name = 'Maharashtra'
UNION ALL
SELECT id, 'Pune', FALSE FROM states WHERE name = 'Maharashtra'
UNION ALL
SELECT id, 'Nagpur', FALSE FROM states WHERE name = 'Maharashtra'
UNION ALL
SELECT id, 'New Delhi', FALSE FROM states WHERE name = 'Delhi'
UNION ALL
SELECT id, 'Bengaluru', FALSE FROM states WHERE name = 'Karnataka'
UNION ALL
SELECT id, 'Mysuru', FALSE FROM states WHERE name = 'Karnataka'
UNION ALL
SELECT id, 'Chennai', FALSE FROM states WHERE name = 'Tamil Nadu'
UNION ALL
SELECT id, 'Coimbatore', FALSE FROM states WHERE name = 'Tamil Nadu'
UNION ALL
SELECT id, 'Ahmedabad', FALSE FROM states WHERE name = 'Gujarat'
UNION ALL
SELECT id, 'Surat', FALSE FROM states WHERE name = 'Gujarat'
UNION ALL
SELECT id, 'Jaipur', FALSE FROM states WHERE name = 'Rajasthan'
UNION ALL
SELECT id, 'Udaipur', FALSE FROM states WHERE name = 'Rajasthan'
UNION ALL
SELECT id, 'Lucknow', FALSE FROM states WHERE name = 'Uttar Pradesh'
UNION ALL
SELECT id, 'Kolkata', FALSE FROM states WHERE name = 'West Bengal'
UNION ALL
SELECT id, 'Hyderabad', FALSE FROM states WHERE name = 'Telangana'
UNION ALL
SELECT id, 'Amritsar', FALSE FROM states WHERE name = 'Punjab';
