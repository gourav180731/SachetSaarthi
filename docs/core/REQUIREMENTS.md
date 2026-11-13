# Requirements — SachetSaarthi

## 1. Document Title

Requirements — SachetSaarthi

## 2. Purpose

This document specifies the functional and non-functional requirements for SachetSaarthi. It is derived from PROJECT_OVERVIEW.md and PROJECT_SCOPE.md and is implemented through the architecture defined in SYSTEM_ARCHITECTURE.md.

## 3. Functional Requirements

### FR-01: Alert Viewing
Citizens shall be able to view active emergency alerts.

### FR-02: Alert Understanding
Citizens shall be able to ask questions about an active alert and receive grounded answers.

### FR-03: Voice-First Interaction
Citizens shall be able to speak naturally instead of typing. Speech is converted to text (ASR) and responses are spoken (TTS).

### FR-04: Multilingual Support
The system shall support Hindi, English, and Maithili. Language priority: 1. Hindi, 2. English, 3. Maithili.

### FR-05: Conversation Context
The system shall maintain conversation context across follow-up questions within a session.

### FR-06: Short, Safe Instructions
Responses shall be short, understandable, and safe. No invented emergency information.

### FR-07: Offline Access
Citizens shall be able to access previously received alerts and approved emergency instructions when offline.

### FR-08: Accessibility
The system shall support audio, text, vibration, visual warning indicators, adjustable text, simple language, and repeat instructions.

### FR-09: Manual Alert Management (Development)
Administrators shall be able to create, validate, activate, update, cancel, and view history of manual test alerts.

### FR-10: CAP XML Ingestion
The system shall accept CAP 1.2 XML files, parse them securely (XXE prevention), validate, and normalize to internal representation.

### FR-11: Location-Based Alert Matching
The system may use citizen location (with permission) to determine which geographic alert applies.

### FR-12: Emergency Escalation
When the citizen needs official assistance or the question is beyond system capability, the system shall direct to verified official contacts or emergency services.

### FR-13: Audit Logging
All significant system events shall be audit-logged.

### FR-14: Data Retention and Deletion
Conversations, location, and personal data shall have defined retention and deletion policies. Raw voice recordings not retained by default.

## 4. Non-Functional Requirements

### NFR-01: Safety
The system must never invent emergency instructions, rescue availability, shelter locations, evacuation routes, road conditions, helpline numbers, or government announcements.

### NFR-02: Independence
Official alert delivery must remain independent of SachetSaarthi backend availability.

### NFR-03: Offline Operation
Offline functionality is mandatory and designed from the beginning.

### NFR-04: Privacy
Citizen conversations, location, audio, and personal information must be handled with strict privacy controls.

### NFR-05: Security
Authentication, authorization, encryption in transit and at rest, input validation, and audit logging are required.

### NFR-06: Accessibility
Interface designed for citizens under stress: simple language, large controls, high contrast, short instructions.

### NFR-07: Maintainability
Modular monolith architecture with well-defined module boundaries.

### NFR-08: Testability
Every feature must have tests. Definition of done includes passing tests.

### NFR-09: Observability
Monitoring, logging, and health checks are required.

### NFR-10: Adaptability
Future C-DOT integration via adapter without architectural redesign.

## 5. Requirements Traceability

| Requirement | Source Document | Architecture Section |
|-------------|-----------------|----------------------|
| FR-01 to FR-14 | PART 2, PART 5, PART 6 | Layer 2, 3, 4A, 4B, 5 |
| NFR-01 | Rule 5 | Safety Validation Engine |
| NFR-02 | Rule 2 | Cross-Layer Foundation |
| NFR-03 | Rule 6 | Offline Architecture |
| NFR-04 | Rule 7 | Privacy Controls |
| NFR-05 | Rule 7 | Security Layer |
| NFR-06 | PART 12 | Accessibility Engine |
| NFR-07 | PART 4 | Modular Monolith |
| NFR-08 | PART 15 | Testing Strategy |
| NFR-09 | PART 14 | Monitoring Module |
| NFR-10 | Rule 4 | Integration Adapter |

## 6. Acceptance Criteria Summary

Detailed acceptance criteria are in ACCEPTANCE_CRITERIA.md. A feature is complete only when implementation, tests, security checks, failure behavior analysis, documentation updates, and acceptance criteria are all satisfied.

## 7. Related Documents

- [PROJECT_OVERVIEW.md](./PROJECT_OVERVIEW.md)
- [PROJECT_SCOPE.md](./PROJECT_SCOPE.md)
- [NON_NEGOTIABLE_RULES.md](./NON_NEGOTIABLE_RULES.md)
- [SYSTEM_ARCHITECTURE.md](./SYSTEM_ARCHITECTURE.md)
- [ACCEPTANCE_CRITERIA.md](./docs/testing/ACCEPTANCE_CRITERIA.md)
