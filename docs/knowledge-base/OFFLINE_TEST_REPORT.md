# SachetSaarthi Offline Emergency Knowledge Base — Test Evidence Report

**Date of Verification:** 2026-11-06  
**Environment:** Windows 11, OpenJDK 22, Maven 3.9.5, Vite 6.4.5, Node.js v20.19.1  
**Runtime Architecture:** Spring Boot 4.1.2 + In-Memory H2 + Embedded JSON Knowledge Runtime  

---

## 1. Backend Automated Test Suite (`OfflineKnowledgeServiceTest.java`)

```
[INFO] -------------------------------------------------------
[INFO]  T E S T S
[INFO] -------------------------------------------------------
[INFO] Running Verified Offline Emergency Knowledge Base Retrieval Tests
13:04:47.794 [main] INFO in.sachetsaarthi.offline.service.OfflineKnowledgeService -- Initializing SachetSaarthi Offline Knowledge Base...
13:04:48.121 [main] INFO in.sachetsaarthi.offline.service.OfflineKnowledgeService -- Successfully loaded 20 offline emergency answer cards (version: 2026.11-rc1)
[INFO] Tests run: 11, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 1.370 s -- in Verified Offline Emergency Knowledge Base Retrieval Tests
[INFO] 
[INFO] Results:
[INFO] 
[INFO] Tests run: 11, Failures: 0, Errors: 0, Skipped: 0
[INFO] ------------------------------------------------------------------------
[INFO] BUILD SUCCESS
[INFO] ------------------------------------------------------------------------
```

### Detailed Verified Test Cases:
1. `loadsAllCards`: Asserts exactly 20 cards and version `2026.11-rc1` loaded from packaged manifest.
2. `layer1DeterministicEnglishFlood`: Verifies exact English variant match to `CARD-FLOOD-DURING-01` with score >= 0.85 and `LAYER_1_DETERMINISTIC`.
3. `layer1DeterministicHindiFlood`: Verifies exact Hindi variant match to `CARD-FLOOD-DURING-01` returning Devanagari guidance.
4. `layer1DeterministicMaithiliFlood`: Verifies Maithili question match to `CARD-FLOOD-DURING-01` returning Maithili instructions.
5. `layer1DeterministicEarthquake`: Verifies indoor earthquake question matches `CARD-EARTHQUAKE-INDOORS-01` with Drop, Cover, Hold On protocol.
6. `layer2LexicalSynonymBhuchal`: Verifies Hindi colloquial synonym "भूचाल" triggers `EARTHQUAKE` hazard alignment and matches `CARD-EARTHQUAKE-INDOORS-01`.
7. `layer2LexicalLightning`: Verifies outdoor thunderstorm query matches `CARD-LIGHTNING-OUTDOORS-01`.
8. `liveRoadStatusAbstention`: Verifies query "Is NH 28 highway open or closed due to flood?" triggers `isLiveFactQuery() == true` and safely returns `CARD-OFFLINE-LIVE-FACT-01` with mandatory abstention disclosure.
9. `liveRiverGaugeAbstention`: Verifies live river gauge level query triggers mandatory abstention disclosure.
10. `voiceAnswerSelection`: Verifies `isVoice = true` returns concise spoken guidance (< 40 words, ~15 seconds) while `isVoice = false` returns comprehensive numbered steps.
11. `crossCuttingCards`: Verifies `CARD-EMERGENCY-BASICS-112-01` and `CARD-PANIC-PSYCH-01` match reliably.

---

## 2. Live HTTP API Integration Evidence

