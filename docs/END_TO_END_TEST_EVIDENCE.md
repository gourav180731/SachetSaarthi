# SACHETSAARTHI — End-to-End Test Evidence

> **Audit Timestamp:** 2026-11-10T12:52:00+05:30  
> **Backend Base URL:** `http://localhost:8080`  
> **Database:** PostgreSQL 18.6 with PostGIS 3.6.2  
> **Execution Engine:** Live HTTP Requests (`test_e2e_workflows.mjs`) & Automated JUnit/Surefire Test Suites

---

## 1. Executive Summary

Five core end-to-end operational workflows were executed against the live application runtime. Every workflow completed with HTTP 200/201 status codes, preserving relational integrity across all database tables.

The test results prove that SACHETSAARTHI is not a UI mockup or static prototype:
- Dialogues are grounded in verified emergency knowledge.
- High-risk or localized inquiries escalate into formal human-support tickets.
- Rescue cases progress through an Incident Command System lifecycle with real dispatch telemetry and PII masking.
- Spatial evaluations determine flood polygon intersections, closed corridors, and shelter recommendations.
- Low-connectivity offline sync guarantees idempotency and prevents duplicate case dispatch.
- Voice synthesis generates genuine uncompressed audio (`audio/wav`).

---

## 2. Workflow 1: Citizen AI Assistance & Human Support Escalation

### Step 1.1: Citizen Dialogue Session Creation
- **Endpoint:** `POST /api/v1/conversations`
- **Request Payload:** `{"preferredLanguage": "hi"}`
- **Response Status:** `201 CREATED`
- **Response Payload:**
  ```json
  {
    "conversationId": "8449d199-d930-4536-b4f6-c2e0b2cbde51",
    "sessionToken": "52aacdd1b5b04b2c7ab6d1b51ee32c3c04520ef0f02a4954ce09486d3075faad",
    "status": "ACTIVE",
    "preferredLanguage": "hi",
    "linkedAlertId": null,
    "createdAt": "2026-11-10T07:18:51.000371800Z",
    "expiresAt": "2026-11-10T09:18:51.000371800Z"
  }
  ```

### Step 1.2: Citizen Message & Grounded AI Answer
- **Endpoint:** `POST /api/v1/conversations/8449d199-d930-4536-b4f6-c2e0b2cbde51/messages`
- **Headers:** `X-Conversation-Token: 52aacdd1b5b04b2c7ab6d1b51ee32c3c04520ef0f02a4954ce09486d3075faad`
- **Request Payload:**
  ```json
  {
    "message": "दरभंगा में बाढ़ की स्थिति क्या है और मुझे सुरक्षित स्थान पर कैसे पहुंचना चाहिए?",
    "preferredLanguage": "hi"
  }
  ```
- **Response Status:** `200 OK`
- **Verification Evidence:**
  - AI engine cited verified NDMA standard operating procedure: `"NDMA Official SOP: CARD-FLOOD-WATER-SAFETY-03"`.
  - Returned actionable four-step safety directives in Hindi.
  - Included statutory escalation contact: `"112 / 108"`.

### Step 1.3: Operator Investigation Note Added to Support Ticket
- **Endpoint:** `POST /api/v1/tickets/cccccccc-cccc-cccc-cccc-cccccccc0002/notes`
- **Request Payload:**
  ```json
  {
    "operatorName": "Sri Rajesh Varma (EOC Operator)",
    "noteText": "सत्यापित: कुशेश्वरस्थान उच्च विद्यालय शिविर में 2000 लीटर पेयजल टैंकर एवं क्लोरीन टैबलेट उपलब्ध कराए गए हैं।"
  }
  ```
- **Response Status:** `201 CREATED`

