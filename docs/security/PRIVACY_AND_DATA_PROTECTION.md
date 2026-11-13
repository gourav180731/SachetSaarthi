# Privacy and Data Protection — SachetSaarthi

## 1. Document Title

Privacy and Data Protection — SachetSaarthi

## 2. Purpose

This document defines privacy and data protection requirements for SachetSaarthi. Citizen conversations, location, audio, and personal information are handled with strict privacy controls.

## 3. Privacy Principles

| Principle | Description |
|-----------|-------------|
| Data minimization | Collect only what is necessary. |
| Purpose limitation | Data used only for stated emergency assistance purpose. |
| Storage limitation | Data not retained longer than necessary. |
| Transparency | Citizens informed about data collection. |
| Security | Data protected with appropriate technical controls. |
| User control | Citizens can request data deletion. |

## 4. Data Categories

| Category | Examples | Retention | Notes |
|----------|----------|-----------|-------|
| Conversations | Citizen questions, system responses | Configurable (PENDING DECISION) | Not retained indefinitely |
| Location | GPS coordinates, area | Minimal | Used only for alert matching |
| Audio recordings | Raw voice recordings | NOT retained by default | Rule 7 |
| Personal info | Name, contact (if provided) | Minimal | Only if citizen provides |
| Alert data | Alert content, metadata | Per alert lifecycle | Not citizen personal data |
| Audit events | System events, actions | Configurable | Tamper-resistant |

## 5. Audio Retention Policy

- Raw voice recordings should NOT be retained by default (Rule 7).
- Audio processed in memory where possible.
- If audio is temporarily stored, it is deleted after processing.
- Citizens informed about audio handling.

## 6. Conversation Retention Policy

- Conversations retained for a configurable period (PENDING DECISION).
- Citizens can request conversation deletion.
- Deletion removes conversation messages and metadata.
- Retention balanced with safety/audit needs.

## 7. Location Privacy

- Location permission: explicit user consent.
- Approximate location preferred over precise where sufficient.
- Location not used for tracking; only for alert matching.
- Location data minimized and retained minimally.

## 8. Data Deletion Policy

- Citizens can request deletion of their personal data.
- Deletion includes conversations, location data, personal info.
- Audit events may be retained for legal/compliance reasons (anonymized where possible).
- Deletion confirmed to citizen.

## 9. Consent

- Explicit consent for location access.
- Explicit consent for voice recording where applicable.
- Consent recorded and auditable.
- Consent can be withdrawn.

## 10. Data Ownership

- Citizens own their conversation and personal data.
- Citizens can export their data (where applicable).
- Citizens can delete their data.

## 11. Cross-Border Data

- Data stored within applicable jurisdiction (PENDING DECISION).
- No data transfer outside jurisdiction without consent and legal review.

## 12. Legal Compliance

- Technical controls do NOT constitute legal compliance.
- Relevant Indian laws and government notifications apply.
- Institutional and legal review required before production deployment.
- Privacy policy published before production.

## 13. Related Documents

- [../SYSTEM_ARCHITECTURE.md](#../../SYSTEM_ARCHITECTURE.md) — Cross-layer privacy.
- [../architecture/MODULE_RESPONSIBILITIES.md](../architecture/MODULE_RESPONSIBILITIES.md) — identity, audit modules.
- [./SECURITY.md](./SECURITY.md) — Security controls supporting privacy.
- [./THREAT_MODEL.md](./THREAT_MODEL.md) — Privacy-related threats.
- [./INCIDENT_RESPONSE.md](./INCIDENT_RESPONSE.md) — Data breach response.
- [NON_NEGOTIABLE_RULES.md](../../NON_NEGOTIABLE_RULES.md) — Rule 7.
- [AGENTS.md](../../AGENTS.md) — No PII exposure, synthetic test data.
- [DATABASE_DESIGN.md](../backend/DATABASE_DESIGN.md) — Retention policies.
- [DATA_DICTIONARY.md](../backend/DATA_DICTIONARY.md) — Field definitions.
