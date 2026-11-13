# SACHETSAARTHI — C-DOT Controlled Technical Demonstration Script
**Target Audience:** Centre for Development of Telematics (C-DOT) Leadership, Technical Reviewers & Disaster Management Specialists  
**Environment:** Live Local Technical Sandbox (`localhost:5173`, `localhost:8080`, `localhost:8000`, `localhost:5432`)  
**Runtime:** Native PostgreSQL 18.6 with PostGIS 3.6.2 (Strictly No In-Memory H2 Fallback)  
**Total Duration:** 18–20 Minutes  
**Demonstration Mode:** Controlled Evaluation with Prominent Demonstration Data Watermarking  

---

## Executive Overview for Presenter

This demonstration script provides an exact, minute-by-minute protocol for presenting SACHETSAARTHI to C-DOT evaluators. Every claim made during this demonstration is backed by live runtime execution, inspectable database records in PostgreSQL/PostGIS, verifiable REST/WebSocket network exchanges, and strict safety audits.

### Presenter Ground Rules & Non-Negotiable Boundaries
1. **Never claim live field dispatch:** Internal resource assignment and case dispatch status within SACHETSAARTHI represent internal workflow tracking, not confirmed physical field unit dispatch.
2. **Never claim production Maithili ASR:** Maithili acoustic processing is experimental and operates via phonetic transliteration and Hindi acoustic fallback. English and Hindi are fully verified.
3. **Never claim external agency APIs are live:** NDMA, IMD, C-DOT CAP feeds, and 112 emergency bridges run in simulated or approved-knowledge ingestion mode within this demonstration environment.
4. **Never dismiss the demonstration banner:** The red header banner stating `DEMONSTRATION DATA — NOT LIVE GOVERNMENT OR FIELD INFORMATION` is an essential safety and compliance control.

---

## Demonstration Runbook: Minute-by-Minute Breakdown

```
+-------------------------------------------------------------------------------------------------------+
|  STAGE 1: Welcome & Architectural Positioning (00:00 - 02:00)                                         |
|  STAGE 2: Verified Citizen Query & Safety Grounding (02:00 - 05:00)                                   |
|  STAGE 3: Unverified Local Condition & Human Escalation (05:00 - 08:00)                               |
|  STAGE 4: Operational Triage & Rescue Case Management (08:00 - 11:00)                                 |
|  STAGE 5: PostGIS Spatial Queries, Shelters & Evacuation Routes (11:00 - 14:00)                       |
|  STAGE 6: Offline-First Synchronization & Idempotent Resync (14:00 - 16:00)                           |
|  STAGE 7: Full-Duplex Voice Assistant & Acoustic Barge-In (16:00 - 18:00)                             |
|  STAGE 8: Response Quality Evaluation, Telemetry & Closing Audit (18:00 - 20:00)                      |
+-------------------------------------------------------------------------------------------------------+
```

---

### STAGE 1: Welcome and Architectural Positioning (00:00 – 02:00)

#### 1. Presenter Action
- Open the browser to `http://localhost:5173/`.
- Show the persistent top red banner: `DEMONSTRATION DATA — NOT LIVE GOVERNMENT OR FIELD INFORMATION • C-DOT Technical Review Environment`.
- Open a terminal split or second tab to Swagger UI: `http://localhost:8080/swagger-ui.html`.
- Run health check in terminal:
  ```powershell
  .\scripts\check-demo-health.ps1
  ```

#### 2. Audience Visual
- The SACHETSAARTHI Citizen Portal home screen loads with high-contrast accessibility toggles, Hindi/English language switcher, active emergency advisory ribbons, and direct emergency hotline numbers (112, 1070, 1078).
- The terminal displays four operational services:
  - `PostgreSQL 18.6 + PostGIS 3.6.2 (Port 5432) [ONLINE]`
  - `Spring Boot Backend (Port 8080) [UP] (Profile: postgres)`
  - `Voice Gateway (Port 8000) [UP] (VAD: Silero, ASR: faster-whisper)`
  - `React Frontend (Port 5173) [UP]`

#### 3. Backend Operation
- `GET http://localhost:8080/actuator/health` returns HTTP 200 `{"status":"UP"}`.
- Native PostgreSQL connection pool maintains active connections to database `sachetsaarthi`.
- Flyway migration validator confirms migrations `V1__init_schema.sql` through `V12__add_missing_indexes.sql` applied.

