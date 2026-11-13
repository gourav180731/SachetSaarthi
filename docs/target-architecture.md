# SACHETSAARTHI Target System Architecture

## 1. Architectural Overview

SACHETSAARTHI is architected as an Incident Response System (IRS)-aligned, AI-assisted, voice-enabled emergency response, human-support, rescue coordination, and resource management platform. The system connects citizens in distress, multi-tier automated safety-first AI assistance, human field support operators, and official incident command hierarchies.

Official alert systems (such as C-DOT, NDMA, SACHET, and CAP feeds) remain authoritative sovereign sources of public warnings. SACHETSAARTHI serves as a supporting citizen-assistance and operational-information platform without replacing official statutory command.

```text
                     CITIZENS
                         |
             +-----------+-----------+
             |                       |
         TEXT ASSISTANT          VOICE ASSISTANT
             |                       |
             |                  PYTHON VOICE GATEWAY
             |                  ASR / VAD / TTS (FastAPI)
             |                       |
             +-----------+-----------+
                         |
                 SPRING BOOT BACKEND
                         |
             CENTRAL EMERGENCY RESPONSE
                       ENGINE
                         |
       +-----------------+-----------------+
       |                 |                 |
   VERIFIED RAG     SAFETY ENGINE     INCIDENT CONTEXT
       |                 |                 |
       +-----------------+-----------------+
                         |
                RESPONSE DECISION
                         |
       +-----------------+------------------+
       |                 |                  |
   SAFE AI ANSWER   HUMAN ESCALATION   DISTRESS CASE
   (Outcome A)      (Outcome B)        (Outcome C)
       |                 |                  |
       |             FIELD SUPPORT       CASE ROUTING
       |                 |                  |
       +-----------------+------------------+
                         |
                INCIDENT MANAGEMENT
                         |
             IRS-ALIGNED WORKFLOW
                         |
       +-----------------+------------------+
       |                 |                  |
   EVACUATION        SHELTER          RESOURCE INVENTORY
   MANAGEMENT        MANAGEMENT       AND AVAILABILITY
       |                 |                  |
       +-----------------+------------------+
                         |
                 RESPONSE COORDINATION
                         |
                 CASE OUTCOME TRACKING
                         |
                  EVALUATION ENGINE
```

---

## 2. Core Architectural Principles

1. **Spring Boot as Single Operational Authority:**
   All core business logic, RAG retrieval, Emergency Safety Engine evaluations, case state transitions, support ticket verification, shelter capacities, and resource reservations are transactionally managed by the Spring Boot backend (`sachetsaarthi-app`).

2. **Python Speech Gateway as Audio Processor:**
   The Python FastAPI Voice Gateway handles ASR (speech recognition), VAD (voice activity detection), turn-taking / barge-in interruption, and TTS (speech synthesis). It never makes autonomous emergency decisions or bypasses backend safety filters.

3. **Human-In-The-Loop Escalation:**
   Unverified road conditions, local flood levels, or safety violations trigger automatic Support Tickets in the Human Support Inbox, delivering verified instructions back into the citizen conversation upon operator approval.

4. **Multi-Channel Distress Ingestion with Offline Resilience:**
   Distress requests arrive via web, voice, field reports, or offline PWA queues. Offline queues utilize client-generated idempotency keys and IndexedDB, ensuring zero data loss and deduplicated sync upon reconnection.

5. **Strict PostGIS/GIS Route Safety Verification:**
   Evacuation routes are cross-checked against active hazard zones. Unverified or submerged roads are never suggested as safe evacuation corridors.
