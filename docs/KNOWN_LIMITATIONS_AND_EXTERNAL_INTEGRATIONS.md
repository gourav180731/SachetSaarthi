# SACHETSAARTHI — Known Limitations & External Integrations Register

> **Verification Timestamp:** 2026-11-10T12:55:00+05:30  
> **Review Scope:** Platform Interfaces, Agency Boundaries, Network Fallbacks & Operational Grounding

---

## 1. Executive Summary

In disaster-response systems, transparency regarding external boundaries is critical to life safety. 

Per Non-Negotiable Rules 10, 11, 12, 13, and 14:
- SACHETSAARTHI does **not** claim external government agency integrations unless an actual working connection is independently verified.
- Operations are **not** marked as dispatched merely because an internal database record was created.
- Citizens are **not** marked as rescued merely because a case was assigned.
- Locally queued offline messages are **never** treated as delivered messages until server acknowledgment is received.

This document classifies every external interface and subsystem into its exact operational tier.

---

## 2. External Integration Classification Matrix

| External Agency / System | Claimed Function | Actual Verified Technical Status | Classification | Operational Reality |
|---|---|---|---|---|
| **C-DOT CAP Alert Feeds** | Common Alerting Protocol (CAP 1.2) Ingestion | CAP 1.2 XML parser fully implemented and verified (`CapXmlParser`, `CapLifecycleIT`). Ingests XML alert payloads, parses polygons and circles. | **IMPLEMENTED (LOCAL/POLLING/MANUAL)** | Live production integration with central C-DOT CMS servers requires secure government intranet VPN and authorized client certificates. Currently tested with official CAP 1.2 XML samples. |
| **NDMA / Bihar SDMA** | Safety doctrine and flood response SOPs | Verified NDMA and BSDMA flood guidelines ingested as structured knowledge cards in `knowledge_chunks` and `OfflineKnowledgeService`. | **IMPLEMENTED & TESTED (OFFLINE/LOCAL KB)** | No real-time automated API exists for NDMA SOPs. Guidance is curated, reviewed by emergency planners, and version-controlled. |
| **NDRF / SDRF Field Units** | Rescue dispatch and team assignment | Incident Command System (IRS) manages case lifecycle, team assignments, and boat telemetry (`case_dispatch_records`, `resource_allocations`). | **INTERNAL OPERATIONAL MANAGEMENT** | Does NOT have direct automated telemetry into NDRF command servers. Assignments are delivered via SACHETSAARTHI responder consoles, web interfaces, or EOC radio dispatchers. |
| **Emergency Response Support System (ERSS / 112 / 108)** | Emergency helpline escalation | System directs citizens to dial 112/108 during life-threatening crises and embeds emergency helpline metadata in AI responses. | **TELEPHONE DIRECTIVE / REFERRAL** | No automated Computer Aided Dispatch (CAD) packet injection into state 112 telephony switches. |
| **Central Water Commission (CWC) / IMD** | River water levels and rain forecast | Alert metadata accepts water levels, discharge rates, and rainfall severity attributes. | **CAP INGESTED ATTRIBUTE** | Does not connect directly to CWC hydrological telemetry sensors; relies on CAP messages issued by CWC/IMD. |
| **Local LLM Engine (Ollama / vLLM)** | AI Conversational Inference | Configured for local LLM endpoints (`http://localhost:11434`). System automatically detects unavailability and falls back to deterministic verified knowledge. | **OPTIONAL / FALLBACK PROTECTED** | When local LLM is offline or uninstalled, the platform functions with zero degradation using `OfflineKnowledgeService` and rule-based grounding. |

---

## 3. Operational State Classification

To prevent false confidence during field emergencies, SACHETSAARTHI strictly enforces the following semantic distinctions:

### 3.1 Case Status vs. Physical Reality
1. **`RECEIVED`:** The citizen's distress call has entered the database. **No team has been assigned.**
2. **`ACKNOWLEDGED`:** An EOC operator or Incident Commander has reviewed the case and validated the address.
3. **`ASSIGNED`:** A rescue unit (e.g. SDRF Bravo-2) has been designated. **The team is not yet en route.**
4. **`DISPATCHED`:** The team has departed the staging area with recorded vehicle/boat telemetry (`CaseDispatchRecord`).
5. **`ARRIVED`:** The team lead has confirmed physical contact at the GPS scene.
6. **`RESOLVED`:** Physical rescue is completed, citizens are safely evacuated, and outcome is confirmed.

> **RULE ENFORCEMENT:** A case is never presented to the citizen as "Help is arriving" until status transitions to `DISPATCHED` or `ARRIVED`.

### 3.2 Offline Queued vs. Server Delivered
- Offline PWA clients store outgoing distress reports in local IndexedDB with unique UUID idempotency keys.
- The UI displays these as: `QUEUED LOCALLY — AWAITING NETWORK CONNECTION`.
- Messages are only marked `DELIVERED TO EMERGENCY CONTROLLER` once the backend responds with HTTP 200/201 and an official `serverAssignedId`.

---

## 4. Known Technical Limitations

### 4.1 PostGIS Polygon vs. Live Road Sensor
- The GIS evacuation route engine calculates road passability based on:
  1. Active hazard polygons intersecting road geometry.
  2. Verified field situation reports (`route_segments.status = 'FLOODED'`).
- The system does **not** connect to live IoT water depth road sensors. Water depth values (e.g., 90cm on Mahisoth road) are entered by authorized Executive Engineers of the Water Resources Department.

### 4.2 Voice Accent & Dialect Coverage
- Hindi (`hi`) and English (`en`) are fully supported and tested for speech recognition and synthesis.
- Maithili (`mai`) and other 8th Schedule languages fall back to Hindi models. The system does **not** claim native acoustic model accuracy for regional Maithili, Bhojpuri, or Magahi dialects.

### 4.3 Hardware & Network Constraints
- The platform is designed to operate on modest server hardware (standard multi-core x86 CPU, 8GB RAM). It does not require high-end GPU accelerators.
- When running in an environment without internet connectivity, the backend continues to serve all emergency safety knowledge, shelter routing, and case management from local PostgreSQL and built-in offline cards.
