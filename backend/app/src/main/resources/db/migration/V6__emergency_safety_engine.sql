-- SachetSaarthi Milestone 6: Emergency Safety & Decision Validation Engine
-- Schema for safety evaluation audit logs and configurable safety rules

CREATE TABLE safety_audit_logs (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    conversation_id UUID,
    emergency_category VARCHAR(50) NOT NULL,
    risk_level VARCHAR(50) NOT NULL,
    approved BOOLEAN NOT NULL,
    violations VARCHAR(500),
    violation_reasons TEXT,
    escalation_triggered BOOLEAN NOT NULL DEFAULT FALSE,
    escalation_target VARCHAR(100),
    latency_ms BIGINT,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_safety_audit_created ON safety_audit_logs(created_at);
CREATE INDEX idx_safety_audit_category ON safety_audit_logs(emergency_category);
CREATE INDEX idx_safety_audit_risk ON safety_audit_logs(risk_level);
CREATE INDEX idx_safety_audit_approved ON safety_audit_logs(approved);
CREATE INDEX idx_safety_audit_conv ON safety_audit_logs(conversation_id);
