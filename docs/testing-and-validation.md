# Testing and Validation Guide

## 1. Automated Test Suites

The project maintains comprehensive automated test suites across Backend, Frontend, and Voice Gateway components.

### 1.1 Backend Unit & Integration Tests (JUnit 5 + Mockito)
- **Execution Command:**
  ```cmd
  cd backend
  mvnw.cmd test -Dmaven.compiler.release=22
  ```
- **Coverage Areas:**
  - `CapXmlParserTest`: Verified parsing of OASIS CAP 1.2 XML emergency feeds.
  - `SecureXmlParserTest`: Defense against XML External Entity (XXE) and billion-laughs attacks.
  - `GeoCoordinateValidatorTest`: Geographic boundary validation across Indian coordinates.
  - `EmergencyRiskClassifierTest`: Automated risk categorization (Floods, Cyclones, Earthquakes).
  - `EmergencySafetyEngineTest`: 11 deterministic safety rules, dangerous advice rejection, deterministic Hindi fallback.
  - `IrsServiceTest`: Incident creation, IRT activation, official designation vs application mapping.
  - `RescueCaseAndTicketTest`: Priority heuristic, state transitions, dispatch accountability, offline sync deduplication.
  - `ShelterAndRouteServiceTest`: Occupancy capacity caps, FULL status transitions, atomic resource reservations.
  - `TextSanitizerForSpeechTest`: TTS phonetic sanitization and privacy masking.

### 1.2 Frontend Tests (Vitest + React Testing Library)
- **Execution Command:**
  ```cmd
  cd frontend
  npm test -- --run
  ```
- **Coverage Areas:**
  - 9 test files, 29 passing tests covering `NavigationAndPages`, `AudioWaveform`, `AlertBanner`, `VoicePage`, `alertService`, `conversationService`, `adminService`, and `voiceWebSocket`.

### 1.3 Voice Gateway Tests (pytest)
- **Execution Command:**
  ```cmd
  cd voice-service
  pytest tests/test_language_registry.py tests/test_audio_normalizer.py tests/test_turn_interruption.py
  ```
- **Coverage Areas:**
  - Language code normalization (`hi`, `mai`, `en`).
  - Audio waveform normalization (16kHz mono PCM).
  - Barge-in turn interruption detection.

---

## 2. End-to-End Verification Scenarios

| Scenario | Workflow Tested | Expected Outcome |
|---|---|---|
| **Scenario A** | Citizen asks verified flood guidance | Outcome A: Safe grounded answer with approved citations |
| **Scenario B** | Citizen asks about unverified road condition | Outcome B: Safe interim advice + automated Support Ticket |
| **Scenario C** | Trapped citizen reports water rising | Outcome C: Immediate 112 directive + CRITICAL rescue case |
| **Scenario D** | Human operator investigates ticket | Drafts verified response with source; approved and delivered to citizen |
| **Scenario E** | Operations Chief dispatches team | Assigns NDRF team; records boat/equipment in dispatch accountability |
| **Scenario F** | Field team reaches citizen | Status updated to ARRIVED ──► ASSISTANCE_PROVIDED ──► RESOLVED |
| **Scenario G** | Citizen confirms assistance | Submits 5-star rating; operational metrics live funnel updates |
| **Scenario H** | Offline distress submission | Queued in IndexedDB with idempotency key; synced upon reconnection |
