-- =============================================================================
-- SACHETSAARTHI — Milestone 16: Citizen Distress Cases & Human-Support Tickets (V10)
-- End-to-end case lifecycle, team dispatch, human escalation, and verification.
-- =============================================================================

-- 1. Citizen Distress & Rescue Cases
CREATE TABLE rescue_cases (
    id UUID PRIMARY KEY,
    case_number VARCHAR(64) NOT NULL UNIQUE,
    incident_id UUID,
    conversation_id UUID,
    channel VARCHAR(32) NOT NULL DEFAULT 'TEXT_ASSISTANT', -- TEXT_ASSISTANT, VOICE_ASSISTANT, OPERATOR, FIELD_REPORT, OFFLINE_SYNC
    category VARCHAR(64) NOT NULL, -- TRAPPED_PERSON, FLOOD_RESCUE, MEDICAL_EMERGENCY, EVACUATION_REQUEST, MISSING_PERSON, FOOD_WATER_RELIEF, VULNERABLE_ASSISTANCE, OTHER
    priority VARCHAR(32) NOT NULL DEFAULT 'HIGH', -- CRITICAL, HIGH, MEDIUM, LOW
    status VARCHAR(32) NOT NULL DEFAULT 'RECEIVED', -- RECEIVED, ACKNOWLEDGED, VERIFIED, PRIORITIZED, ASSIGNED, APPROVED, DISPATCHED, ARRIVED, ASSISTANCE_PROVIDED, RESOLVED, CANCELLED, REOPENED, UNABLE_TO_LOCATE
    citizen_name_redacted VARCHAR(128),
    citizen_phone_masked VARCHAR(32),
    description TEXT NOT NULL,
    affected_people_count INT DEFAULT 1,
    vulnerable_people_details TEXT, -- Children, elderly, pregnant women, medical needs
    latitude DOUBLE PRECISION,
    longitude DOUBLE PRECISION,
    location_address TEXT NOT NULL,
    location_source VARCHAR(32) DEFAULT 'CITIZEN_REPORT', -- GPS, CITIZEN_REPORT, CELL_TRIANGULATION, OPERATOR_VERIFIED
    assigned_team_name VARCHAR(128),
    assigned_lead_officer VARCHAR(128),
    assigned_contact_phone VARCHAR(32),
    reported_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    acknowledged_at TIMESTAMPTZ,
    verified_at TIMESTAMPTZ,
    dispatched_at TIMESTAMPTZ,
    arrived_at TIMESTAMPTZ,
    assistance_provided_at TIMESTAMPTZ,
    resolved_at TIMESTAMPTZ,
    final_outcome TEXT,
    failure_reason TEXT,
    is_demonstration BOOLEAN NOT NULL DEFAULT FALSE,
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_rescue_cases_incident FOREIGN KEY (incident_id)
        REFERENCES incidents(id) ON DELETE SET NULL,
    CONSTRAINT chk_affected_count_positive CHECK (affected_people_count >= 1)
);

CREATE INDEX idx_rescue_cases_status ON rescue_cases(status);
CREATE INDEX idx_rescue_cases_priority ON rescue_cases(priority);
CREATE INDEX idx_rescue_cases_incident ON rescue_cases(incident_id);
CREATE INDEX idx_rescue_cases_reported_at ON rescue_cases(reported_at);

-- 2. Case Workflow History Audit
CREATE TABLE case_status_history (
    id UUID PRIMARY KEY,
    case_id UUID NOT NULL,
    from_status VARCHAR(32),
    to_status VARCHAR(32) NOT NULL,
    actor_name VARCHAR(255) NOT NULL,
    actor_role VARCHAR(64) NOT NULL,
    comments TEXT,
    recorded_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_case_history_case FOREIGN KEY (case_id)
        REFERENCES rescue_cases(id) ON DELETE CASCADE
);