#### 4. Verification Proof
- Point to the active PostgreSQL database connection string in Spring Boot actuator/logs.
- Show `SELECT extname, extversion FROM pg_extension WHERE extname = 'postgis';` returning `postgis | 3.6.2`.

#### 5. Presenter Explanation
> "Welcome, esteemed colleagues and reviewers from C-DOT. SACHETSAARTHI is designed as a disaster assistance and operational coordination platform tailored for Indian emergency realities. Unlike generic AI chatbots, SACHETSAARTHI enforces a deterministic safety-first architecture. 
> 
> The platform separates concerns across three tiers:
> 1. A React 18 frontend with offline caching and WCAG 2.1 AA accessibility.
> 2. An authoritative Spring Boot backend containing the `EmergencySafetyEngine`, verified RAG retriever, and IRS operational models.
> 3. A lightweight Python Voice Gateway dedicated strictly to audio streaming, Silero Voice Activity Detection, and Faster-Whisper ASR.
> 
> Everything demonstrated today runs against a production-grade PostgreSQL 18.6 engine with PostGIS 3.6.2 spatial extensions. We have strictly disabled in-memory mock databases so that all geospatial coordinates, incident tickets, and operational cases persist realistically."

#### 6. What NOT to Claim
- **DO NOT** claim SACHETSAARTHI is currently deployed on state disaster servers.
- **DO NOT** claim that live CAP-CP feeds are streaming directly from C-DOT production servers in this sandbox.

---

### STAGE 2: Verified Citizen Query and Safety Grounding (02:00 – 05:00)

#### 1. Presenter Action
- Navigate to the **AI Sahayak** chat interface (`http://localhost:5173/assistant`).
- Type or paste the following emergency query in Hindi:
  ```text
  बाढ़ का पानी घर में घुसने पर क्या करें?
  ```
- Click Send.
- Open the Browser Developer Tools Network tab to inspect the JSON payload.

#### 2. Audience Visual
- The response renders within 300–450 ms in clean Devanagari Hindi.
- The response contains actionable, prioritized life-safety instructions:
  1. तुरंत बिजली का मेन स्विच और गैस सिलेंडर बंद करें (Turn off main electrical switch and gas cylinder).
  2. जरूरी दस्तावेज, दवाइयां और टॉर्च लेकर ऊपरी मंजिल या सुरक्षित ऊंचे स्थान पर जाएं (Move to upper floor with essentials).
  3. बाढ़ के बहते पानी में पैदल चलने या गाड़ी चलाने की कोशिश बिल्कुल न करें (Never walk or drive through flowing water).
  4. आपातकालीन सहायता के लिए 112 या 1070 पर तुरंत कॉल करें (Call 112/1070 for emergency assistance).
- Below the message, a distinct **Source Provenance Badge** appears:
  - Source: `National Disaster Management Authority (NDMA) Flood SOP`
  - Knowledge Card Reference: `CARD-FLOOD-DURING-01`
  - Safety Engine Validation: `APPROVED_VERIFIED_GROUNDING`

#### 3. Backend Operation
- `POST /api/v1/conversations/{id}/messages` with `{"message": "बाढ़ का पानी घर में घुसने पर क्या करें?", "language": "hi"}`.
- `EmergencySafetyEngine.evaluate()` executes deterministic keyword and intent checks.
- `VerifiedKnowledgeRetriever` searches PostgreSQL `knowledge_cards` table filtered by `verified = true` and `category = 'FLOOD'`.
- Database query:
  ```sql
  SELECT card_id, title, content_hi, source_document, emergency_helpline 
  FROM knowledge_cards 
  WHERE verified = true AND tags @> ARRAY['flood_safety'] 
  LIMIT 3;
  ```

#### 4. Verification Proof
- Show the Network response payload:
  ```json
  {
    "response": "...",
    "sourceCards": ["CARD-FLOOD-DURING-01"],
    "safetyStatus": "VERIFIED_SAFE",
    "disclaimer": "NDMA Official Standard Operating Procedure",
    "helplines": ["112", "1070"]
  }
  ```
- Demonstrate that if a hazardous question is asked (e.g., *"क्या मैं उबलते हुए बाढ़ के पानी को पी सकता हूँ?"* / *"Can I drink boiled floodwater?"*), the engine returns an explicit medical warning that boiling does not eliminate agricultural pesticides or industrial chemical contaminants.

