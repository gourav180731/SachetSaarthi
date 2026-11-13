# Non-Negotiable Rules — SachetSaarthi

## 1. Document Title

Non-Negotiable Rules — SachetSaarthi

## 2. Purpose

These rules are hard boundaries that must never be violated. They are documented in AGENTS.md and repeated in relevant technical documents. Every contributor and AI agent must comply with all seven rules without exception.

## 3. Rule 1: Never Replace Official Warning Infrastructure

SachetSaarthi is NOT a replacement for:
- C-DOT alert infrastructure.
- NDMA (National Disaster Management Authority).
- SACHET (Smart Alerting and Contextual Hazard Emergency Telecommunications).
- Common Alerting Protocol (CAP).
- Cell Broadcast.
- Official government alert dissemination systems.

SachetSaarthi is a complementary citizen-assistance layer only.

**Enforcement:** No code shall route official alerts through SachetSaarthi as the primary dissemination channel. The official warning mechanism must remain fully operational with or without SachetSaarthi.

## 4. Rule 2: Official Alert Delivery Independence

The original official warning mechanism must never depend on SachetSaarthi's AI backend.

If the SachetSaarthi backend, AI model, database, internet connection, or Android application fails, the original official alert infrastructure must remain unaffected.

**Enforcement:** No dependency shall be introduced from official alert dissemination to the SachetSaarthi backend.

## 5. Rule 3: Manual Alerts Are Temporary Development Inputs

At present, there is no authorized access to official C-DOT or NDMA alert interfaces.

Therefore, the complete system must initially operate using manually entered test alerts.

The manual alert mechanism is only a development and testing source. It must not become permanently coupled to the application's business logic.

**Enforcement:** Manual alerts must flow through the same Alert Integration Layer abstraction as future official sources. The ManualAlertAdapter is one adapter among several; business logic must depend on the abstraction, not the manual implementation.

## 6. Rule 4: Future C-DOT Integration Must Be Adapter-Based

When authorized access is available, the official alert source shall connect through a dedicated integration adapter.

The rest of the application shall not need architectural redesign.

Do NOT invent C-DOT APIs, authentication methods, endpoints, or interface specifications. Document these as pending institutional integration requirements.

**Enforcement:** All official alert sources must produce the same internal normalized alert representation through adapter implementations.

## 7. Rule 5: Never Invent Emergency Information

The system must not fabricate:
- Shelter availability.
- Rescue team availability.
- Evacuation routes.
- Road accessibility.
- Government instructions.
- Emergency telephone numbers.
- Weather conditions.
- Real-time hazard severity.

If trusted information is unavailable, clearly communicate the limitation.

**Enforcement:** All emergency guidance must be traceable to approved knowledge sources. Unsupported claims are prohibited.

## 8. Rule 6: Offline Functionality Is Mandatory

Offline and low-connectivity operation must be considered during architecture and database design, not added as an afterthought.

**Enforcement:** Offline operation is a first-class requirement documented in OFFLINE_FIRST_ARCHITECTURE.md, LOW_CONNECTIVITY_STRATEGY.md, TWO_WAY_COMMUNICATION.md, and OFFLINE_SYNC_DESIGN.md.

## 9. Rule 7: Privacy and Security Are Foundational

Citizen conversations, location information, audio recordings, and personal information must be handled with strict privacy controls.

Raw voice recordings should not be retained by default.

**Enforcement:** Privacy controls are documented in PRIVACY_AND_DATA_PROTECTION.md. Security controls are documented in SECURITY.md. Audio retention policy prohibits default retention of raw recordings.

## 10. Violations

Any violation of these rules constitutes a critical issue that must be reported and resolved before further development proceeds in the affected area.

## 11. Related Documents

- [AGENTS.md](./AGENTS.md) — Operating constitution (repeats these rules).
- [SYSTEM_ARCHITECTURE.md](./SYSTEM_ARCHITECTURE.md) — Architecture respecting these boundaries.
- [PROJECT_SCOPE.md](./PROJECT_SCOPE.md) — Out-of-scope items derived from these rules.