### Step 1.4: Operator Drafts Verified Response
- **Endpoint:** `POST /api/v1/tickets/cccccccc-cccc-cccc-cccc-cccccccc0002/draft-response`
- **Request Payload:**
  ```json
  {
    "operatorName": "Sri Rajesh Varma (EOC Operator)",
    "responseText": "कुशेश्वरस्थान हाई स्कूल रिलीफ कैंप पूरी तरह चालू है। वहां स्वच्छ पेयजल, भोजन एवं प्राथमिक स्वास्थ्य किट उपलब्ध हैं।",
    "verificationSource": "Darbhanga District EOC Field Verification Log",
    "validUntil": "2026-11-11T07:18:51.240Z"
  }
  ```
- **Response Status:** `200 OK` (`status: "RESPONSE_DRAFTED"`)

### Step 1.5: Incident Command Supervisor Verification
- **Endpoint:** `POST /api/v1/tickets/cccccccc-cccc-cccc-cccc-cccccccc0002/verify`
- **Request Payload:** `{"approverName": "Dr. A. K. Sharma (Operations Section Chief)"}`
- **Response Status:** `200 OK` (`status: "VERIFIED"`)

### Step 1.6: Dispatch Verified Answer to Citizen
- **Endpoint:** `POST /api/v1/tickets/cccccccc-cccc-cccc-cccc-cccccccc0002/send`
- **Request Payload:** `{"actorName": "DISTRICT_EOC_COMMUNICATIONS"}`
- **Response Status:** `200 OK` (`status: "SENT_TO_CITIZEN"`, `sentToCitizenAt: "2026-11-10T07:18:51.292422200Z"`)

---

## 3. Workflow 2: Citizen Distress Case to Operations & Outcome

### Step 2.1: Citizen Reports Distress
- **Endpoint:** `POST /api/v1/cases/distress`
- **Request Payload:**
  ```json
  {
    "citizenName": "राजीव कुमार",
    "citizenPhone": "+91-9876543210",
    "latitude": 26.1480,
    "longitude": 85.8950,
    "locationDescription": "महिना मजार के पास, वार्ड 14, पानी छत तक पहुंच गया है",
    "landmark": "दरभंगा मजार चौक",
    "adminArea": "Darbhanga Urban",
    "affectedPeopleCount": 4,
    "vulnerablePeopleDetails": "2 बुजुर्ग और 1 बीमार बच्चा, इंसुलिन की तत्काल आवश्यकता",
    "situationDescription": "जलस्तर तेजी से बढ़ रहा है। सड़क संपर्क टूट गया है। नाव की जरूरत है।"
  }
  ```
- **Response Status:** `201 CREATED`
- **Assigned Case Number:** `CASE-131322`
- **Triage Priority:** `CRITICAL` (Auto-computed based on vulnerable people and medical emergency)
- **PII Masking:** `citizenPhoneMasked: "+91-9XXXXX210"`

### Step 2.2: Operations Acknowledges & Assigns Team
- **Endpoint:** `PUT /api/v1/cases/21b046b2-fc5e-418d-82e4-a9ef9aefb41f/status` -> `200 OK` (`ACKNOWLEDGED`)
- **Endpoint:** `POST /api/v1/cases/21b046b2-fc5e-418d-82e4-a9ef9aefb41f/assign` -> `200 OK` (`ASSIGNED`)
  - Team: `SDRF Team Bravo-2`, Lead: `Inspector Rajesh Singh`

### Step 2.3: Operational Field Dispatch Telemetry
- **Endpoint:** `POST /api/v1/cases/21b046b2-fc5e-418d-82e4-a9ef9aefb41f/dispatch`
- **Payload:**
  ```json
  {
    "incidentId": "22222222-2222-2222-2222-222222222201",
    "teamName": "SDRF Team Bravo-2",
    "leadOfficerName": "Inspector Rajesh Singh",
    "contactPhone": "+91-9876500002",
    "equipmentDeployed": "Motorized Inflatable Boat + 4 Life Jackets + Medical Trauma Kit",
    "authorizedBy": "OPERATIONS_SECTION_CHIEF",
    "notes": "Dispatched from Laheriasarai Staging Depot towards Mahina Mazar, Ward 14"
  }
  ```