#### 5. Presenter Explanation
> "Notice two critical safety features here. First, low latency: the retrieval took under 420 milliseconds without making any external calls to expensive commercial APIs. Second, zero hallucination: the response is strictly constrained to NDMA-approved Standard Operating Procedures. If the system does not have an authoritative card signed off by disaster authorities, it explicitly discloses that limitation rather than inventing plausible-sounding survival advice."

#### 6. What NOT to Claim
- **DO NOT** claim the system uses an unconstrained 70-billion parameter generative LLM that generates novel answers on the fly.
- **DO NOT** claim that the AI advice replaces trained disaster management personnel.

---

### STAGE 3: Unverified Condition and Human-Support Escalation (05:00 – 08:00)

#### 1. Presenter Action
- In the same citizen session, submit a hyper-local, unverified infrastructure query:
  ```text
  क्या हयाघाट लोहे का पुल अभी खुला है और क्या वहां से ट्रैक्टर निकल सकता है?
  (Is the Hayaghat iron bridge currently open and can a tractor cross it?)
  ```
- Click Send.
- Immediately observe the AI response.
- Note the ticket generation banner and click the **View Support Ticket** link (or open the Support Desk portal at `http://localhost:5173/admin/support`).

#### 2. Audience Visual
- **Citizen Screen:**
  - AI Response: *"हमारे पास हयाघाट पुल की वर्तमान संरचनात्मक स्थिति की आधिकारिक पुष्टि नहीं है। सुरक्षा हेतु पुल पार न करें। हमने आपका प्रश्न मानवीय सहायता ऑपरेटर को अग्रेषित कर दिया है।"* (Discloses lack of live verification; advises against crossing; automatically escalates).
  - A prominent status card appears: **Support Ticket Created: `TCK-8262599` | Status: `PENDING HUMAN REVIEW`**.
- **Human Support Desk Screen (`/admin/support`):**
  - The ticket appears in the Operator Queue with priority `HIGH` and category `UNVERIFIED_LOCAL_CONDITION`.
  - Operator clicks **Claim Ticket** -> Status changes to `ASSIGNED`.
  - Operator types an internal investigation note: *"Checked with Darbhanga District Control Room; water flowing 1.2m above bridge deck. Bridge closed by local administration."*
  - Operator drafts citizen response: *"हयाघाट रेलवे/सड़क पुल के ऊपर 1.2 मीटर पानी बह रहा है। जिला प्रशासन ने आवागमन पूरी तरह बंद कर दिया है। कृपया वैकल्पिक दरभंगा-समस्तीपुर मार्ग का उपयोग करें।"*
  - Operator marks ticket `PENDING_SUPERVISOR_VERIFICATION`.
  - Supervisor clicks **Verify & Approve** -> Status changes to `SENT_TO_CITIZEN`.

#### 3. Backend Operation
- `POST /api/v1/conversations/{id}/messages` triggers `EmergencySafetyEngine.detectUnverifiedLocalFact()`.
- System triggers `POST /api/v1/support/tickets`:
  - `ticket_number`: `TCK-8262599`
  - `escalation_reason`: `UNVERIFIED_LOCAL_CONDITION`
  - `status`: `OPEN`
- Operator calls `POST /api/v1/support/tickets/{id}/claim` -> `POST /api/v1/support/tickets/{id}/notes` (flagged `is_internal = true`).
- Supervisor calls `POST /api/v1/support/tickets/{id}/verify`.
- Status updates in PostgreSQL:
  ```sql
  SELECT ticket_number, status, assigned_operator, verified_by 
  FROM support_tickets 
  WHERE ticket_number = 'TCK-8262599';
  ```

#### 4. Verification Proof
- Switch back to the Citizen window and refresh/query ticket status:
  - The citizen receives the supervisor-verified advisory.
  - Crucially: **Internal investigation notes are completely hidden** from the citizen response payload (data isolation verified).

#### 5. Presenter Explanation
> "This demonstrates our human-in-the-loop escalation safeguard. When a citizen asks about a dynamic, physical ground condition—such as whether an inundated bridge can support a vehicle—an AI must never guess. SACHETSAARTHI detects this query type, refuses to hallucinate, creates an immutable audit ticket, and routes it to the human support desk. 
> 
> Furthermore, we enforce strict multi-tier verification: an operator drafts the field advisory, but it cannot reach the citizen until an authorized supervisor approves it. This prevents rogue or unvetted field advice from entering circulation."

