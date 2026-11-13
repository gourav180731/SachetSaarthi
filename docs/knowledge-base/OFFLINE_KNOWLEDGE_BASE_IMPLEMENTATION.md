# SachetSaarthi Verified Offline Emergency Knowledge Base — Architectural Specification

**Version:** 2026.11-rc1  
**Status:** IMPLEMENTED & TESTED  
**Alignment:** NDMA, NIDM, IMD, CWC, MHA ERSS 112 Standard Operating Procedures  

---

## 1. Executive Summary & Design Principles

In catastrophic disasters, power grids fail, cellular towers collapse, and cloud dependencies become single points of catastrophic failure. **SachetSaarthi** incorporates a sovereign, fully self-contained **Verified Offline Emergency Knowledge Base** directly inside the Spring Boot core runtime.

### Core Architectural Invariants:
1. **Spring Boot Single Authority**: The Spring Boot backend (`ConversationService`) is the single authority for conversation state, intent classification, safety evaluation, knowledge retrieval, and source provenance. The Python Voice Gateway (`voice-service`) acts purely as a real-time speech interface (Whisper ASR, Silero VAD, Piper/eSpeak TTS) and forwards recognized text turns to Spring Boot via `POST /api/v1/conversations/{id}/messages`.
2. **Zero Hallucination / Zero Fabrication**: The system distinguishes strictly between static preparedness/survival instructions and dynamic live situational data. Dynamic queries regarding road closures, active flood gauge heights, hospital beds, or shelter vacancies are never invented while offline; they deterministically trigger mandatory abstention disclosures with direct escalation to national emergency helplines (`112`).
3. **Five-Tier Layered Retrieval Hierarchy**:
   - **Layer 1: Curated Deterministic Answer Cards** — Direct variant and canonical question matching (O(1) / high token overlap), zero network or vector dependencies.
   - **Layer 2: Lexical Retrieval with Multilingual Synonym & ASR Error Tolerance** — Token scoring with multilingual glossary expansion (`glossary.json`) across English, Hindi, and Maithili.
   - **Layer 3: Local Semantic Retrieval** — H2/PostgreSQL token search and local embeddings (optional enhancement, never a hard blocker).
   - **Layer 4: Sovereign Local Generative Synthesis (Ollama)** — When Ollama is available, synthesizes responses strictly grounded in approved offline chunks. If unavailable or timing out, gracefully serves curated cards directly with zero user disruption.
   - **Layer 5: Safe Abstention & Universal Escalation** — Universal public safety advice, limitations disclosure, and verified emergency helplines.

---

## 2. Component Architecture

```
+-----------------------------------------------------------------------------------+
|                              SachetSaarthi Client                                 |
|               (Web / PWA / Android WebView / Mobile Audio Stream)                 |
+------------------------------------------+----------------------------------------+
                                           |
                    +----------------------+----------------------+
                    | Spoken Voice Audio                          | Text JSON
                    v                                             v
+---------------------------------------+       +-----------------------------------+
|      Python Voice Gateway (8000)      |       |     Spring Boot Backend (8080)    |
|   - Whisper ASR (hi, mai, en)         | ----> |     ConversationController        |
|   - Silero VAD (barge-in interruption)| HTTP  |               |                   |
|   - Piper / eSpeak-ng TTS             |       |               v                   |
+---------------------------------------+       |      ConversationService          |
                                                |  (Single Decision Authority)      |
                                                +-----------------+-----------------+
                                                                  |
         +--------------------------------------------------------+---------------------------------------+
         |                                                        |                                       |
         v                                                        v                                       v
+-------------------------------+              +-------------------------------------+         +---------------------+
|   OfflineKnowledgeService     |              |       EmergencySafetyEngine         |         |     Ollama LLM      |
|  - 20 NDMA Verified Cards     |              |  - 8 Deterministic Safety Rules     |         |    (qwen2.5:3b)     |
|  - Multilingual Glossary Index|              |  - Fabrication & Injection Defense  |         |  (Optional Layer 4) |
|  - Live-Fact Abstention Filter|              |  - ERSS 112 Escalation Attacher     |         +---------------------+
+-------------------------------+              +-------------------------------------+
```

---

## 3. Curated Answer Card Taxonomy (20 Master Cards)

