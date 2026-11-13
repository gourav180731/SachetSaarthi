# SACHETSAARTHI — Technical Demonstration Readiness Checklist
**Audience:** Presenter, Technical Operations Lead & Systems Demonstrator  
**Purpose:** Pre-flight verification, live stage tracking, and post-demonstration audit for C-DOT technical reviews  
**Verification Target:** Native PostgreSQL 18.6 + PostGIS 3.6.2, Spring Boot 4.1.2, Python Voice Gateway, React 18  

---

## 1. PRE-DEMONSTRATION CHECKLIST (T-30 to T-0 Minutes)

Perform these checks in order before admitting evaluators or commencing the presentation.

### 1.1 Infrastructure & Service Health Check
- [ ] **PostgreSQL 18.6 Service Active:**
  - Verify PostgreSQL service is running on port `5432`.
  - Command: `Get-Service postgresql*` or `Test-NetConnection -Port 5432 -ComputerName localhost`.
  - Confirm PostGIS extension:
    ```sql
    psql -U postgres -d sachetsaarthi -c "SELECT extname, extversion FROM pg_extension WHERE extname = 'postgis';"
    ```
    *Expected Output:* `postgis | 3.6.2`
- [ ] **Spring Boot 4.1.2 Backend Active:**
  - Running on `http://localhost:8080/` with `--spring.profiles.active=postgres`.
  - Health endpoint returns `{"status":"UP"}`:
    ```powershell
    Invoke-RestMethod -Uri http://localhost:8080/actuator/health
    ```
  - Swagger UI accessible: `http://localhost:8080/swagger-ui.html`.
  - Confirm NO in-memory H2 database is active.
- [ ] **Python Voice Gateway Active:**
  - Running on `http://localhost:8000/` via Uvicorn.
  - Health endpoint confirms models loaded and Spring Boot connection:
    ```powershell
    Invoke-RestMethod -Uri http://localhost:8000/health
    ```
    *Expected Output:* `{"status":"ok","vad":"silero_vad","asr":"faster-whisper","spring_boot_connected":true}`.
- [ ] **React Frontend Active:**
  - Running on `http://localhost:5173/` via Vite.
  - Production build verified: `npm run build` exits 0 with zero TypeScript errors.
- [ ] **Unified Health Script Verification:**
  - Run the automated health check script:
    ```powershell
    .\scripts\check-demo-health.ps1
    ```
    *Required Result:* `Status: ALL 4 SERVICES OPERATIONAL AND DEMO-READY (Exit code 0)`.

### 1.2 Database & Data State Preparation
- [ ] **Flyway Migrations Verified:**
  - Check Flyway schema history: Migrations `V1` through `V12` applied successfully with `success = true`.
- [ ] **Demonstration Watermark Tagging:**
  - Confirm demonstration records carry `is_demonstration = true`:
    ```sql
    SELECT COUNT(*) FROM rescue_cases WHERE is_demonstration = true;
    ```
- [ ] **Clean Outbox State:**
  - Clear any stale browser IndexedDB outbox queue items from prior test runs.
- [ ] **Knowledge Base Grounding Seeded:**
  - Confirm NDMA Flood SOP cards exist in `knowledge_cards` table (`CARD-FLOOD-DURING-01`, `CARD-FLOOD-AFTER-01`, `CARD-SNAKEBITE-01`).

### 1.3 Audio Hardware & Browser Permissions
- [ ] **Microphone Permission:**
  - Open `http://localhost:5173/voice` in Google Chrome or Microsoft Edge.
  - Ensure microphone permission is granted (`chrome://settings/content/microphone`).
- [ ] **Audio Output Device:**
  - Unmute presentation laptop / monitor speakers.
  - Test test-tone or sample TTS playback at 50% volume.
- [ ] **Acoustic Environment:**
  - Ensure background room noise is below 60 dB to prevent erratic VAD triggering.

### 1.4 Presentation Environment & UI View
- [ ] **Visible Demonstration Banner:**
  - Confirm top red watermark is visible across all routes:
    `DEMONSTRATION DATA — NOT LIVE GOVERNMENT OR FIELD INFORMATION • C-DOT Technical Review Environment`.
- [ ] **Browser Zoom Level:** Set to 100% or 110% for optimal projection legibility.
- [ ] **Browser Tabs Prepared:**
  1. Tab 1: `http://localhost:5173/` (Citizen Portal Home)
  2. Tab 2: `http://localhost:5173/assistant` (AI Sahayak Chat)
  3. Tab 3: `http://localhost:5173/voice` (Voice Assistant Studio)
  4. Tab 4: `http://localhost:5173/admin/support` (Human Support Desk)
  5. Tab 5: `http://localhost:5173/shelters` (PostGIS Shelters & Evacuation Map)
  6. Tab 6: `http://localhost:8080/swagger-ui.html` (Spring Boot API Docs)