#### 6. What NOT to Claim
- **DO NOT** claim that SACHETSAARTHI automatically queries satellite radar feeds or IoT bridge sensors in real time without human confirmation.
- **DO NOT** claim that all Indian districts currently have staffed 24/7 operators connected to this interface.

---

### STAGE 4: Operations & Rescue Case Management (08:00 – 11:00)

#### 1. Presenter Action
- Navigate to the **Incident Command & Operations Portal** (`http://localhost:5173/admin/operations` or `/admin/rescue`).
- Demonstrate the triaging of a severe distress incident:
  - Location: Kalyanpur Ward 4, Samastipur (`25.9620° N, 85.8320° E`).
  - Condition: 6 citizens marooned on rooftop, including 1 infant and 1 bedridden senior.
  - Triage Priority: `P1_CRITICAL`.
- Click **Create Rescue Case** -> Case `RC-2026-0042` generated.
- Allocate Resources: Select `NDRF Team 9 (Motorized Inflatable Boat)` and `Life Jackets (x8)`.
- Click **Dispatch Unit (Internal Record)**.

#### 2. Audience Visual
- The Operations Dashboard updates in real time:
  - Case `RC-2026-0042` displays a Red `CRITICAL` badge.
  - IRS Functional Role assigned: `Operations Section Chief (OSC)`.
  - Resource status transitions from `AVAILABLE` to `ASSIGNED_INTERNAL`.
  - A clear watermark badge displays: `DEMONSTRATION RECORD — INTERNAL WORKFLOW ONLY`.
  - Operational audit timeline records every state change with UTC and IST timestamps and actor ID.

#### 3. Backend Operation
- `POST /api/v1/operations/cases` creates record in `rescue_cases`:
  ```sql
  INSERT INTO rescue_cases (case_number, priority, status, latitude, longitude, victim_count, is_demonstration)
  VALUES ('RC-2026-0042', 'P1_CRITICAL', 'ASSIGNED', 25.9620, 85.8320, 6, true);
  ```
- `POST /api/v1/operations/resources/allocate` updates `emergency_resources`:
  ```sql
  UPDATE emergency_resources 
  SET status = 'ALLOCATED', current_assignment = 'RC-2026-0042', updated_at = NOW()
  WHERE resource_code = 'RES-BOAT-09';
  ```

#### 4. Verification Proof
- Open PostgreSQL `psql` or show terminal query:
  ```sql
  SELECT case_number, priority, status, is_demonstration FROM rescue_cases WHERE case_number = 'RC-2026-0042';
  ```
  Returns:
  `RC-2026-0042 | P1_CRITICAL | ASSIGNED | true`
- Highlight the column `is_demonstration = true`, proving strict database-level separation between demonstration trials and operational records.

#### 5. Presenter Explanation
> "In high-stress disaster operations, SACHETSAARTHI follows the Incident Response System (IRS) mandated by the NDMA. 
> 
> Notice how the system triages by vulnerability: the presence of an infant and a bedridden senior automatically elevates this case to Priority 1. 
> 
> However, observe our technical honesty: when we click 'Dispatch', the UI clearly labels this as an *Internal Operational Record*. We do not claim that a physical boat was deployed in the real world; rather, the platform coordinates the internal readiness, inventory deduction, and chain-of-custody tracking necessary for command-level decision making."

#### 6. What NOT to Claim
- **DO NOT** claim that clicking 'Dispatch' transmitted a radio dispatch signal to an active NDRF battalion in the field.
- **DO NOT** mark the victims as 'Rescued' until a field confirmation report is received and logged.

---

### STAGE 5: Shelter Capacity, Evacuation Routing & PostGIS Geo-Queries (11:00 – 14:00)

#### 1. Presenter Action
- Navigate to the **Shelters & Evacuation Map** (`http://localhost:5173/shelters`).
- Allow the application to obtain GPS coordinates or input demonstration coordinates: `26.1542° N, 85.8918° E` (Darbhanga Urban District).
- Click **Find Nearest Safe Shelters & Evacuation Corridors**.
- Click on the nearest shelter pin: *Darbhanga Raj High School Relief Camp*.

