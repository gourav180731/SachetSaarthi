# SACHETSAARTHI — Deep Verification Baseline

**Document Version:** 1.0.0  
**Verification Date:** 2026-11-10  
**Audit Status:** Complete Independent Baseline  
**Environment:** Windows (x86_64), Native PostgreSQL 18.6 + PostGIS 3.6.2, JDK 22.0.2, Python 3.12.10, Node v24.21.0  

---

## 1. Executive Summary

This document establishes the verified baseline of the SACHETSAARTHI codebase as determined by direct inspection, real execution of toolchains, and actual database testing. Previous documentation references to assumed versions or simulated states have been independently checked against source configuration and runtime output.

---

## 2. Actual Technology Versions & Runtimes

| Component / Runtime | Configured Version in Source | Actual Runtime Version in Environment | Verification Command & Source |
|---|---|---|---|
| **Java Development Kit (JDK)** | Java 25 (`<java.version>25</java.version>`) | **Java 22.0.2** (`22.0.2+9-70`, 64-Bit) | `java -version` at `C:\Program Files\Java\jdk-22\bin\java.exe`. Build overridden with `-Dmaven.compiler.release=22`. |
| **Spring Boot** | `4.1.2` (`spring-boot-starter-parent`) | **4.1.2** | `pom.xml`, verified in application startup banners. |
| **Spring AI** | `2.0.2` (`spring-ai-bom`) | **2.0.2** | `backend/pom.xml`. |
| **PostgreSQL** | Target: PostgreSQL 16+ | **PostgreSQL 18.6** (x86_64-windows, MSVC 19.44) | Native instance listening on `localhost:5432`. Verified via `psql -c "SELECT version();"`. |
| **PostGIS Extension** | Target: PostGIS 3.4+ | **PostGIS 3.6.2** (GEOS 3.14.1dev, PROJ 8.2.1, LIBXML 2.12.5) | Verified via `SELECT PostGIS_Full_Version();`. |
| **Node.js** | `>=18` | **v24.21.0** | `node -v` |
| **npm** | `>=9` | **11.19.0** | `npm -v` |
| **React** | `^18.3.1` | **18.3.1** | `frontend/package.json` |
| **TypeScript** | `^5.6.3` | **5.6.3** | `frontend/package.json` |
| **Vite** | `^6.0.0` | **6.4.5** | `frontend/package.json`, dev server log. |
| **Vitest** | `^2.1.8` | **2.1.9** | Test runner output. |
| **Python** | `>=3.10` | **Python 3.12.10** | `voice-service/.venv/Scripts/python.exe --version` |
| **FastAPI** | `>=0.115.0` | **0.115.0+** | `voice-service/requirements.txt` |
| **ASR Provider** | Faster-Whisper + IndicConformer fallback | **faster-whisper 1.0.3** (`tiny`, int8 on CPU) | `voice-service/app/providers/asr/` |
| **VAD Provider** | Silero VAD | **Silero VAD ONNX CPU** (`silero_vad.onnx`) | `voice-service/app/models/silero_vad.onnx` |
| **TTS Provider** | IndicParler / LocalWav procedural | **Procedural Harmonic LocalWav Synthesizer** (zero-dependency offline audio) | `voice-service/app/providers/tts/` |

---

## 3. Architecture & Module Structure

The platform uses a **Spring Boot modular monolith** as the authoritative backend for all emergency decision making, state machines, safety validations, and operational records. The Python Voice Gateway acts strictly as an audio processing sidecar (ASR, VAD, and TTS).

```text
                             CITIZEN
                                |
             +------------------+------------------+
             |                                     |
       TEXT WEB CLIENT                     VOICE WEB CLIENT
             |                                     |
             |                            PYTHON VOICE GATEWAY
             |                         (VAD, ASR, TTS Transport)
             |                                     |
             +------------------+------------------+
                                |
                    SPRING BOOT BACKEND (:8080)
                                |
         +----------------------+----------------------+
         |                      |                      |
   AI / RAG PIPELINE      SAFETY ENGINE         IRS & OPERATIONS
   - AlertContext         - RiskClassifier      - AdministrativeUnits
   - VerifiedRetrieval    - SafetyRuleEval      - Incidents (IRT)
   - PromptProtection     - SafetyAuditLogs     - Roles & Personnel
         |                      |                      |
         +----------------------+----------------------+
                                |
         +----------------------+----------------------+
         |                      |                      |
    RESCUE CASES          SHELTERS & GIS        RESOURCES & OUTCOMES
    - DistressReports     - Capacity Math       - Inventory Allocations
    - State Transitions   - Hazard Proximity    - Shortage Gaps
    - Human Escalations   - Corridors (SH-56)   - Citizen Outcomes
```

