# Threat Model — SachetSaarthi

## 1. Document Title

Threat Model — SachetSaarthi

## 2. Purpose

This document identifies threats to SachetSaarthi and their mitigations. It supports security design and testing.

## 3. Threat Categories

| Threat | Description | Mitigation |
|--------|-------------|------------|
| Unauthorized access | Attacker accesses citizen data or admin functions | Authentication, authorization, RBAC |
| Invalid/malicious input | Malformed requests, injection attacks | Input validation, Spring Validation |
| Malicious XML (XXE) | XML external entity attack via CAP upload | XXE prevention, DTD disabled |
| Prompt injection | User attempts to override safety instructions | Safety validation layer, untrusted input treatment |
| File upload attacks | Malicious files uploaded | File type/size limits, virus scanning |
| API abuse | Excessive requests, credential stuffing | Rate limiting, account lockout |
| Data leakage | Sensitive data exposed in logs/responses | Data minimization, no PII in logs, standard errors |
| Credential exposure | API keys/passwords committed or leaked | Secret management, no hard-coded credentials |
| Voice/audio privacy | Recordings retained without consent | No default retention, consent |
| Location tracking | Location used beyond alert matching | Permission-based, data minimization |
| Offline data theft | Local database accessed physically | Encrypted local storage |
| Backend compromise | Server compromised | Defense in depth, patching, monitoring |
| AI hallucination | AI invents emergency information | Safety validation, verified RAG |

## 4. Assets to Protect

- Citizen conversations.
- Citizen location data.
- Citizen audio recordings.
- Citizen personal information.
- Alert data (official and manual).
- Knowledge documents.
- API credentials and secrets.
- System integrity.

## 5. Trust Boundaries

- Android app ↔ Backend API (HTTPS, authenticated).
- Backend ↔ AI provider (API key, authenticated).
- Backend ↔ Speech provider (API key, authenticated).
- Backend ↔ Database (authenticated).
- Admin ↔ Backend (authenticated, authorized).
- Citizens ↔ Alerts (authenticated, authorized to own data).

## 6. Security Testing

- Unauthorized access tests.
- Invalid input tests.
- XXE injection tests.
- Prompt injection tests.
- File upload attack tests.
- API abuse tests (rate limiting).
- Data leakage tests.
- Credential exposure scans.
- Dependency vulnerability scans.

## 7. Related Documents

- [./SECURITY.md](./SECURITY.md) — Security controls.
- [./PRIVACY_AND_DATA_PROTECTION.md](./PRIVACY_AND_DATA_PROTECTION.md) — Privacy.
- [./INCIDENT_RESPONSE.md](./INCIDENT_RESPONSE.md) — Incident response.
- [../SYSTEM_ARCHITECTURE.md](#../../SYSTEM_ARCHITECTURE.md) — Security boundaries.
- [SECURITY.md](SECURITY.md) — (Duplicate reference; see above).
- [TESTING_STRATEGY.md](../testing/TESTING_STRATEGY.md) — Security testing.
- [NON_NEGOTIABLE_RULES.md](../../NON_NEGOTIABLE_RULES.md) — Rule 7.
