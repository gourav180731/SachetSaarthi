# C-DOT Future Integration — SachetSaarthi

## 1. Document Title

C-DOT Future Integration — SachetSaarthi

## 2. Purpose

This document specifies the approach for future integration with C-DOT (Centre for Development of Telematics) authorized alert infrastructure. It is a FUTURE INTEGRATION requirement — not currently operational.

## 3. Current Status

**NOT AVAILABLE.** We do not have authorized access to C-DOT alert interfaces during development.

## 4. Integration Approach

C-DOT integration must be **adapter-based** (Rule 4):

- Implement `OfficialCdotAdapter` against specifications supplied by C-DOT.
- The adapter produces the same internal `NormalizedAlert` representation as other sources.
- No architectural redesign of the rest of the application is required.
- The rest of the application depends on the `AlertAdapter` interface, not on C-DOT specifics.

## 5. What Must NOT Be Done

- Do NOT invent C-DOT APIs.
- Do NOT invent C-DOT authentication methods.
- Do NOT invent C-DOT endpoints.
- Do NOT invent C-DOT interface specifications.
- Do NOT claim C-DOT connectivity exists without authorization and actual integration.
- Do NOT couple business logic to C-DOT-specific details.

## 6. Pending Institutional Integration Requirements

The following are pending C-DOT-supplied information:

| Item | Status | Source |
|------|--------|--------|
| C-DOT API specification | PENDING | C-DOT |
| Authentication method | PENDING | C-DOT |
| Endpoint URLs | PENDING | C-DOT |
| Alert format/profile | PENDING | C-DOT |
| Authorization/access process | PENDING | C-DOT |
| Testing/sandbox environment | PENDING | C-DOT |

## 7. Integration Readiness

SachetSaarthi prepares for C-DOT integration by:

- Defining the `AlertAdapter` interface.
- Defining the `NormalizedAlert` representation.
- Implementing ManualAlertAdapter and CapXmlAdapter as reference implementations.
- Keeping alert-integration layer independent of any specific source.

When C-DOT specifications are supplied, `OfficialCdotAdapter` can be implemented without redesign.

## 8. Related Documents

- [../SYSTEM_ARCHITECTURE.md](#../../SYSTEM_ARCHITECTURE.md) — Layer 1 and Layer 2.
- [../architecture/INTEGRATION_ARCHITECTURE.md](../architecture/INTEGRATION_ARCHITECTURE.md) — Integration architecture.
- [../architecture/MODULE_RESPONSIBILITIES.md](../architecture/MODULE_RESPONSIBILITIES.md) — alert-integration module.
- [./ALERT_SOURCE_STRATEGY.md](./ALERT_SOURCE_STRATEGY.md) — Alert source strategy.
- [./CAP_INTEGRATION.md](./CAP_INTEGRATION.md) — CAP integration.
- [./ALERT_LIFECYCLE.md](./ALERT_LIFECYCLE.md) — Alert lifecycle.
- [NON_NEGOTIABLE_RULES.md](../../NON_NEGOTIABLE_RULES.md) — Rules 1, 2, 4.
- [PROJECT_SCOPE.md](../../PROJECT_SCOPE.md) — Deferred items.
- [DEVELOPMENT_ROADMAP.md](../../DEVELOPMENT_ROADMAP.md) — Phase 11.