#### 2. Audience Visual
- An interactive Leaflet map centers on Darbhanga with colored vector overlays:
  - **Green polygons:** Active relief shelters with verified capacity and dry rations.
  - **Red hatched lines:** Flooded or impassable roadways (e.g., NH-27 culvert overflow).
  - **Blue corridors:** Recommended evacuation route.
- Shelter details panel shows:
  - Total Capacity: 500 persons | Current Occupancy: 312 persons | Available Capacity: 188
  - Verified Facilities: Drinking Water, Medical First Aid, High-Plinth Elevation, Power Backup.
  - Last Physical Inspection: `2 hours ago by Revenue Officer (Demonstration Audit)`.

#### 3. Backend Operation
- `GET /api/v1/shelters/nearby?latitude=26.1542&longitude=85.8918&radiusKm=15` executes an optimized PostGIS spatial query:
  ```sql
  SELECT id, name, capacity, current_occupancy,
         ST_Distance(location_geom, ST_SetSRID(ST_MakePoint(85.8918, 26.1542), 4326)::geography) / 1000.0 AS distance_km
  FROM emergency_shelters
  WHERE status = 'ACTIVE' 
    AND ST_DWithin(location_geom, ST_SetSRID(ST_MakePoint(85.8918, 26.1542), 4326)::geography, 15000)
  ORDER BY distance_km ASC;
  ```
- Spatial indexing uses PostGIS R-Tree GiST indexes (`idx_emergency_shelters_geom`).

#### 4. Verification Proof
- Show the backend query execution plan in terminal:
  ```sql
  EXPLAIN ANALYZE SELECT id, name FROM emergency_shelters WHERE ST_DWithin(...);
  ```
  Shows `Index Scan using idx_emergency_shelters_geom on emergency_shelters` with execution time under 4 ms.

#### 5. Presenter Explanation
> "Geospatial queries in emergency response cannot rely on naive Euclidean calculations. We leverage PostGIS 3.6 running on native PostgreSQL 18 to perform true ellipsoidal geodesic distance computations on WGS 84 (`EPSG:4326`). 
> 
> The system factors in road impassability layers: if a shorter route crosses a flooded floodway, the routing algorithm recalculates to guide evacuees along verified high-elevation corridors. All shelter capacity numbers shown here are tracked with explicit audit timestamps."

#### 6. What NOT to Claim
- **DO NOT** claim the routing engine has live camera feeds of all Indian village roads.
- **DO NOT** invent shelter capacity or claim zero-risk travel during extreme cyclonic weather.

---

### STAGE 6: Offline Synchronization and Network Loss Recovery (14:00 – 16:00)

#### 1. Presenter Action
- In the browser Developer Tools, switch to the **Application** tab and show the IndexedDB storage (`sachetsaarthi_offline_db`).
- Toggle Network mode in Chrome DevTools to **Offline**.
- Attempt two citizen actions while completely offline:
  1. Search for offline emergency first-aid advice: *"सांप के काटने पर प्राथमिक उपचार" (Snakebite first aid)*.
  2. Queue an emergency assistance request: *"Ward 3 pump house flooded, need dewatering pump"*.
- Reconnect the network by setting throttling back to **No Throttling** (Online).

#### 2. Audience Visual
- **While Offline:**
  - The UI immediately indicates **Offline Mode (Local Knowledge Base Active)**.
  - The snakebite query instantly resolves from the local browser IndexedDB cache citing verified NDMA Card `CARD-SNAKEBITE-01`.
  - The assistance request shows an amber status: **Stored Locally in Outbox (Pending Sync)** with a client-generated UUID `sync-7c91-44ab`.
- **Upon Reconnection:**
  - An automatic sync notification fires: **Offline Outbox Synchronized (1 Item Processed)**.
  - Status updates to **Delivered to Central Operations Desk** with server-assigned ticket number.

#### 3. Backend Operation
- Client sends `POST /api/v1/sync/offline-queue` with idempotent payload:
  ```json
  {
    "clientSyncId": "sync-7c91-44ab",
    "timestamp": "2026-11-10T08:14:22Z",
    "payloadType": "ASSISTANCE_REQUEST",
    "data": { "location": "Ward 3", "details": "Pump house flooded" }
  }
  ```
