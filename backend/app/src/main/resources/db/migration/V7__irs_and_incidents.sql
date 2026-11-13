-- =============================================================================
-- SACHETSAARTHI — Milestone 16: IRS Organization & Incident Schema (V7)
-- Supports State/District/Tehsil administration, Incident Response Teams (IRT),
-- configurable IRS roles, and personnel appointment tracking.
-- =============================================================================

-- 1. Administrative Hierarchy (State -> District -> Tehsil/Sub-District)
CREATE TABLE administrative_units (
    id UUID PRIMARY KEY,
    name VARCHAR(255) NOT NULL,
    unit_level VARCHAR(32) NOT NULL, -- STATE, DISTRICT, TEHSIL
    parent_id UUID,
    state_name VARCHAR(128) NOT NULL,
    district_name VARCHAR(128),
    contact_officer VARCHAR(255),
    contact_phone VARCHAR(32),
    contact_email VARCHAR(128),
    headquarters_address VARCHAR(512),
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_admin_unit_parent FOREIGN KEY (parent_id)
        REFERENCES administrative_units(id) ON DELETE SET NULL
);

CREATE INDEX idx_admin_units_level ON administrative_units(unit_level);
CREATE INDEX idx_admin_units_state_dist ON administrative_units(state_name, district_name);

-- 2. Disasters and Incidents
CREATE TABLE incidents (
    id UUID PRIMARY KEY,
    incident_number VARCHAR(64) NOT NULL UNIQUE,
    title VARCHAR(255) NOT NULL,
    disaster_type VARCHAR(64) NOT NULL, -- FLOOD, CYCLONE, EARTHQUAKE, LANDSLIDE, TSUNAMI, FIRE, CHEMICAL
    severity VARCHAR(32) NOT NULL,     -- MINOR, MODERATE, SEVERE, CATASTROPHIC
    status VARCHAR(32) NOT NULL,       -- ACTIVE, MONITORING, DEMOBILIZING, CLOSED
    administrative_unit_id UUID NOT NULL,
    incident_commander_name VARCHAR(255),
    irt_activated BOOLEAN NOT NULL DEFAULT FALSE,
    irt_activation_time TIMESTAMPTZ,
    description TEXT,
    latitude DOUBLE PRECISION,
    longitude DOUBLE PRECISION,
    radius_km DOUBLE PRECISION,
    is_demonstration BOOLEAN NOT NULL DEFAULT FALSE,
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_incidents_admin_unit FOREIGN KEY (administrative_unit_id)
        REFERENCES administrative_units(id) ON DELETE RESTRICT
);

CREATE INDEX idx_incidents_status ON incidents(status);
CREATE INDEX idx_incidents_type ON incidents(disaster_type);
CREATE INDEX idx_incidents_admin_unit ON incidents(administrative_unit_id);
CREATE INDEX idx_incidents_demo ON incidents(is_demonstration);

-- 3. IRS Master Role Definitions (IRS Sections & Positions)
CREATE TABLE irs_role_definitions (
    id UUID PRIMARY KEY,
    role_code VARCHAR(64) NOT NULL UNIQUE,
    role_title VARCHAR(128) NOT NULL,
    section_name VARCHAR(32) NOT NULL, -- COMMAND, OPERATIONS, PLANNING, LOGISTICS, FINANCE
    description VARCHAR(512),
    is_active BOOLEAN NOT NULL DEFAULT TRUE,
    display_order INT NOT NULL DEFAULT 0
);

CREATE INDEX idx_irs_role_section ON irs_role_definitions(section_name);

-- 4. Officers & Operators Directory
CREATE TABLE irs_personnel (
    id UUID PRIMARY KEY,
    full_name VARCHAR(255) NOT NULL,
    designation VARCHAR(128) NOT NULL,
    agency_or_department VARCHAR(128) NOT NULL, -- NDRF, SDRF, Police, Health, Revenue, DDMA, SDMA
    phone_number VARCHAR(32) NOT NULL,
    email VARCHAR(128),
    badge_number VARCHAR(64),
    station_location VARCHAR(255),
    is_active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_irs_personnel_agency ON irs_personnel(agency_or_department);

-- 5. Incident-Specific IRS Functional Assignments
CREATE TABLE incident_irs_assignments (
    id UUID PRIMARY KEY,
    incident_id UUID NOT NULL,
    role_definition_id UUID NOT NULL,
    personnel_id UUID NOT NULL,
    assignment_type VARCHAR(32) NOT NULL, -- OFFICIAL_DESIGNATION, PROPOSED_MAPPING, APPLICATION_USER
    appointed_by VARCHAR(255) NOT NULL,
    appointed_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    valid_until TIMESTAMPTZ,
    is_active BOOLEAN NOT NULL DEFAULT TRUE,
    notes VARCHAR(512),
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_irs_assign_incident FOREIGN KEY (incident_id)
        REFERENCES incidents(id) ON DELETE CASCADE,
    CONSTRAINT fk_irs_assign_role FOREIGN KEY (role_definition_id)
        REFERENCES irs_role_definitions(id) ON DELETE RESTRICT,
    CONSTRAINT fk_irs_assign_personnel FOREIGN KEY (personnel_id)
        REFERENCES irs_personnel(id) ON DELETE RESTRICT
);

CREATE INDEX idx_irs_assign_incident ON incident_irs_assignments(incident_id);
CREATE INDEX idx_irs_assign_personnel ON incident_irs_assignments(personnel_id);
CREATE INDEX idx_irs_assign_active ON incident_irs_assignments(incident_id, is_active);

-- 6. Operational Audit Trail
CREATE TABLE operational_audit_events (
    id UUID PRIMARY KEY,
    incident_id UUID,
    module_name VARCHAR(64) NOT NULL,
    action_type VARCHAR(64) NOT NULL,
    actor_name VARCHAR(255) NOT NULL,
    actor_role VARCHAR(64),
    target_entity_type VARCHAR(64),
    target_entity_id VARCHAR(64),
    description TEXT,
    client_ip VARCHAR(64),
    recorded_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_op_audit_incident ON operational_audit_events(incident_id);
CREATE INDEX idx_op_audit_recorded_at ON operational_audit_events(recorded_at);
CREATE INDEX idx_op_audit_module ON operational_audit_events(module_name);