| Card ID | Hazard Category | Phase | Focus / Topic | Helplines |
| :--- | :--- | :--- | :--- | :--- |
| `CARD-FLOOD-DURING-01` | FLOOD | DURING | Floodwater entering house / upper floor evacuation | 112 |
| `CARD-FLOOD-VEHICLE-02` | FLOOD | DURING | Walking or driving through water / Turn Around Don't Drown | 112 |
| `CARD-FLOOD-WATER-SAFETY-03` | FLOOD | AFTER | Boiling and disinfecting contaminated water | 112 / 1075 |
| `CARD-EARTHQUAKE-INDOORS-01` | EARTHQUAKE | DURING | Drop, Cover, and Hold On indoors | 112 |
| `CARD-EARTHQUAKE-AFTER-02` | EARTHQUAKE | AFTER | Aftershocks, stair evacuation, no elevators or matches | 112 / 101 |
| `CARD-CYCLONE-WARNING-01` | CYCLONE | PREPARE | Boarding windows, go-bag, pucca shelter movement | 112 / 1070 |
| `CARD-CYCLONE-EYE-02` | CYCLONE | DURING | Eye of cyclone deceptive lull and wind reversal | 112 |
| `CARD-LIGHTNING-OUTDOORS-01` | LIGHTNING | DURING | Thunder outside, 30-30 rule, crouch, avoid trees | 112 |
| `CARD-HEATWAVE-SAFETY-01` | HEATWAVE | DURING | Hydration, ORS, heatstroke red flags, cool resting | 108 / 112 |
| `CARD-LANDSLIDE-WARNING-01` | LANDSLIDE | DURING | Hill slope cracks, boulder rumbling, lateral evacuation | 112 / 1070 |
| `CARD-FIRE-SMOKE-01` | FIRE | DURING | Building fire, crawl low under smoke, stairs only | 101 / 112 |
| `CARD-FIRE-LPG-LEAK-02` | FIRE | DURING | Domestic LPG gas smell, no electrical switches, ventilate | 1906 / 101 |
| `CARD-TSUNAMI-COAST-01` | TSUNAMI | DURING | Coastal sea recession, immediate inland/uphill sprint | 112 / 1070 |
| `CARD-CHEMICAL-SPILL-01` | CHEMICAL_SPILL | DURING | Industrial toxic gas leak, crosswind/upwind evacuation | 112 / 108 |
| `CARD-EMERGENCY-BASICS-112-01` | CROSS_CUTTING | GENERAL | National Emergency Number 112 unified helpline | 112 |
| `CARD-PANIC-PSYCH-01` | CROSS_CUTTING | SPECIAL | Psychological first aid, 5-4-3-2-1 grounding, breathing | 112 / 14416 |
| `CARD-SPECIAL-ACCESSIBILITY-01`| CROSS_CUTTING | SPECIAL | Evacuating elderly, children, and persons with disabilities | 112 |
| `CARD-PREPAREDNESS-KIT-01` | CROSS_CUTTING | PREPARE | Emergency Go-Bag checklist (water, torch, medicine, docs)| 112 |
| `CARD-MISSING-FAMILY-01` | CROSS_CUTTING | AFTER | Separated family members, emergency tracing protocols | 112 / 1098 |
| `CARD-OFFLINE-LIVE-FACT-01` | CROSS_CUTTING | SPECIAL | Mandatory abstention for live road/shelter/river data | 112 / 1070 |

---

## 4. Multi-Turn Response Format (Section 14 Compliant)

Every response delivered by `ConversationService.sendMessage()` includes full provenance and offline mode tracking:

```json
{
  "conversationId": "c942d40e-9432-41c3-a067-a24a714986d4",
  "messageId": "328f8397-dfab-4327-88f1-1d6bc05e4540",
  "sequenceNumber": 2,
  "answer": "1. Immediate Evacuation: Move to an upper floor or elevated safe ground...",
  "language": "en",
  "intent": "FLOOD_GUIDANCE",
  "groundingStatus": "ANSWERED",
  "alertContext": null,
  "sources": [
    {
      "sourceId": "CARD-FLOOD-DURING-01",
      "title": "NDMA Official SOP: CARD-FLOOD-DURING-01",
      "versionId": "2026.11-rc1",
      "page": 4,
      "section": "Flood Inundation Safety",
      "sourceType": "offline_knowledge_base",
      "validityStatus": "APPROVED"
    }
  ],
  "limitations": [],
  "conversationStatus": "ACTIVE",
  "createdAt": "2026-11-06T07:47:14.892Z",
  "mode": "OFFLINE_KB",
  "confidence": "HIGH",
  "liveDataAvailable": false,
  "disclosure": "Offline Emergency Knowledge Base Active (Saved NDMA Guidelines) • Live warnings unavailable",
  "steps": [
    "Move to upper floor or higher ground immediately",
    "Turn off main electricity breaker and gas valve",
    "Do not walk or drive through moving water",
    "Call 112 if trapped and water is rising"
  ],
  "escalation": {
    "required": true,
    "trigger": "Entrapment, rapidly rising water, or medical distress",
    "contact": "112",
    "authority": "National Emergency Response Support System (ERSS)"
  },
  "knowledgeVersion": "2026.11-rc1",
  "reviewedAt": "2026-11-06"
}
```