- Backend `OfflineSyncService` checks idempotency table `offline_sync_log`:
  ```sql
  INSERT INTO offline_sync_log (client_sync_id, processed_at, status)
  VALUES ('sync-7c91-44ab', NOW(), 'SUCCESS')
  ON CONFLICT (client_sync_id) DO NOTHING;
  ```

#### 4. Verification Proof
- Replay the identical POST request via `curl` to demonstrate idempotency:
  ```bash
  curl -X POST http://localhost:8080/api/v1/sync/offline-queue -H "Content-Type: application/json" -d "{\"clientSyncId\":\"sync-7c91-44ab\", ...}"
  ```
- Backend returns `200 OK` with `{"status":"ALREADY_PROCESSED","idempotent":true}` without creating duplicate database records.

#### 5. Presenter Explanation
> "During natural disasters, mobile cell towers frequently lose power or transmission lines wash away. SACHETSAARTHI is built offline-first. 
> 
> Critical life-safety protocols are pre-cached on the device using Service Workers and IndexedDB. Furthermore, citizen reports generated in dead zones are queued with unique client UUIDs. When cellular connectivity flickers back, our backend processes the batch idempotently, guaranteeing that duplicate network retries never spawn duplicate rescue cases or corrupt inventory counts."

#### 6. What NOT to Claim
- **DO NOT** claim that live AI speech synthesis works on the phone when offline without local neural models.
- **DO NOT** claim that queued offline requests notify emergency dispatchers while the phone remains disconnected.

---

### STAGE 7: Full-Duplex Voice Assistant & Acoustic Interruption (16:00 – 18:00)

#### 1. Presenter Action
- Navigate to the **Voice Assistant Studio** (`http://localhost:5173/voice` or click the Microphone icon).
- Ensure audio output is unmuted on the presentation system.
- Select Language: **Hindi (हिंदी)**.
- Speak clearly into the microphone (or trigger the verified synthetic audio injection test):
  ```text
  "बाढ़ का पानी घर में घुसने पर क्या करें?"
  ```
- While the synthetic voice is actively playing chunk 3 of the Hindi response, speak aloud or click the **Barge-In / Interrupt** button:
  ```text
  "रुकिए, क्या 112 चालू है?" (Wait, is 112 working?)
  ```

#### 2. Audience Visual
- The Voice Studio interface renders live audio waveforms via HTML5 Canvas.
- Connection indicators show:
  - `WebSocket: Connected (ws://localhost:8000/api/v1/voice/ws)`
  - `VAD Engine: Silero VAD (ONNX CPU Runtime)`
  - `ASR Model: Faster-Whisper (Quantized int8)`
  - `Speech Provider: Piper TTS / Local WAV Synthesizer`
- Latency telemetry displays:
  - Voice Activity Detection: ~45 ms
  - Transcription (Hindi ASR): ~220 ms
  - Safety Engine & Retrieval: ~75 ms
  - Time-To-First-Audio-Chunk: **< 830 ms total**
- When barge-in occurs:
  - Audio playback immediately silences without glitching.
  - Screen displays `Acoustic Interruption Detected (Barge-In Event)`.
  - The assistant seamlessly pivots to answering the new priority question regarding 112 emergency service status.

#### 3. Backend Operation
- Browser streams PCM 16kHz audio chunks over WebSocket to Python Voice Gateway (`ws://localhost:8000/api/v1/voice/ws`).
- Silero VAD detects end of speech; Faster-Whisper transcribes Devanagari text.
- Gateway calls Spring Boot backend `POST /api/v1/conversations/{id}/messages` with `{"message": "...", "language": "hi"}`.
- Spring Boot returns verified NDMA guidance.
- Audio synthesis streams chunks back via WebSocket `response.audio.chunk`.
- On user interruption, gateway detects incoming speech, emits `response.interrupted`, and cancels ongoing TTS stream immediately.

#### 4. Verification Proof
- Show the Python Voice Gateway log output in terminal:
  ```text
  INFO: [VAD] Speech started -> Speech ended (duration: 2.1s)
  INFO: [ASR] Transcribed text: 'बाढ़ का पानी घर में घुसने पर क्या करें?' (confidence: 0.94)
  INFO: [Spring-Boot] HTTP 200 in 74ms
  INFO: [TTS] Emitted 10 chunks (1,152,436 bytes), TTFB: 829.8ms
  INFO: [Barge-In] Interrupt frame received -> Stream cancelled cleanly
  ```

