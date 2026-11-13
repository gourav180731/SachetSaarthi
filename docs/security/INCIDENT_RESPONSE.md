# Incident Response — SachetSaarthi

## 1. Document Title

Incident Response — SachetSaarthi

## 2. Purpose

This document defines the incident response process for SachetSaarthi security and privacy incidents.

## 3. Incident Types

| Type | Examples |
|------|----------|
| Data breach | Unauthorized access to citizen data. |
| Credential exposure | API key or password leaked. |
| Unauthorized access | Admin or citizen account compromised. |
| Malicious input detected | XXE, injection, prompt injection attempt. |
| AI safety failure | AI generated unsafe or invented information. |
| Service outage | Backend or database unavailable. |

## 4. Response Process

| Phase | Actions |
|-------|---------|
| Detection | Monitoring, audit logs, user reports detect incident. |
| Triage | Assess severity, scope, and impact. |
| Containment | Isolate affected systems, revoke credentials, block access. |
| Eradication | Remove threat, patch vulnerability, rotate credentials. |
| Recovery | Restore services, verify integrity, resume operations. |
| Post-incident | Review root cause, update controls, document lessons learned. |

## 5. Severity Levels

| Level | Definition | Response Time |
|-------|------------|---------------|
| Critical | Citizen data exposed; safety-critical failure | Immediate (within 1 hour) |
| High | Unauthorized access attempt; service degraded | Within 4 hours |
| Medium | Minor security issue; no data exposed | Within 24 hours |
| Low | Informational; no active threat | Within 72 hours |

## 6. Notification

- Affected citizens notified if their data is involved (per legal requirements).
- Authorities notified where legally required (e.g., CERT-In).
- Internal stakeholders informed.
- Incident documented for audit.

## 7. Data Breach Specifics

- Identify what data was accessed/exposed.
- Contain the breach (revoke access, isolate systems).
- Assess impact on citizens.
- Notify affected citizens and authorities per applicable law.
- Remediate vulnerability.

## 8. AI Safety Incident

- If AI generates unsafe/invented emergency information:
  - Block the response path.
  - Review safety validation engine.
  - Update knowledge/safety rules.
  - Log as safety event.
  - Notify stakeholders.

## 9. Related Documents

- [./SECURITY.md](./SECURITY.md) — Security controls.
- [./PRIVACY_AND_DATA_PROTECTION.md](./PRIVACY_AND_DATA_PROTECTION.md) — Privacy breach handling.
- [./THREAT_MODEL.md](./THREAT_MODEL.md) — Threat identification.
- [MONITORING_AND_LOGGING.md](../operations/MONITORING_AND_LOGGING.md) — Detection via monitoring.
- [ADMINISTRATION.md](../operations/ADMINISTRATION.md) — Admin incident handling.
- [NON_NEGOTIABLE_RULES.md](../../NON_NEGOTIABLE_RULES.md) — Rule 7.
