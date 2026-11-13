# Alert Source Strategy — SachetSaarthi

## 1. Document Title

Alert Source Strategy — SachetSaarthi

## 2. Purpose

This document defines the strategy for alert source integration in SachetSaarthi. It establishes the alert-source abstraction, the adapter pattern, and the transition path from manual development alerts to authorized official sources.

## 3. Strategy Overview

SachetSaarthi is built around a stable alert-source abstraction. All alert sources — manual, CAP XML, and future official sources — connect through adapters that produce a common internal normalized alert representation.

**Core principle:** The application's business logic depends on the alert-source abstraction (the `AlertAdapter` interface and `NormalizedAlert`), never on a specific adapter implementation.

## 4. Alert Source Adapters

| # | Adapter | Source | Status | Phase |
|---|---------|--------|--------|-------|
| 1 | ManualAlertAdapter | Manually entered test alerts | Development / Temporary | Phase 2 |
| 2 | CapXmlAdapter | CAP 1.2 XML file upload | Development | Phase 2 |
| 3 | OfficialCdotAdapter | C-DOT official source | FUTURE INTEGRATION | Phase 11 |
| 4 | AuthorizedApiAdapter | Authorized API source | FUTURE INTEGRATION | Not scheduled |

## 5. Manual Alerts — Temporary Development Inputs

**Rule 3:** Manual alerts are only a development and testing source. They must not become permanently coupled to the application's business logic.

- Used during development because authorized access to C-DOT/NDMA/SACHET is not available.
- Flows through the same Alert Integration Layer abstraction as future official sources.
- Admin can create, validate, activate, update, cancel, and view history of manual test alerts.
- When OfficialCdotAdapter becomes available, ManualAlertAdapter remains for testing but is not part of production business logic.

## 6. Normalized Alert Representation

All adapters produce the same internal normalized alert. Fields preserved where available:

- Identifier
- Sender
- Sent timestamp
- Status
- Message type
- Scope
- Event
- Category
- Urgency
- Severity
- Certainty
- Effective time
- Onset time
- Expiry time
- Headline
- Description
- Instruction
- Language
- Area description
- Polygon
- Circle
- References
- Source identity
- Original payload
- Validation status

**Preservation rule:** Never silently discard important CAP information. The original payload is preserved alongside normalized data. The distinction between original CAP data and internal normalized data is maintained.

## 7. CAP 1.2 Handling

- Follows CAP 1.2 as the initial format reference (OASIS standard).
- Secure XML parsing with XXE prevention.
- CAP validation against schema.
- Handling of CAP update, cancel, expiry, and referenced messages:
  - **Update:** New version of an existing alert; references the previous alert identifier.
  - **Cancel:** Cancels a previously active alert.
  - **Expire:** Alert reaches expiry time; no longer active.
  - **References:** References to other alerts are preserved in alert_references.

## 8. Source Verification

Each adapter verifies its source:
- Manual alerts: admin-authenticated source.
- CAP XML: sender identity and signature where available.
- Official C-DOT: pending institutional specification (do not invent).
- Duplicate/replay protection applied at the integration layer.

## 9. Adapter Interface (Conceptual)

```java
public interface AlertAdapter {
    NormalizedAlert ingest(RawPayload payload) throws IntegrationException;
    boolean supports(SourceType sourceType);
    SourceVerificationResult verifySource();
}
```

## 10. Transition Path

1. **Development:** ManualAlertAdapter + CapXmlAdapter (test alerts).
2. **Authorized access obtained:** Implement OfficialCdotAdapter against C-DOT-supplied specifications.
3. **Production:** Official sources via adapters; ManualAlertAdapter retained for testing only.
4. **No redesign:** The rest of the application does not change when adapters are added or replaced.

## 11. Security Considerations

- Adapter credentials never hard-coded.
- All adapter inputs validated and sanitized.
- CAP XML parsed securely (XXE prevention).
- Source verification logged for audit.
- Original payload preserved for forensic traceability.

## 12. Related Documents

- [../SYSTEM_ARCHITECTURE.md](#../../SYSTEM_ARCHITECTURE.md) — Canonical architecture (Layer 2).
- [../architecture/INTEGRATION_ARCHITECTURE.md](../architecture/INTEGRATION_ARCHITECTURE.md) — Integration architecture.
- [../architecture/MODULE_RESPONSIBILITIES.md](../architecture/MODULE_RESPONSIBILITIES.md) — alert-integration and cap-parser modules.
- [./MANUAL_ALERT_SYSTEM.md](./MANUAL_ALERT_SYSTEM.md) — Manual alert system details.
- [./CAP_INTEGRATION.md](./CAP_INTEGRATION.md) — CAP integration details.
- [./ALERT_LIFECYCLE.md](./ALERT_LIFECYCLE.md) — Alert lifecycle.
- [./CDOT_FUTURE_INTEGRATION.md](./CDOT_FUTURE_INTEGRATION.md) — C-DOT future integration.
- [NON_NEGOTIABLE_RULES.md](../../NON_NEGOTIABLE_RULES.md) — Rules 3 and 4.
