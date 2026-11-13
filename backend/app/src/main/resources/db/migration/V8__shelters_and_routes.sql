-- =============================================================================
-- SACHETSAARTHI — Milestone 16: Shelters, Hazard Zones & Evacuation Routes (V8)
-- PostGIS-compatible emergency shelter registry, route status, and hazard zones.
-- =============================================================================

-- 1. Emergency Shelters & Relief Camps
CREATE TABLE emergency_shelters (
    id UUID PRIMARY KEY,
    shelter_code VARCHAR(64) NOT NULL UNIQUE,
    name VARCHAR(255) NOT NULL,
    administrative_unit_id UUID,
    address TEXT NOT NULL,
    latitude DOUBLE PRECISION NOT NULL,
    longitude DOUBLE PRECISION NOT NULL,
    designated_capacity INT NOT NULL,
    current_occupancy INT NOT NULL DEFAULT 0,
    status VARCHAR(32) NOT NULL DEFAULT 'PLANNED', -- PLANNED, ACTIVE, NEAR_CAPACITY, FULL, TEMPORARILY_UNAVAILABLE, CLOSED, UNKNOWN
    responsible_department VARCHAR(128) NOT NULL,
    contact_person VARCHAR(255) NOT NULL,
    contact_phone VARCHAR(32) NOT NULL,
    has_drinking_water BOOLEAN NOT NULL DEFAULT FALSE,
    has_food_supply BOOLEAN NOT NULL DEFAULT FALSE,
    has_sanitation BOOLEAN NOT NULL DEFAULT FALSE,
    has_medical_support BOOLEAN NOT NULL DEFAULT FALSE,
    has_electricity BOOLEAN NOT NULL DEFAULT FALSE,
    has_special_needs_care BOOLEAN NOT NULL DEFAULT FALSE,
    is_accessible_for_disabled BOOLEAN NOT NULL DEFAULT FALSE,
    notes TEXT,
    last_verified_at TIMESTAMPTZ,
    verified_by VARCHAR(255),
    verification_source VARCHAR(255),
    is_demonstration BOOLEAN NOT NULL DEFAULT FALSE,
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_shelters_admin_unit FOREIGN KEY (administrative_unit_id)
        REFERENCES administrative_units(id) ON DELETE SET NULL,
    CONSTRAINT chk_shelter_capacity_nonnegative CHECK (designated_capacity >= 0),
    CONSTRAINT chk_shelter_occupancy_nonnegative CHECK (current_occupancy >= 0)
);

CREATE INDEX idx_shelters_status ON emergency_shelters(status);
CREATE INDEX idx_shelters_admin_unit ON emergency_shelters(administrative_unit_id);
CREATE INDEX idx_shelters_coords ON emergency_shelters(latitude, longitude);

-- 2. Shelter Occupancy Audit Log
CREATE TABLE shelter_occupancy_logs (
    id UUID PRIMARY KEY,
    shelter_id UUID NOT NULL,
    previous_occupancy INT NOT NULL,
    new_occupancy INT NOT NULL,
    occupancy_change INT NOT NULL,
    reason VARCHAR(255),
    verified_by VARCHAR(255) NOT NULL,
    recorded_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_shelter_occupancy_shelter FOREIGN KEY (shelter_id)
        REFERENCES emergency_shelters(id) ON DELETE CASCADE
);

CREATE INDEX idx_shelter_occ_shelter ON shelter_occupancy_logs(shelter_id);
CREATE INDEX idx_shelter_occ_recorded_at ON shelter_occupancy_logs(recorded_at);

-- 3. Evacuation Route Segments & Road Closures
CREATE TABLE route_segments (
    id UUID PRIMARY KEY,
    incident_id UUID,
    route_name VARCHAR(255) NOT NULL,
    start_point_name VARCHAR(255) NOT NULL,
    end_point_name VARCHAR(255) NOT NULL,
    start_lat DOUBLE PRECISION NOT NULL,
    start_lon DOUBLE PRECISION NOT NULL,
    end_lat DOUBLE PRECISION NOT NULL,
    end_lon DOUBLE PRECISION NOT NULL,
    status VARCHAR(32) NOT NULL DEFAULT 'OPEN', -- OPEN, CONGESTED, BLOCKED, FLOODED, RESTRICTED
    road_condition VARCHAR(128),
    hazard_type VARCHAR(64),
    water_depth_cm INT DEFAULT 0,
    safe_for_four_wheelers BOOLEAN NOT NULL DEFAULT TRUE,
    safe_for_heavy_vehicles BOOLEAN NOT NULL DEFAULT TRUE,
    safe_for_pedestrians BOOLEAN NOT NULL DEFAULT TRUE,
    last_verified_at TIMESTAMPTZ,
    verified_by VARCHAR(255),
    verification_source VARCHAR(255),
    notes TEXT,
    is_demonstration BOOLEAN NOT NULL DEFAULT FALSE,
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_route_segments_incident FOREIGN KEY (incident_id)
        REFERENCES incidents(id) ON DELETE SET NULL
);

CREATE INDEX idx_route_segments_status ON route_segments(status);
CREATE INDEX idx_route_segments_incident ON route_segments(incident_id);

-- 4. Active Hazard Zones
CREATE TABLE hazard_zones (
    id UUID PRIMARY KEY,
    incident_id UUID NOT NULL,
    zone_name VARCHAR(255) NOT NULL,
    hazard_type VARCHAR(64) NOT NULL, -- FLOOD_INUNDATION, WATERLOGGING, EMBANKMENT_BREACH, LANDSLIDE
    severity VARCHAR(32) NOT NULL,     -- LOW, MODERATE, HIGH, EXTREME
    center_lat DOUBLE PRECISION NOT NULL,
    center_lon DOUBLE PRECISION NOT NULL,
    radius_meters DOUBLE PRECISION NOT NULL,
    water_depth_cm INT,
    evacuation_ordered BOOLEAN NOT NULL DEFAULT FALSE,
    is_active BOOLEAN NOT NULL DEFAULT TRUE,
    reported_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    verified_by VARCHAR(255),
    is_demonstration BOOLEAN NOT NULL DEFAULT FALSE,
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_hazard_zones_incident FOREIGN KEY (incident_id)
        REFERENCES incidents(id) ON DELETE CASCADE
);

CREATE INDEX idx_hazard_zones_incident ON hazard_zones(incident_id);
CREATE INDEX idx_hazard_zones_active ON hazard_zones(is_active);