### Inspected Backend Domain Modules:
1. `in.sachetsaarthi.irs`: Administrative hierarchy (`State`, `District`, `Tehsil`), incident activation, IRS role definitions (20 positions), personnel appointments, and operational audit events.
2. `in.sachetsaarthi.shelters`: Capacity vs occupancy tracking, shelter statuses, facility amenities, occupancy change audit logs.
3. `in.sachetsaarthi.gis`: Evacuation route segments, road status (`OPEN`, `FLOODED`, `BLOCKED`), active hazard zones, geospatial safety evaluation (`evaluateEvacuationSafety`).
4. `in.sachetsaarthi.resources`: Standard resource categories, stock inventory (assets and consumables), transactional reservations/allocations, and requirement gap analysis.
5. `in.sachetsaarthi.cases`: Citizen rescue case lifecycle (`RECEIVED` to `RESOLVED`), priority escalation, PII redaction/masking, dispatch logs, and multi-channel intake.
6. `in.sachetsaarthi.tickets`: Human-support escalation tickets (`UNKNOWN_ROAD_STATUS`, `UNVERIFIED_LOCAL_CONDITION`), investigation notes, verification provenance, and promotion to incident knowledge.
7. `in.sachetsaarthi.incidentknowledge`: Field-verified intelligence records, validity windows (`valid_from`, `valid_until`), administrative approval and withdrawal workflow.
8. `in.sachetsaarthi.outcomes`: Citizen assistance evaluation, rating metrics, offline sync records, and idempotency tracking.

---

## 4. Database Migrations Baseline (Flyway V1–V12)

All 12 Flyway migrations have been verified against native PostgreSQL 18.6 + PostGIS 3.6.2:

| Migration Script | Name / Purpose | Verified Status |
|---|---|---|
| `V1__initial_schema.sql` | Alerts, alert areas, alert sources, references, instructions, audit events | Applied & Verified |
| `V2__postgis_spatial.sql` | PostGIS spatial columns (`polygon`, `circle_center`), spatial GiST indexes | Applied & Verified |
| `V3__knowledge_management.sql` | Knowledge documents, versions, chunks, extractions, approval lifecycle | Applied & Verified |
| `V4__knowledge_categories_seed.sql` | Standard disaster categories and default seed taxonomies | Applied & Verified |
| `V5__conversation_engine.sql` | Multi-turn dialogue sessions, message history, context summaries | Applied & Verified |
| `V6__emergency_safety_engine.sql` | EmergencySafetyEngine audit logs, decision risk tracking | Applied & Verified |
| `V7__irs_and_incidents.sql` | Administrative units, incidents, IRS role definitions, personnel, assignments | Applied & Verified |
| `V8__shelters_and_routes.sql` | Emergency shelters, occupancy audit logs, route segments, hazard zones | Applied & Verified |
| `V9__emergency_resources.sql` | Resource categories, emergency resources inventory, allocations, gap estimates | Applied & Verified |
| `V10__rescue_cases_and_tickets.sql` | Rescue cases, case status history, dispatch records, support tickets, notes | Applied & Verified |
| `V11__incident_knowledge_and_outcomes.sql` | Incident knowledge records, field reports, citizen outcomes, offline sync | Applied & Verified |
| `V12__demo_seed_data.sql` | North Bihar Kamla-Balan Flood demonstration scenario (all marked `is_demonstration=true`) | Applied & Verified |

---

## 5. Automated Test Suite Baseline

| Suite | Tests Executed | Passed | Failed | Skipped | Execution Time |
|---|---|---|---|---|---|
| **Backend Unit & MockMvc Tests** | 274 | 274 | 0 | 0 | 1m 16s |
| **PostgreSQL + PostGIS Integration Tests** (`*IT`) | 34 | 34 | 0 | 0 | 2m 45s |
| **Frontend Vitest Component & Contract Tests** | 29 | 29 | 0 | 0 | 12.2s |
| **Python Voice Gateway Tests** | 13 | 13 | 0 | 0 | 11.3s |
| **Total Automated Tests** | **350** | **350** | **0** | **0** | **4m 24s** |

---

## 6. Baseline Known Gaps & Limitations Prior to Repairs

1. **PostgreSQL vs H2 Production Alignment**:
   - The development environment was previously run with `--spring.profiles.active=h2`. While functional for smoke testing, production deployment requires PostgreSQL 16+ with PostGIS. Both environments are now verified to work.
2. **External Agency Dispatch Integration**:
   - SDRF, NDRF, Police, and Fire dispatch endpoints are internal administrative records (`case_dispatch_records`). No direct live government API connectivity exists; all field status entries are performed by designated IRS Operations Section Officers.
3. **Voice ASR Native-Language Coverage**:
   - Audio normalization, turn management, and Hindi ASR (`hi`) are verified with faster-whisper. Maithili (`mai`) is mapped through the IndicConformer adapter with explicit language identity retention, but native acoustic fine-tuning on regional dialect field recordings remains pending.
4. **Offline Synchronization Device Token Hashing**:
   - IndexedDB queues distress cases with client-side UUIDs. Server-assigned case numbers are generated upon network restoration.