- [ ] **Terminal Windows Prepared:**
  - Split terminal showing Spring Boot logs and Voice Gateway logs for live telemetry inspection.

---

## 2. DURING DEMONSTRATION CHECKLIST (Stage-by-Stage Tracking)

Follow these verification checkpoints while guiding reviewers through the demonstration script.

| Stage | Planned Action | Critical Verification Marker | Check |
|---|---|---|:---:|
| **Stage 1 (00:00–02:00)** | Architecture & Health Check | Terminal runs `check-demo-health.ps1` with all 4 services green; PostGIS 3.6.2 confirmed. | [ ] |
| **Stage 2 (02:00–05:00)** | Citizen Flood Safety Query | Response returns in Hindi within 450ms; cites `NDMA Official SOP: CARD-FLOOD-DURING-01`; 112/1070 helplines present. | [ ] |
| **Stage 3 (05:00–08:00)** | Unverified Bridge Condition | AI refuses to guess; opens Ticket `TCK-...`; Operator adds private internal note; Supervisor approves; Citizen gets verified update. | [ ] |
| **Stage 4 (08:00–11:00)** | Operations & Rescue Case Triage | Critical P1 case created for rooftop victims; resource allocated; internal record clearly marked `is_demonstration = true`. | [ ] |
| **Stage 5 (11:00–14:00)** | PostGIS Spatial Routing & Shelters | Map displays active shelters within 15 km; distance computed via PostGIS `ST_Distance` on WGS 84; execution time < 5ms. | [ ] |
| **Stage 6 (14:00–16:00)** | Offline Sync & Network Recovery | DevTools set to Offline; snakebite first aid works from IndexedDB; assistance request queued; on reconnection, synced idempotently. | [ ] |
| **Stage 7 (16:00–18:00)** | Voice Assistant & Barge-In | Spoken Hindi query answered via synthesized speech in < 850ms; user interrupts on chunk 3; audio halts immediately. | [ ] |
| **Stage 8 (18:00–20:00)** | Rating, Telemetry & Audit Log | 5-star rating recorded; audit log displays cryptographic SHA-256 event trail in PostgreSQL `audit_log` table. | [ ] |

---

## 3. STRICT "WHAT NOT TO CLAIM" AUDIT CHECKLIST

Reviewers are senior telecommunications and government technical evaluators. Ensure the demonstrator does not violate any of the following guardrails:

- [ ] **Do NOT claim live physical rescue dispatch:** Internal allocation does not command physical boats.
- [ ] **Do NOT claim production Maithili ASR:** State transparently that Maithili uses Hindi acoustic fallback.
- [ ] **Do NOT claim live CAP-CP connectivity:** CAP alerts shown are ingested demonstration records.
- [ ] **Do NOT claim automated IoT bridge telemetry:** Structural assessments require human verification.
- [ ] **Do NOT claim unconstrained generative AI:** All emergency guidance is bounded to NDMA/IMD knowledge cards.
- [ ] **Do NOT hide the demonstration watermark:** The red disclaimer banner must remain visible throughout.

---

## 4. POST-DEMONSTRATION CHECKLIST (Teardown & Audit Preservation)

Perform immediately after concluding the session.

### 4.1 Telemetry & Audit Preservation
- [ ] **Export Demonstration Audit Log:**
  - Export audit entries created during presentation:
    ```sql
    psql -U postgres -d sachetsaarthi -c "COPY (SELECT * FROM audit_log WHERE created_at >= NOW() - INTERVAL '1 hour') TO STDOUT WITH CSV HEADER;" > demo_audit_export.csv
    ```
- [ ] **Preserve Voice Gateway Logs:**
  - Verify no unhandled Python exceptions occurred during streaming.
- [ ] **Inspect Spring Boot Metrics:**
  - Review `/actuator/metrics/http.server.requests` to confirm 95th percentile latency remained under 500 ms.

### 4.2 Graceful Teardown
- [ ] **Stop Web Application Daemons:**
  - Execute the automated stop script:
    ```powershell
    .\scripts\stop-demo.ps1
    ```
  - Confirms ports `5173`, `8000`, and `8080` are freed cleanly.
- [ ] **PostgreSQL Service State:**
  - Leave PostgreSQL 18.6 running or stop if complete machine shutdown is required:
    ```powershell
    Stop-Service postgresql-x64-18
    ```
- [ ] **Session Archive:**
  - Archive all logs and database snapshots for evaluator follow-up inquiries.

---
**Checklist Completed By:** ___________________________  
**Date & Time of Demonstration:** ___________________________  
**Evaluator Organization:** Centre for Development of Telematics (C-DOT)