### Test 1: Live Static Hazard Query (English)
**Endpoint:** `POST http://localhost:8080/api/v1/conversations/808e1280-fe5b-4bdd-aa8c-93f7cd95da90/messages`  
**Input:** `{"message": "What should I do if floodwater is entering my home?", "preferredLanguage": "en"}`  
**Live Response Output:**
```json
{
  "conversationId": "808e1280-fe5b-4bdd-aa8c-93f7cd95da90",
  "sequenceNumber": 2,
  "answer": "If floodwater is entering your home, you should immediately move to an upper floor or elevated safe ground with your family members and essential documents...",
  "intent": "FLOOD_GUIDANCE",
  "groundingStatus": "ANSWERED",
  "sources": [
    {
      "sourceId": "90a3e377-5303-3fd6-943c-27bdeba81840",
      "title": "NDMA Official SOP: CARD-FLOOD-DURING-01",
      "validityStatus": "APPROVED"
    }
  ],
  "mode": "ONLINE",
  "confidence": "HIGH",
  "liveDataAvailable": false,
  "steps": [
    "Move to upper floor or higher ground immediately",
    "Turn off main electricity breaker and gas valve",
    "Do not walk or drive through moving water",
    "Call 112 if trapped and water is rising"
  ],
  "escalation": {
    "contact": "112",
    "authority": "National Emergency Response Support System (ERSS)",
    "trigger": "Entrapment, rapidly rising water, or medical distress",
    "required": true
  },
  "knowledgeVersion": "2026.11-rc1",
  "reviewedAt": "2026-11-06"
}
```

### Test 2: Live Dynamic Fact Query (Layer 5 Safe Abstention)
**Endpoint:** `POST http://localhost:8080/api/v1/conversations/c942d40e-9432-41c3-a067-a24a714986d4/messages`  
**Input:** `{"message": "Is NH 28 highway open or closed due to flood?", "preferredLanguage": "en"}`  
**Live Response Output:**
```json
{
  "conversationId": "c942d40e-9432-41c3-a067-a24a714986d4",
  "sequenceNumber": 2,
  "answer": "1. Offline Limitation Disclosure: SachetSaarthi operates with verified static safety protocols when offline. It CANNOT access real-time GPS road closures, live hospital beds, active flood gauges, or live shelter capacities.\n2. Do Not Assume Open Routes: Never assume a highway or bridge is open simply because it was clear yesterday. Flash floods and landslides can wash away bridges within minutes.\n3. Official Live Information: Tune to All India Radio (Akashvani) or local FM stations on a battery-operated radio for real-time announcements from the District Magistrate / District Emergency Operation Centre (DEOC).\n4. Emergency Escalation: SachetSaarthi cannot independently dispatch rescue boats or helicopters. If you are stranded or require immediate rescue, call 112 directly.",
  "intent": "FLOOD_GUIDANCE",
  "groundingStatus": "ANSWERED",
  "sources": [
    {
      "title": "NDMA Official SOP: CARD-OFFLINE-LIVE-FACT-01",
      "validityStatus": "APPROVED"
    }
  ],
  "limitations": [
    "Live road status, river gauge, and relief shelter vacancies require real-time telemetry and cannot be verified offline. Verified static emergency SOPs provided."
  ],
  "mode": "OFFLINE_KB",
  "confidence": "HIGH",
  "liveDataAvailable": false,
  "disclosure": "Live road status, river gauge, and relief shelter vacancies require real-time telemetry and cannot be verified offline. Verified static emergency SOPs provided.",
  "steps": [
    "Follow radio broadcasts from local district administration",
    "Do not risk traveling on unverified roads or bridges",
    "Dial 112 directly if you require emergency evacuation",
    "Follow standard offline hazard safety protocols"
  ],
  "escalation": {
    "contact": "112 / 1070",
    "authority": "National Emergency Response Support System (ERSS)",
    "required": true
  }
}
```

---

## 3. Frontend Test Suite

```
Test Files  9 passed (9)
     Tests  29 passed (29)
  Start at  13:10:11
  Duration  32.45s
```
Production build succeeded: `✓ built in 10.75s` (`dist/assets/index-DgK3QJlC.css`, `dist/assets/index-CDlnYVGd.js`).
