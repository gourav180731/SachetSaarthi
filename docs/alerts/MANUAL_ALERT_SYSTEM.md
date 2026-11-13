# Manual Alert System — SachetSaarthi

## 1. Document Title

Manual Alert System — SachetSaarthi

## 2. Purpose

This document specifies the manual alert development system used during the development and testing phases. It is a temporary development input (Rule 3), not a permanent business-logic component.

## 3. Status

**Temporary development input.** Manual alerts are used because authorized access to official C-DOT/NDMA/SACHET interfaces is not available during development.

## 4. Admin Capabilities

The administrator shall be able to:

| # | Capability |
|---|------------|
| 1 | Create a test alert |
| 2 | Enter alert information |
| 3 | Select hazard type |
| 4 | Set severity, urgency, and certainty |
| 5 | Set effective time |
| 6 | Set onset time |
| 7 | Set expiry time |
| 8 | Add instructions |
| 9 | Enter geographic information (area description, polygon, circle) |
| 10 | Upload a CAP XML file |
| 11 | Validate the alert |
| 12 | Activate the alert |
| 13 | Update the alert |
| 14 | Cancel the alert |
| 15 | View alert history |

## 5. Manual Alert Fields

| Field | Required | Notes |
|-------|----------|-------|
| Identifier | Yes | Auto-generated or admin-specified |
| Sender | Yes | Admin identity |
| Sent timestamp | Yes | Auto-populated |
| Status | Yes | Draft / Active / Updated / Cancelled / Expired |
| Message type | Yes | Alert / Update / Cancel / Ack |
| Scope | Yes | Public / Restricted / etc. |
| Event | Yes | e.g., Flood, Earthquake, Cyclone |
| Category | Yes | e.g., Met, Geo, Safety |
| Urgency | Yes | Immediate / Expected / Future / Past |
| Severity | Yes | Extreme / Severe / Moderate / Minor / Unknown |
| Certainty | Yes | Observed / Likely / Possible / Unlikely |
| Effective time | Yes | |
| Onset time | No | |
| Expiry time | Yes | |
| Headline | Yes | Short summary |
| Description | Yes | Detailed description |
| Instruction | Yes | Citizen instructions |
| Language | Yes | e.g., hin, eng, mai |
| Area description | No | Human-readable area |
| Polygon | No | Geographic polygon |
| Circle | No | Geographic circle |
| References | No | References to other alerts |
| Source identity | Yes | ManualAlertAdapter |
| Original payload | Yes | Preserved CAP/XML or manual entry |
| Validation status | Yes | Valid / Invalid |

## 6. Alert Lifecycle (Manual)

```
Draft → Validate → Active → [Update → Active] / [Cancel → Cancelled] / [Expiry → Expired]
```

- **Activate:** Transition from Draft/Validated to Active.
- **Update:** Create a new version referencing the previous alert.
- **Cancel:** Transition to Cancelled; citizens notified alert is cancelled.
- **Expire:** Automatic transition when expiry time is reached.

## 7. Validation

Manual alerts are validated before activation:
- Required fields present.
- Time consistency (effective ≤ onset ≤ expiry).
- Severity/urgency/certainty values are valid CAP enumerations.
- Geographic information is valid (coordinates, polygon closure).
- CAP XML (if uploaded) parses securely without XXE.

## 8. Alert History

All state transitions are recorded in alert_history:
- Who made the change.
- When.
- Previous state.
- New state.
- Reason (where applicable).

## 9. Temporary Nature

The ManualAlertAdapter:
- Is one adapter among several behind the AlertIntegration abstraction.
- Is not coupled to business logic.
- Will be supplemented or replaced by OfficialCdotAdapter when authorized access is available.
- Must not become the permanent alert source.

## 10. Security

- Admin authentication required for all manual alert operations.
- Role-based access (admin only for create/update/cancel).
- Audit logging of all manual alert actions.
- No real citizen data in manual alerts (synthetic data only).
- Input validation on all manual entry fields.

## 11. Testing Requirements

- Manual alert creation test.
- CAP XML upload test.
- Validation tests (valid and invalid).
- Lifecycle transition tests (activate, update, cancel, expire).
- Duplicate/replay protection tests.
- Alert history tests.
- XXE security tests on CAP XML upload.

## 12. Related Documents

- [../SYSTEM_ARCHITECTURE.md](#../../SYSTEM_ARCHITECTURE.md) — Layer 2 responsibilities.
- [../architecture/MODULE_RESPONSIBILITIES.md](../architecture/MODULE_RESPONSIBILITIES.md) — alert and alert-integration modules.
- [./ALERT_SOURCE_STRATEGY.md](./ALERT_SOURCE_STRATEGY.md) — Alert source strategy.
- [./CAP_INTEGRATION.md](./CAP_INTEGRATION.md) — CAP integration.
- [./ALERT_LIFECYCLE.md](./ALERT_LIFECYCLE.md) — Alert lifecycle details.
- [./CDOT_FUTURE_INTEGRATION.md](./CDOT_FUTURE_INTEGRATION.md) — C-DOT future integration.
- [NON_NEGOTIABLE_RULES.md](../../NON_NEGOTIABLE_RULES.md) — Rule 3.