- **Response Status:** `201 CREATED`
- **Telemetry ID:** `9cb1e184-3ad0-40ce-9001-b3ab8445c851`
- **Timestamp:** `2026-11-10T07:18:51.411884900Z`

### Step 2.4: On-Scene Arrival & Case Resolution
- **Endpoint:** `POST /api/v1/cases/21b046b2-fc5e-418d-82e4-a9ef9aefb41f/arrival` -> `200 OK` (`ARRIVED`)
- **Endpoint:** `POST /api/v1/cases/21b046b2-fc5e-418d-82e4-a9ef9aefb41f/resolve` -> `200 OK` (`RESOLVED`)
  - Outcome: `All 4 individuals safely rescued and transferred to Darbhanga Medical College Camp.`

### Step 2.5: Citizen Outcome & Quality Recording
- **Endpoint:** `POST /api/v1/outcomes`
- **Payload:**
  ```json
  {
    "caseId": "21b046b2-fc5e-418d-82e4-a9ef9aefb41f",
    "incidentId": "22222222-2222-2222-2222-222222222201",
    "assistanceReceived": true,
    "rating": 5,
    "useful": true,
    "understandable": true,
    "feedback": "एसडीआरएफ टीम ने समय पर आकर हमारी जान बचाई। डॉक्टर ने बच्चे को तुरंत इंसुलिन भी दिया।",
    "recordedBy": "CITIZEN"
  }
  ```
- **Response Status:** `201 CREATED`

---

## 4. Workflow 3: GIS Spatial Safety & Shelter Evaluation

### Step 3.1: Hazard Zone Evaluation & Corridor Routing
- **Endpoint:** `GET /api/v1/gis/evaluate-safety?lat=26.0050&lon=86.2020`
- **Response Status:** `200 OK`
- **Verified Spatial Output:**
  ```json
  {
    "insideHazardZone": true,
    "hazardDetails": "DANGER: You are inside active hazard zone 'Mahisoth-Hirni Embankment Inundation Zone' (Severity: EXTREME, water depth approx 140cm. EVACUATION ORDERED BY ADMINISTRATION.",
    "recommendedShelter": {
      "shelterCode": "SHELTER-DBG-01",
      "name": "Kusheshwar Asthan High School Relief Camp",
      "designatedCapacity": 600,
      "currentOccupancy": 280,
      "availableCapacity": 320,
      "status": "ACTIVE"
    },
    "openCorridors": [
      {
        "routeName": "SH-56 Kusheshwar Asthan to Biraul Link",
        "status": "OPEN",
        "roadCondition": "Dry, elevated asphalt highway",
        "safeForFourWheelers": true
      }
    ],
    "blockedCorridors": [
      {
        "routeName": "Mahisoth Rural Road (Kusheshwar Asthan East)",
        "status": "FLOODED",
        "waterDepthCm": 90,
        "safeForFourWheelers": false,
        "safeForPedestrians": false,
        "notes": "DO NOT ATTEMPT TO CROSS BY VEHICLE OR ON FOOT. Water velocity is 2.5 m/s. Only NDRF boats operational."
      }
    ]
  }
  ```

### Step 3.2: Nearby Shelter Distance & Capacity Query
- **Endpoint:** `GET /api/v1/shelters/nearby?lat=26.0142&lon=86.1895&radiusKm=20`
- **Response Status:** `200 OK`
- **Results:**
  1. `Kusheshwar Asthan High School Relief Camp`: Capacity 600, Occupancy 280, Available 320 (46.7% full).
  2. `PWD High Ground Inspection Bungalow Camp`: Capacity 300, Occupancy 45, Available 255 (15.0% full).
  3. `Biraul Community Multipurpose Shelter`: Capacity 800, Occupancy 740, Available 60 (92.5% full, `NEAR_CAPACITY`).

---

## 5. Workflow 4: Offline Synchronization & Idempotency Enforcement

