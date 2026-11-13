-- SachetSaarthi — Milestone 5: Conversation Engine Schema (V5)
-- Multi-turn dialogue sessions, message history, and conversation context.

-- 1. Conversation Sessions
CREATE TABLE conversation_sessions (
    id                   UUID PRIMARY KEY,
    owner_token_hash     VARCHAR(64)  NOT NULL,
    linked_alert_id      UUID,
    preferred_language   VARCHAR(16)  NOT NULL DEFAULT 'en',
    status               VARCHAR(32)  NOT NULL DEFAULT 'ACTIVE',
    message_count        INT          NOT NULL DEFAULT 0,
    created_at           TIMESTAMPTZ  NOT NULL,
    updated_at           TIMESTAMPTZ  NOT NULL,
    last_activity_at     TIMESTAMPTZ  NOT NULL,
    expires_at           TIMESTAMPTZ  NOT NULL,
    metadata             TEXT,
    version              BIGINT       NOT NULL DEFAULT 0,
    CONSTRAINT fk_conv_session_alert FOREIGN KEY (linked_alert_id)
        REFERENCES alerts(id) ON DELETE SET NULL
);

CREATE INDEX idx_conv_sessions_status ON conversation_sessions (status);
CREATE INDEX idx_conv_sessions_expires_at ON conversation_sessions (expires_at);
CREATE INDEX idx_conv_sessions_alert_id ON conversation_sessions (linked_alert_id);

-- 2. Conversation Messages
CREATE TABLE conversation_messages (
    id                   UUID PRIMARY KEY,
    conversation_id      UUID         NOT NULL,
    message_role         VARCHAR(32)  NOT NULL,
    message_content      TEXT         NOT NULL,
    language             VARCHAR(16),
    intent               VARCHAR(64),
    grounding_status     VARCHAR(32),
    sequence_number      INT          NOT NULL,
    created_at           TIMESTAMPTZ  NOT NULL,
    message_metadata     TEXT,
    CONSTRAINT fk_conv_messages_session FOREIGN KEY (conversation_id)
        REFERENCES conversation_sessions(id) ON DELETE CASCADE
);

CREATE INDEX idx_conv_messages_conv_seq ON conversation_messages (conversation_id, sequence_number);

-- 3. Conversation Context & Summaries
CREATE TABLE conversation_contexts (
    id                   UUID PRIMARY KEY,
    conversation_id      UUID         NOT NULL UNIQUE,
    context_summary      TEXT,
    current_hazard       VARCHAR(64),
    vulnerability_info   TEXT,
    unresolved_questions TEXT,
    last_corrected_info  TEXT,
    updated_at           TIMESTAMPTZ  NOT NULL,
    CONSTRAINT fk_conv_context_session FOREIGN KEY (conversation_id)
        REFERENCES conversation_sessions(id) ON DELETE CASCADE
);

CREATE INDEX idx_conv_contexts_conv_id ON conversation_contexts (conversation_id);
