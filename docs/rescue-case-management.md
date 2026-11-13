# Citizen Distress & Rescue Case Management

## 1. Overview

The Rescue Case subsystem manages frontline distress reports from citizens and coordinates field response teams with complete accountability, operational history, and outcome tracking.

---

## 2. Ingestion Channels

Distress reports are ingested through multiple channels:
- `TEXT_ASSISTANT`: Web chat distress request modal.
- `VOICE_ASSISTANT`: Voice assistant emergency keyword trigger.
- `OFFLINE_SYNC`: PWA offline queue synchronized after reconnection.
- `OPERATOR`: Manual telephone or walk-in distress entry at DEOC.
- `FIELD_REPORT`: Frontline personnel reporting marooned citizens.

---

## 3. Case Lifecycle State Machine

```text
[RECEIVED] ──► [VERIFIED] ──► [ASSIGNED] ──► [DISPATCHED] ──► [ARRIVED] ──► [ASSISTANCE_PROVIDED] ──► [RESOLVED]
```

- **RECEIVED:** Registered into `rescue_cases` table with unique case number (e.g. `CASE-100001`). Priority assigned automatically via heuristic.
- **VERIFIED:** Situation Unit or Call Taker confirms citizen location and veracity.
- **ASSIGNED:** Operations Section Chief assigns designated rescue team (e.g., NDRF Team 1).
- **DISPATCHED:** Dispatch record generated in `case_dispatch_records` with equipment deployed, vehicle/boat number, and accountable authorizer.
- **ARRIVED:** Field team records arrival at citizen location.
- **ASSISTANCE_PROVIDED:** Physical rescue, evacuation to shelter, or relief distribution completed.
- **RESOLVED:** Case officially closed with final recorded outcome details.

---

## 4. Privacy & PII Protection

To protect citizens during and after disaster operations:
- Citizen phone numbers are masked in persistence (e.g. `98765XXXXX10`).
- Names are redacted for public/citizen tracking views.
- Only authorized rescue personnel with verified operational accounts have access to dispatch routing information.