CREATE INDEX idx_case_history_case ON case_status_history(case_id);
CREATE INDEX idx_case_history_recorded ON case_status_history(recorded_at);

-- 3. Case Dispatch Records (Accountability for Rescue Operations)
CREATE TABLE case_dispatch_records (
    id UUID PRIMARY KEY,
    case_id UUID NOT NULL,
    incident_id UUID NOT NULL,
    team_name VARCHAR(128) NOT NULL,
    lead_officer_name VARCHAR(255) NOT NULL,
    contact_phone VARCHAR(32) NOT NULL,
    equipment_deployed TEXT, -- e.g. "Boat #3, 6 Life Jackets, 1 First Aid Kit"
    authorized_by VARCHAR(255) NOT NULL, -- Accountable Operations Section officer
    dispatched_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    team_arrived_at TIMESTAMPTZ,
    mission_completed_at TIMESTAMPTZ,
    notes TEXT,
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_dispatch_case FOREIGN KEY (case_id)
        REFERENCES rescue_cases(id) ON DELETE CASCADE,
    CONSTRAINT fk_dispatch_incident FOREIGN KEY (incident_id)
        REFERENCES incidents(id) ON DELETE CASCADE
);

CREATE INDEX idx_dispatch_case ON case_dispatch_records(case_id);

-- 4. Human-In-The-Loop AI Support Tickets
CREATE TABLE support_tickets (
    id UUID PRIMARY KEY,
    ticket_number VARCHAR(64) NOT NULL UNIQUE,
    conversation_id UUID,
    citizen_token_hash VARCHAR(64),
    incident_id UUID,
    question_text TEXT NOT NULL,
    language VARCHAR(16) NOT NULL DEFAULT 'en',
    query_category VARCHAR(64) NOT NULL,
    urgency VARCHAR(32) NOT NULL DEFAULT 'MEDIUM', -- CRITICAL, HIGH, MEDIUM, LOW
    ai_attempted_answer TEXT,
    escalation_reason VARCHAR(64) NOT NULL, -- UNVERIFIED_LOCAL_CONDITION, SAFETY_RULE_VIOLATION, LOW_CONFIDENCE, RESCUE_REQUEST, UNKNOWN_ROAD_STATUS, CITIZEN_ESCALATION_REQUEST
    status VARCHAR(32) NOT NULL DEFAULT 'OPEN', -- OPEN, ACKNOWLEDGED, ASSIGNED, INVESTIGATING, RESPONSE_DRAFTED, VERIFIED, SENT_TO_CITIZEN, CLOSED, REJECTED, NEEDS_MORE_INFORMATION, REOPENED
    assigned_operator_name VARCHAR(255),
    operator_response_text TEXT,
    verification_source VARCHAR(255),
    valid_until TIMESTAMPTZ,
    approved_by VARCHAR(255),
    promoted_to_incident_knowledge BOOLEAN NOT NULL DEFAULT FALSE,
    sent_to_citizen_at TIMESTAMPTZ,
    closed_at TIMESTAMPTZ,
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_tickets_incident FOREIGN KEY (incident_id)
        REFERENCES incidents(id) ON DELETE SET NULL
);

CREATE INDEX idx_tickets_status ON support_tickets(status);
CREATE INDEX idx_tickets_urgency ON support_tickets(urgency);
CREATE INDEX idx_tickets_incident ON support_tickets(incident_id);
CREATE INDEX idx_tickets_conv ON support_tickets(conversation_id);

-- 5. Ticket Investigation Notes
CREATE TABLE ticket_investigation_notes (
    id UUID PRIMARY KEY,
    ticket_id UUID NOT NULL,
    operator_name VARCHAR(255) NOT NULL,
    note_text TEXT NOT NULL,
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_ticket_notes_ticket FOREIGN KEY (ticket_id)
        REFERENCES support_tickets(id) ON DELETE CASCADE
);

CREATE INDEX idx_ticket_notes_ticket ON ticket_investigation_notes(ticket_id);
