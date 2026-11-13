-- =============================================================================
-- SACHETSAARTHI — Milestone 16: Emergency Resources & Inventory Management (V9)
-- Master registry, transactional allocations, movement tracking, and gap estimation.
-- =============================================================================

-- 1. Standard Resource Categories
CREATE TABLE resource_categories (
    id UUID PRIMARY KEY,
    category_code VARCHAR(64) NOT NULL UNIQUE,
    name VARCHAR(128) NOT NULL,
    description VARCHAR(512),
    standard_unit VARCHAR(32) NOT NULL,
    is_consumable BOOLEAN NOT NULL DEFAULT FALSE,
    display_order INT NOT NULL DEFAULT 0
);

-- 2. Emergency Resources & Stock Inventory
CREATE TABLE emergency_resources (
    id UUID PRIMARY KEY,
    incident_id UUID,
    category_id UUID NOT NULL,
    resource_name VARCHAR(255) NOT NULL,
    resource_type VARCHAR(32) NOT NULL, -- ASSET, CONSUMABLE
    total_quantity INT NOT NULL,
    available_quantity INT NOT NULL,
    reserved_quantity INT NOT NULL DEFAULT 0,
    dispatched_quantity INT NOT NULL DEFAULT 0,
    deployed_quantity INT NOT NULL DEFAULT 0,
    unit_of_measure VARCHAR(32) NOT NULL,
    location_name VARCHAR(255) NOT NULL,
    latitude DOUBLE PRECISION,
    longitude DOUBLE PRECISION,
    owning_department VARCHAR(128) NOT NULL,
    responsible_officer VARCHAR(255) NOT NULL,
    contact_phone VARCHAR(32) NOT NULL,
    condition_status VARCHAR(32) NOT NULL DEFAULT 'GOOD', -- EXCELLENT, GOOD, FAIR, DAMAGED, UNDER_MAINTENANCE
    availability_status VARCHAR(32) NOT NULL DEFAULT 'AVAILABLE', -- AVAILABLE, ALLOCATED, MAINTENANCE, DEPLETED
    last_verified_at TIMESTAMPTZ,
    verified_by VARCHAR(255),
    notes TEXT,
    is_demonstration BOOLEAN NOT NULL DEFAULT FALSE,
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_resources_incident FOREIGN KEY (incident_id)
        REFERENCES incidents(id) ON DELETE SET NULL,
    CONSTRAINT fk_resources_category FOREIGN KEY (category_id)
        REFERENCES resource_categories(id) ON DELETE RESTRICT,
    CONSTRAINT chk_total_qty_positive CHECK (total_quantity >= 0),
    CONSTRAINT chk_available_qty_nonnegative CHECK (available_quantity >= 0),
    CONSTRAINT chk_reserved_qty_nonnegative CHECK (reserved_quantity >= 0),
    CONSTRAINT chk_dispatched_qty_nonnegative CHECK (dispatched_quantity >= 0),
    CONSTRAINT chk_deployed_qty_nonnegative CHECK (deployed_quantity >= 0)
);

CREATE INDEX idx_resources_incident ON emergency_resources(incident_id);
CREATE INDEX idx_resources_category ON emergency_resources(category_id);
CREATE INDEX idx_resources_status ON emergency_resources(availability_status);

-- 3. Resource Allocations & Dispatch Records
CREATE TABLE resource_allocations (
    id UUID PRIMARY KEY,
    resource_id UUID NOT NULL,
    case_id UUID,
    incident_id UUID NOT NULL,
    allocated_quantity INT NOT NULL,
    status VARCHAR(32) NOT NULL DEFAULT 'RESERVED', -- RESERVED, DISPATCHED, DEPLOYED, RETURNED, CONSUMED, CANCELLED
    requested_by VARCHAR(255) NOT NULL,
    approved_by VARCHAR(255),
    dispatched_at TIMESTAMPTZ,
    returned_at TIMESTAMPTZ,
    notes TEXT,
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_allocations_resource FOREIGN KEY (resource_id)
        REFERENCES emergency_resources(id) ON DELETE CASCADE,
    CONSTRAINT fk_allocations_incident FOREIGN KEY (incident_id)
        REFERENCES incidents(id) ON DELETE CASCADE,
    CONSTRAINT chk_allocated_qty_positive CHECK (allocated_quantity > 0)
);

CREATE INDEX idx_allocations_resource ON resource_allocations(resource_id);
CREATE INDEX idx_allocations_case ON resource_allocations(case_id);
CREATE INDEX idx_allocations_incident ON resource_allocations(incident_id);
CREATE INDEX idx_allocations_status ON resource_allocations(status);

-- 4. Resource Requirement Estimates & Operational Gap Analysis
CREATE TABLE resource_requirement_estimates (
    id UUID PRIMARY KEY,
    incident_id UUID NOT NULL,
    category_id UUID NOT NULL,
    estimated_requirement INT NOT NULL,
    verified_available INT NOT NULL DEFAULT 0,
    gap_quantity INT NOT NULL DEFAULT 0,
    calculation_method VARCHAR(128) NOT NULL, -- POPULATION_VULNERABILITY_ASSESSMENT, FIELD_REPORT_SUMMATION, COMMAND_ASSESSMENT
    assumptions TEXT,
    approved_by VARCHAR(255),
    approved_at TIMESTAMPTZ,
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_req_estimates_incident FOREIGN KEY (incident_id)
        REFERENCES incidents(id) ON DELETE CASCADE,
    CONSTRAINT fk_req_estimates_category FOREIGN KEY (category_id)
        REFERENCES resource_categories(id) ON DELETE RESTRICT
);

CREATE INDEX idx_req_estimates_incident ON resource_requirement_estimates(incident_id);