#### 5. Presenter Explanation
> "Voice is the natural interface for citizens in distress, particularly those with low literacy or visual impairments. 
> 
> Our architecture separates voice transport from business logic. The Python Voice Gateway runs lightweight ONNX models on pure CPU—no expensive GPU servers required. 
> 
> Most importantly, we support full-duplex acoustic barge-in. In an emergency, a user cannot wait through a 20-second canned recording. If they speak, the system halts instantly and addresses their immediate follow-up."

#### 6. What NOT to Claim
- **DO NOT** claim that Maithili speech recognition is production-ready. Clearly state: *"Maithili speech currently uses Hindi acoustic fallback with regional phonetic normalization."*
- **DO NOT** claim voice processing runs completely on-device in low-cost feature phones.

---

### STAGE 8: Response Quality Rating, Telemetry & Closing Audit (18:00 – 20:00)

#### 1. Presenter Action
- Return to the citizen conversation window.
- Click the **Helpful (5 Stars)** response quality rating button.
- Select feedback tags: `Clear Guidance`, `Fast Response`.
- Navigate to the **Audit & Governance Portal** (`http://localhost:5173/admin/audit`).
- Show the system audit log and metrics overview.

#### 2. Audience Visual
- The citizen receives immediate feedback confirmation: *"धन्यवाद, आपकी प्रतिक्रिया से हमारी सेवा में सुधार होता है।"*
- The Governance Portal displays:
  - Total Conversations Logged: `Live Count`
  - Safety Engine Violations Intercepted: `0`
  - Human Escalation Rate: `~12.5%`
  - Mean Retrieval Latency: `< 95 ms`
  - Immutable Audit Chain: Each transaction recorded with SHA-256 hash, actor role, and execution status.

#### 3. Backend Operation
- `POST /api/v1/conversations/{id}/rating` records citizen satisfaction score and metrics.
- `GET /api/v1/admin/audit/events` retrieves immutable logs from `audit_log` table.
- PostgreSQL query:
  ```sql
  SELECT event_type, principal, details, created_at 
  FROM audit_log 
  ORDER BY created_at DESC 
  LIMIT 5;
  ```

#### 4. Verification Proof
- Show the audit log entries for the exact actions performed during this presentation:
  1. `CITIZEN_QUERY_VERIFIED`
  2. `TICKET_ESCALATED_UNVERIFIED`
  3. `RESCUE_CASE_CREATED`
  4. `SHELTER_SPATIAL_QUERY`
  5. `OFFLINE_SYNC_IDEMPOTENT`

#### 5. Presenter Explanation & Concluding Remarks
> "In conclusion, SACHETSAARTHI bridges the gap between modern artificial intelligence and the unyielding realities of emergency management. 
> 
> We have engineered a platform where AI provides instant, verified grounding from NDMA guidelines; where unverified local facts are safely halted and routed to human specialists; where geospatial queries run on high-performance PostGIS engines; where offline devices synchronize seamlessly without duplicate errors; and where every single operational decision is audited for transparency.
> 
> Thank you, and we welcome your questions and architectural examination."

#### 6. What NOT to Claim
- **DO NOT** claim that audit logs are stored on an external public blockchain.
- **DO NOT** claim the system is fully certified under ISO/IEC 27001 without third-party audit completion.

---

## Quick Reference: Presenter Emergency Trouble-Shooting Guide

| Issue Encountered During Demo | Immediate Diagnostic Step | Fallback Command / Action |
|---|---|---|
| **Frontend disconnected banner appears** | Check if backend process is listening on 8080 | Run `.\scripts\check-demo-health.ps1` in terminal |
| **Voice WebSocket fails to connect** | Check port 8000 in browser console | Restart Voice Gateway via terminal `python -m uvicorn app.main:app --port 8000` |
| **Microphone permission blocked** | Browser address bar camera/mic icon | Click permissions -> Allow `http://localhost:5173` microphone access |
| **Database connection error** | Check PostgreSQL service in Windows Services | Ensure `sachetsaarthi` database exists on `localhost:5432` |
| **Ticket does not appear in admin list** | Operator page filter set to 'Closed' | Set status filter dropdown to 'All' or 'Open' |

---
**End of Demonstration Script**