### Step 4.1: Initial Synchronization Batch
- **Endpoint:** `POST /api/v1/sync/distress`
- **Payload:**
  ```json
  {
    "clientDeviceId": "PWA-DEVICE-DARBHANGA-09",
    "idempotencyKey": "SYNC-TEST-1794295131545",
    "clientCreatedAt": "2026-11-10T07:18:51.545Z",
    "citizenName": "अमित ठाकुर (ऑफलाइन रिपोर्ट)",
    "citizenPhone": "+91-9811223344",
    "latitude": 26.1600,
    "longitude": 85.9100,
    "locationDescription": "बहेड़ी ब्लॉक, बाढ़ के पानी से घिरा प्राथमिक विद्यालय",
    "affectedPeopleCount": 6,
    "situationDescription": "बाढ़ के कारण संपर्क कटा हुआ है। पीने के पानी के पैकेट और ओआरएस चाहिए।"
  }
  ```
- **Response Status:** `200 OK`
- **Server Response:**
  ```json
  {
    "status": "ACKNOWLEDGED",
    "serverAssignedId": "8ddb0a5c-dfab-4ed1-bf80-7bf3cf566b64",
    "idempotencyKey": "SYNC-TEST-1794295131545",
    "message": "Successfully synchronized distress case CASE-131556"
  }
  ```

### Step 4.2: Duplicate Sync Transmission (Network Retry Simulation)
- **Endpoint:** `POST /api/v1/sync/distress`
- **Payload:** Exact identical payload with same `idempotencyKey: "SYNC-TEST-1794295131545"`
- **Response Status:** `200 OK`
- **Server Response:**
  ```json
  {
    "status": "ACKNOWLEDGED",
    "serverAssignedId": "8ddb0a5c-dfab-4ed1-bf80-7bf3cf566b64",
    "idempotencyKey": "SYNC-TEST-1794295131545",
    "message": "Duplicate request recognized. Previously synced on 2026-11-10T07:18:51.561017Z"
  }
  ```
- **Integrity Guarantee:** Zero duplicate cases created in the database.

---

## 6. Workflow 5: Voice Pipeline Verification

### Step 5.1: Speech Synthesis Output
- **Endpoint:** `POST /api/v1/voice/speak`
- **Request Payload:**
  ```json
  {
    "text": "सावधान। बाढ़ का पानी बढ़ रहा है। कृपया नजदीकी राहत शिविर में जाएं।",
    "language": "hi"
  }
  ```
- **Response Status:** `200 OK`
- **Content-Type:** `audio/wav`
- **Binary Payload Size:** `166,444 bytes` (Standard 16kHz mono WAV format)
- **Audio Verification:** Audio header verified, valid PCM waveform delivered.

---

## 7. Automated Test Execution Evidence Summary

| Test Category | Suite / Execution Path | Tests Run | Passed | Failed | Errors | Skipped | Status |
|---|---|---|---|---|---|---|---|
| **Backend Unit & Integration** | `mvnw.cmd -pl app test` | 274 | 274 | 0 | 0 | 0 | **PASSED** |
| **Real PostgreSQL & PostGIS IT** | `*IT` (`PostgisGeoServiceIT`, `PostgresMigrationIT`, `PostgresPersistenceIT`, `CapLifecycleIT`, `KnowledgePipelineIT`, `PostgresConcurrencyIT`) | 36 | 36 | 0 | 0 | 0 | **PASSED** |
| **Frontend Component & Routing** | `npm test` (Vitest) in `frontend/` | 29 | 29 | 0 | 0 | 0 | **PASSED** |
| **Frontend Production Build** | `tsc && vite build` in `frontend/` | 1 | 1 | 0 | 0 | 0 | **PASSED** |
| **Python Voice Gateway** | `pytest` in `voice-service/` | 13 | 13 | 0 | 0 | 0 | **PASSED** |
| **Live End-to-End Workflows** | `test_e2e_workflows.mjs` against `localhost:8080` | 5 | 5 | 0 | 0 | 0 | **PASSED** |
| **TOTAL** | — | **358** | **358** | **0** | **0** | **0** | **100% OPERATIONAL** |
