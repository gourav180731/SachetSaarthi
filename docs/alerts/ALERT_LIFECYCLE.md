# Alert Lifecycle — SachetSaarthi

## 1. Document Title

Alert Lifecycle — SachetSaarthi

## 2. Purpose

This document defines the alert lifecycle states, transitions, and management operations for SachetSaarthi. It covers alert activation, update, cancellation, expiry, history, and original alert preservation.

## 3. Alert Lifecycle States

| State | Description |
|-------|-------------|
| Draft | Alert created but not yet validated or activated. |
| Validated | Alert passed validation but not yet active. |
| Active | Alert is active and citizens can reference it. |
| Updated | Alert has been superseded by a newer version. |
| Cancelled | Alert was cancelled before expiry. |
| Expired | Alert reached its expiry time. |

## 4. Lifecycle State Diagram

```mermaid
stateDiagram-v2
    [*] --> Draft
    Draft --> Validated : Validate
    Validated --> Active : Activate
    Active --> Updated : Update (new version)
    Updated --> Active : New version active
    Active --> Cancelled : Cancel
    Active --> Expired : Expiry time reached
    Cancelled --> [*]
    Expired --> [*]
    Draft --> [*] : Discard
```

## 5. Lifecycle Operations

### 5.1 Create
- Admin creates alert in Draft state.
- Fields entered per MANUAL_ALERT_SYSTEM.md or CAP XML uploaded.

### 5.2 Validate
- Alert fields validated (required fields, enumerations, time consistency, geographic validity).
- CAP XML parsed securely (XXE prevention).
- Transition: Draft → Validated (if valid).

### 5.3 Activate
- Validated alert transitions to Active.
- Alert becomes available to citizens via the citizen app.

### 5.4 Update
- New version of an active alert created.
- References previous alert via `<references>`.
- Previous version transitions to Updated; new version becomes Active.

### 5.5 Cancel
- Active alert transitions to Cancelled.
- Citizens are informed the alert is cancelled.
- Cancelled alerts are not presented as active guidance.

### 5.6 Expire
- When expiry time is reached, Active alert transitions to Expired.
- Expired alerts are not presented as active.
- Alert-context module checks expiry before presenting alerts to citizens.

## 6. Alert History

All lifecycle transitions recorded in `alert_history`:
- Alert identifier.
- Previous state.
- New state.
- Timestamp.
- Actor (admin or system).
- Reason (where applicable).

History is immutable and append-only.

## 7. Original Alert Preservation

- Original payload (CAP XML or manual entry) preserved.
- Distinction between original CAP data and internal normalized data maintained.
- Enables re-normalization and forensic traceability.

## 8. Alert Expiry Handling

- Expiry checked by alert-context module before presenting alerts.
- Expired alerts not shown as active.
- Citizen queries about expired alerts receive: "This alert has expired."
- Expiry is automatic (time-based), not requiring manual action.

## 9. Duplicate and Replay Protection

- Duplicate alert identifier + sender rejected.
- Replay of same identifier handled as update (if references previous) or rejected.
- Protection at alert-integration layer.

## 10. Security

- Admin authentication required for lifecycle operations.
- Role-based access (admin only for activate, update, cancel).
- Audit logging of all lifecycle transitions.
- Input validation on all state transitions.
- Invalid transitions rejected.

## 11. Testing Requirements

- State transition tests (all valid transitions).
- Invalid transition tests (rejected).
- Expiry handling test (expired alert not shown active).
- Update/cancel handling tests.
- Alert history immutability test.
- Duplicate/replay protection test.
- Original payload preservation test.
- CAP update/cancel/expiry/reference handling tests.

## 12. Related Documents

- [../SYSTEM_ARCHITECTURE.md](#../../SYSTEM_ARCHITECTURE.md) — Layer 2 responsibilities.
- [../architecture/MODULE_RESPONSIBILITIES.md](../architecture/MODULE_RESPONSIBILITIES.md) — alert module.
- [./ALERT_SOURCE_STRATEGY.md](./ALERT_SOURCE_STRATEGY.md) — Alert source strategy.
- [./MANUAL_ALERT_SYSTEM.md](./MANUAL_ALERT_SYSTEM.md) — Manual alert system.
- [./CAP_INTEGRATION.md](./CAP_INTEGRATION.md) — CAP integration.
- [./CDOT_FUTURE_INTEGRATION.md](./CDOT_FUTURE_INTEGRATION.md) — C-DOT future integration.
- [NON_NEGOTIABLE_RULES.md](../../NON_NEGOTIABLE_RULES.md) — Rules 3, 4, 5.
