# Project Scope — SachetSaarthi

## 1. Document Title

Project Scope — SachetSaarthi

## 2. Purpose

This document defines the boundaries of the SachetSaarthi project: what is in scope, what is out of scope, and what is explicitly deferred. It is the canonical scope reference for all contributors.

## 3. In Scope

### 3.1 Conversational Assistance Layer
- Voice-first and text-based conversation with citizens.
- Understanding emergency alerts and responding contextually.
- Follow-up question handling with conversation context management.

### 3.2 Alert Ingestion (Development Phase)
- Manual alert entry for development and testing (temporary).
- CAP 1.2 XML upload, parsing, validation, and normalization.
- Alert lifecycle: activate, update, cancel, expire.
- Alert history and original payload preservation.

### 3.3 Emergency Intelligence Engine
- Intent recognition for emergency queries.
- Verified Retrieval-Augmented Generation (RAG).
- Emergency knowledge repository (approved documents only).
- Safety validation engine.
- Escalation decision engine.

### 3.4 Voice and Language
- Automatic Speech Recognition (ASR).
- Text-to-Speech (TTS).
- Language detection and identification.
- Hindi, English, Maithili language support.
- Offline speech where device-supported.

### 3.5 Accessibility
- Text instructions, audio guidance, visual indicators, vibration patterns.
- Adjustable text size, simple language, repeat instructions.
- Screen reader compatibility.

### 3.6 Offline and Low Connectivity
- Local database with encrypted storage.
- Cached alerts and approved knowledge.
- Outgoing message queue with synchronization on reconnect.
- SMS and IVR as future provider adapters (NOT assumed available).

### 3.7 GIS and Location
- Permission-based location access.
- Alert polygon intersection and point-in-polygon checks.
- PostGIS geographic operations.
- Location uncertainty handling.

### 3.8 Administration
- Web administration interface for alert management.
- User roles and permissions.
- Knowledge document approval workflow.

### 3.9 Security and Privacy
- Authentication, authorization, role-based access.
- Encryption in transit and at rest.
- Audit logging.
- Data minimization and retention policies.
- Audio retention policy (raw recordings not retained by default).

### 3.10 Future Integration Points
- C-DOT integration via dedicated adapter (FUTURE INTEGRATION).
- NDMA/SACHET/CAP official sources via adapter (FUTURE INTEGRATION).
- SMS gateway via provider adapter (FUTURE INTEGRATION).
- IVR via provider adapter (FUTURE INTEGRATION).

## 4. Out of Scope

The following are explicitly OUT OF SCOPE for this project:

| Item | Reason |
|------|--------|
| Official alert distribution/dissemination | SachetSaarthi is complementary, not a replacement. |
| Replacing C-DOT, NDMA, SACHET, or CAP infrastructure | Violates Rule 1 and Rule 2. |
| Invented emergency information (shelter, rescue, routes, helplines) | Violates Rule 5. |
| Generic chatbot functionality unrelated to emergencies | Violates project vision. |
| Unnecessary microservices | Modular monolith architecture. |
| Claimed C-DOT connectivity without authorization | Violates Rule 4. |
| Route recommendation without verified evidence | Violates GIS safety requirements. |
| Permanent coupling to manual alert inputs | Violates Rule 3. |

## 5. Deferred / Future Considerations

| Item | Deferral Reason |
|------|-----------------|
| Official C-DOT NDMA SACHET API integration | No authorized access during development. |
| SMS/IVR gateway integration | No authorized provider available. |
| Production-grade Maithili ASR/TTS | Requires testing with native speakers. |
| Multi-region deployment | Single-region initial focus. |
| iOS application | Android is the initial platform. |

## 6. Assumptions

- Official alert sources are not accessible during initial development (manual alerts used instead).
- Java 25 LTS and Spring Boot 4.x are subject to compatibility verification.
- Android is the target mobile platform.
- PostgreSQL + PostGIS + pgvector is the target database stack.

## 7. Constraints

- Must not redesign architecture when C-DOT integration becomes available (adapter-based).
- Must not depend on SachetSaarthi backend for official alert delivery.
- Must operate offline and in low-connectivity conditions.
- Must not retain raw voice recordings by default.
- Must not invent emergency information.

## 8. Related Documents

- [PROJECT_OVERVIEW.md](./PROJECT_OVERVIEW.md) — Project vision and description.
- [NON_NEGOTIABLE_RULES.md](./NON_NEGOTIABLE_RULES.md) — Hard project boundaries.
- [REQUIREMENTS.md](./REQUIREMENTS.md) — Detailed requirements.
- [SYSTEM_ARCHITECTURE.md](./SYSTEM_ARCHITECTURE.md) — System architecture.
