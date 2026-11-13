-- =============================================================================
-- SACHETSAARTHI — Milestone 16: Incident Knowledge, Field Reports & Outcomes (V11)
-- Field-verified operational intelligence, outcome evaluation, and offline sync.
-- =============================================================================

-- 1. Incident-Specific Verified Knowledge
CREATE TABLE incident_knowledge_records (
    id UUID PRIMARY KEY,
    incident_id UUID NOT NULL,
    title VARCHAR(255) NOT NULL,
    knowledge_type VARCHAR(64) NOT NULL, -- ROAD_STATUS, SHELTER_UPDATE, WATERLOGGING, EVACUATION_ORDER, FACILITY_STATUS, RESOURCE_AVAILABILITY
    summary_text TEXT NOT NULL,
    detailed_instructions TEXT,
    geographic_scope VARCHAR(255) NOT NULL,
    latitude DOUBLE PRECISION,
    longitude DOUBLE PRECISION,
    radius_meters DOUBLE PRECISION,
    source_organization VARCHAR(128) NOT NULL,
    observed_at TIMESTAMPTZ NOT NULL,
    verified_by VARCHAR(255) NOT NULL,
    valid_from TIMESTAMPTZ NOT NULL,
    valid_until TIMESTAMPTZ NOT NULL,
    is_approved BOOLEAN NOT NULL DEFAULT FALSE,
    is_withdrawn BOOLEAN NOT NULL DEFAULT FALSE,
    withdrawal_reason VARCHAR(512),
    version INT NOT NULL DEFAULT 1,
    is_demonstration BOOLEAN NOT NULL DEFAULT FALSE,
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_inc_knowledge_incident FOREIGN KEY (incident_id)
        REFERENCES incidents(id) ON DELETE CASCADE
);

CREATE INDEX idx_inc_knowledge_incident ON incident_knowledge_records(incident_id);
CREATE INDEX idx_inc_knowledge_type ON incident_knowledge_records(knowledge_type);
CREATE INDEX idx_inc_knowledge_validity ON incident_knowledge_records(valid_from, valid_until, is_approved, is_withdrawn);

-- 2. Field Reports (Situation Unit & Field Personnel Observations)
CREATE TABLE field_reports (
    id UUID PRIMARY KEY,
    incident_id UUID NOT NULL,
    reporter_name VARCHAR(255) NOT NULL,
    reporter_role VARCHAR(128) NOT NULL,
    reporter_phone VARCHAR(32),
    report_type VARCHAR(64) NOT NULL, -- ROAD_BLOCKAGE, WATER_LEVEL, SHELTER_OCCUPANCY, MEDICAL_NEED, CASUALTY_UPDATE, GENERAL_OBSERVATION
    location_text TEXT NOT NULL,
    latitude DOUBLE PRECISION,
    longitude DOUBLE PRECISION,
    observations TEXT NOT NULL,
    status VARCHAR(32) NOT NULL DEFAULT 'SUBMITTED', -- SUBMITTED, UNDER_REVIEW, VERIFIED, REJECTED
    verified_by VARCHAR(255),
    verified_at TIMESTAMPTZ,
    verification_notes TEXT,
    promoted_to_knowledge_id UUID,
    is_demonstration BOOLEAN NOT NULL DEFAULT FALSE,
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_field_reports_incident FOREIGN KEY (incident_id)
        REFERENCES incidents(id) ON DELETE CASCADE,
    CONSTRAINT fk_field_reports_knowledge FOREIGN KEY (promoted_to_knowledge_id)
        REFERENCES incident_knowledge_records(id) ON DELETE SET NULL
);

CREATE INDEX idx_field_reports_incident ON field_reports(incident_id);
CREATE INDEX idx_field_reports_status ON field_reports(status);

-- 3. Citizen Assistance Outcomes & Feedback
CREATE TABLE citizen_assistance_outcomes (
    id UUID PRIMARY KEY,
    case_id UUID,
    conversation_id UUID,
    incident_id UUID,
    assistance_received BOOLEAN NOT NULL DEFAULT FALSE,
    outcome_rating INT, -- 1 to 5 stars
    was_information_useful BOOLEAN NOT NULL DEFAULT TRUE,
    was_answer_understandable BOOLEAN NOT NULL DEFAULT TRUE,
    citizen_feedback_comments TEXT,
    recorded_by VARCHAR(64) DEFAULT 'CITIZEN', -- CITIZEN, FIELD_OPERATOR, CALL_CENTER
    recorded_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_outcomes_case FOREIGN KEY (case_id)
        REFERENCES rescue_cases(id) ON DELETE SET NULL,
    CONSTRAINT fk_outcomes_incident FOREIGN KEY (incident_id)
        REFERENCES incidents(id) ON DELETE SET NULL
);

CREATE INDEX idx_outcomes_incident ON citizen_assistance_outcomes(incident_id);
CREATE INDEX idx_outcomes_case ON citizen_assistance_outcomes(case_id);

-- 4. Offline Synchronization & Idempotency Audit
CREATE TABLE offline_sync_records (
    id UUID PRIMARY KEY,
    client_device_id VARCHAR(128) NOT NULL,
    idempotency_key VARCHAR(128) NOT NULL UNIQUE,
    entity_type VARCHAR(64) NOT NULL, -- DISTRESS_CASE, SUPPORT_TICKET, CITIZEN_FEEDBACK
    client_created_at TIMESTAMPTZ NOT NULL,
    server_received_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    sync_status VARCHAR(32) NOT NULL, -- ACKNOWLEDGED, DUPLICATE_SKIPPED, CONFLICT_RESOLVED, ERROR
    server_assigned_id UUID,
    error_details TEXT,
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_offline_sync_device ON offline_sync_records(client_device_id);
CREATE INDEX idx_offline_sync_key ON offline_sync_records(idempotency_key);
CREATE INDEX idx_offline_sync_received ON offline_sync_records(server_received_at);
