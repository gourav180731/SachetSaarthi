# Integration Checklist — SachetSaarthi

## 1. Document Title

Integration Checklist — SachetSaarthi

## 2. Purpose

This document provides a checklist for integrating SachetSaarthi with external systems, particularly the future C-DOT integration.

## 3. Pre-Integration Checklist

| # | Item | Status | Notes |
|---|------|--------|-------|
| 1 | AlertAdapter interface defined | Complete | In MODULE_RESPONSIBILITIES.md |
| 2 | NormalizedAlert representation defined | Complete | In ALERT_SOURCE_STRATEGY.md |
| 3 | ManualAlertAdapter implemented | Pending (Phase 2) | Development only |
| 4 | CapXmlAdapter implemented | Pending (Phase 2) | CAP 1.2 XML |
| 5 | OfficialCdotAdapter implementation | Pending (Phase 11) | Requires C-DOT specs |
| 6 | C-DOT API specification obtained | Pending | From C-DOT |
| 7 | C-DOT authentication method obtained | Pending | From C-DOT |
| 8 | C-DOT endpoints obtained | Pending | From C-DOT |
| 9 | Source verification for C-DOT | Pending | Per C-DOT spec |
| 10 | Duplicate/replay protection for C-DOT | Pending | At integration layer |
| 11 | Alert history for C-DOT | Pending | Preserved |
| 12 | Original payload preservation for C-DOT | Pending | Preserved |

## 4. Do NOT Items

- Do NOT invent C-DOT APIs.
- Do NOT invent C-DOT authentication.
- Do NOT invent C-DOT endpoints.
- Do NOT claim C-DOT connectivity without authorization.
- Do NOT couple business logic to C-DOT specifics.

## 5. SMS/IVR Integration Checklist (FUTURE)

| # | Item | Status | Notes |
|---|------|--------|-------|
| 1 | SMS provider adapter interface | Defined | FUTURE INTEGRATION |
| 2 | SMS provider authorized | Pending | No provider available |
| 3 | IVR provider adapter interface | Defined | FUTURE INTEGRATION |
| 4 | IVR provider authorized | Pending | No provider available |

## 6. Related Documents

- [../SYSTEM_ARCHITECTURE.md](#../../SYSTEM_ARCHITECTURE.md) — Architecture.
- [../architecture/INTEGRATION_ARCHITECTURE.md](../architecture/INTEGRATION_ARCHITECTURE.md) — Integration architecture.
- [../architecture/MODULE_RESPONSIBILITIES.md](../architecture/MODULE_RESPONSIBILITIES.md) — Module interfaces.
- [./CDOT_HANDOVER_PLAN.md](./CDOT_HANDOVER_PLAN.md) — Handover plan.
- [./DEMONSTRATION_PLAN.md](./DEMONSTRATION_PLAN.md) — Demonstration plan.
- [CDOT_FUTURE_INTEGRATION.md](../alerts/CDOT_FUTURE_INTEGRATION.md) — C-DOT future integration.
- [NON_NEGOTIABLE_RULES.md](../../NON_NEGOTIABLE_RULES.md) — Rules 3, 4.
