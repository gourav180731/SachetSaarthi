-- SachetSaarthi — Initial schema (Milestone 1)
-- Alert integration, normalization, and lifecycle (Layer 2).
-- Geographic geometry is stored as GeoJSON text for portability. PostGIS spatial
-- columns and GiST indexes are introduced in Phase 7 (docs/location/GIS_AND_LOCATION.md).

CREATE TABLE alert_sources (
    id            UUID PRIMARY KEY,
    code          VARCHAR(64)  NOT NULL UNIQUE,
    display_name  VARCHAR(255) NOT NULL,
    source_type   VARCHAR(32)  NOT NULL,
    created_at    TIMESTAMPTZ  NOT NULL
);

CREATE TABLE alerts (
    id                 UUID PRIMARY KEY,
    identifier         VARCHAR(255) NOT NULL,
    sender             VARCHAR(255) NOT NULL,
    sent_at            TIMESTAMPTZ  NOT NULL,
    status             VARCHAR(32)  NOT NULL,
    message_type       VARCHAR(32)  NOT NULL,
    scope              VARCHAR(32),
    event              VARCHAR(255) NOT NULL,
    category           VARCHAR(64),
    urgency            VARCHAR(32)  NOT NULL,
    severity           VARCHAR(32)  NOT NULL,
    certainty          VARCHAR(32)  NOT NULL,
    effective_time     TIMESTAMPTZ  NOT NULL,
    onset_time         TIMESTAMPTZ,
    expiry_time        TIMESTAMPTZ  NOT NULL,
    headline           VARCHAR(512) NOT NULL,
    description        TEXT         NOT NULL,
    instruction        TEXT,
    language           VARCHAR(16)  NOT NULL,
    source_code        VARCHAR(64)  NOT NULL,
    source_type        VARCHAR(32)  NOT NULL,
    original_payload   TEXT,
    validation_status  VARCHAR(32)  NOT NULL,
    created_at         TIMESTAMPTZ  NOT NULL,
    updated_at         TIMESTAMPTZ  NOT NULL,
    -- Duplicate/replay protection: (sender, identifier) must be unique.
    CONSTRAINT uq_alerts_sender_identifier UNIQUE (sender, identifier)
);

CREATE INDEX idx_alerts_status ON alerts (status);
CREATE INDEX idx_alerts_event ON alerts (event);
CREATE INDEX idx_alerts_expiry_time ON alerts (expiry_time);

CREATE TABLE alert_areas (
    id             UUID PRIMARY KEY,
    alert_id       UUID NOT NULL,
    area_desc      VARCHAR(1024),
    polygon_geojson TEXT,
    circle_geojson  TEXT,
    CONSTRAINT fk_alert_areas_alert FOREIGN KEY (alert_id) REFERENCES alerts (id) ON DELETE CASCADE
);

CREATE INDEX idx_alert_areas_alert_id ON alert_areas (alert_id);

CREATE TABLE alert_instructions (
    id          UUID PRIMARY KEY,
    alert_id    UUID NOT NULL,
    language    VARCHAR(16),
    instruction TEXT NOT NULL,
    CONSTRAINT fk_alert_instructions_alert FOREIGN KEY (alert_id) REFERENCES alerts (id) ON DELETE CASCADE
);

CREATE INDEX idx_alert_instructions_alert_id ON alert_instructions (alert_id);

CREATE TABLE alert_references (
    id                UUID PRIMARY KEY,
    alert_id          UUID NOT NULL,
    reference_sender  VARCHAR(255),
    reference_identifier VARCHAR(255) NOT NULL,
    reference_sent    TIMESTAMPTZ,
    CONSTRAINT fk_alert_references_alert FOREIGN KEY (alert_id) REFERENCES alerts (id) ON DELETE CASCADE
);

CREATE INDEX idx_alert_references_alert_id ON alert_references (alert_id);

CREATE TABLE alert_history (
    id              UUID PRIMARY KEY,
    alert_id        UUID NOT NULL,
    previous_state  VARCHAR(32),
    new_state       VARCHAR(32) NOT NULL,
    actor           VARCHAR(255) NOT NULL,
    reason          VARCHAR(512),
    changed_at      TIMESTAMPTZ NOT NULL,
    CONSTRAINT fk_alert_history_alert FOREIGN KEY (alert_id) REFERENCES alerts (id) ON DELETE CASCADE
);

CREATE INDEX idx_alert_history_alert_id ON alert_history (alert_id);
CREATE INDEX idx_alert_history_changed_at ON alert_history (changed_at);

CREATE TABLE audit_events (
    id          UUID PRIMARY KEY,
    event_type  VARCHAR(64)  NOT NULL,
    actor       VARCHAR(255),
    target      VARCHAR(255),
    details     TEXT,
    created_at  TIMESTAMPTZ  NOT NULL
);

CREATE INDEX idx_audit_events_created_at ON audit_events (created_at);
CREATE INDEX idx_audit_events_event_type ON audit_events (event_type);
