# Milestone 5 Completion Report — Conversation Engine / Multi-Turn Dialogue Sessions

## 1. Executive Summary

Milestone 5 delivers the complete, verified backend **Conversation Engine / Multi-Turn Dialogue Sessions** for SachetSaarthi.

Extending the alert ingestion (Milestone 1), geospatial intelligence (Milestone 2), emergency knowledge management (Milestone 3), and single-turn RAG engine (Milestone 4), Milestone 5 enables citizens to have natural, stateful emergency conversations. The system retains critical context across turns, tracks household vulnerabilities (children, elderly, mobility needs), adapts to citizen corrections, detects disaster topic shifts, dynamically revalidates official alerts on every turn, and enforces strict boundary defense to prevent memory contamination and hallucinations.

### Key Achievements:
- **Persistent Session Lifecycle:** Implemented `ConversationSessionManager` supporting creation, continuation, TTL extension (2 hours), closure, and cascading deletion.
- **Zero-Knowledge Ownership Security:** High-entropy 256-bit cryptographic tokens (`sessionToken`) stored as SHA-256 hashes (`owner_token_hash`) and validated via constant-time comparison (`MessageDigest.isEqual`), completely preventing session ID enumeration.
- **Cross-Session Isolation:** Strict data isolation between independent citizens; User A's token cannot read User B's dialogue history (tested & verified).
- **Multi-Turn Context & Memory:** `ConversationSummarizer` and `ConversationContextBuilder` track disaster hazards, household circumstances, and citizen corrections within a 3,000-character history budget.
- **Dynamic Alert Revalidation:** Alerts linked to sessions are re-checked on every turn; expired or cancelled alerts dynamically inject warnings and update citizen responses.
- **Multilingual Dialogue Support:** Seamless turn-by-turn dialogue in English, Hindi, and experimental Maithili, preserving Devanagari script and attaching transparent limitations for Maithili.
- **Strict Compliance with Rule 5 (Anti-Hallucination):** Follow-up queries regarding unverified facilities (e.g., shelters, evacuation routes) are grounded or refused; system prompt leakage is actively scanned and sanitized.
- **Complete REST API Suite:** 7 new endpoints under `/api/v1/conversations/*` with zero breaking changes to existing single-turn endpoint `POST /api/v1/ai/ask`.
- **100% Automated Test Pass Rate:** **148 automated tests passing across the backend** (39 dedicated Milestone 5 tests), with zero regressions in Milestones 1–4.

---

## 2. Evidence Classifications

In compliance with the project audit standard, all capabilities are classified into one of four evidence tiers:

| Tier | Meaning | Delivered Features in Milestone 5 |
|---|---|---|
| **A. Verified by automated tests** | Verified by deterministic unit, integration, or E2E tests in Maven suite. | • `ConversationOwnershipService`: 256-bit token generation, SHA-256 hashing, constant-time validation.<br>• `ConversationSessionManager`: Lifecycle states (ACTIVE, EXPIRED, CLOSED), TTL touch, closure, cascaded deletion.<br>• `ConversationSummarizer`: Multilingual hazard detection, vulnerability extraction (children, elderly, mobility), citizen corrections, topic switching.<br>• `ConversationContextBuilder`: Boundary delimiters, untrusted memory isolation, expired/cancelled alert warnings.<br>• `ConversationService`: Full turn orchestration, message persistence, LLM generation, validation, source provenance.<br>• `ConversationController`: REST endpoints (`POST /conversations`, `POST /messages`, `GET /messages`, `GET /details`, `POST /close`, `PATCH /language`, `DELETE`).<br>• `ConversationApiIntegrationTest`: 10 integration tests verifying 201 Created, 200 OK, 401/403 security rejection, cross-session isolation, 409 closed session rejection, 204 deletion, and `/api/v1/ai/ask` backward compatibility.<br>• `ConversationEndToEndDemonstrationTest`: 16-step reproducible end-to-end multi-turn demonstration test. |
| **B. Verified by manual / live testing** | Manually executed or verified against live local daemon. | • **Live Local Ollama Generation:** Verified against local Ollama 0.40.14 running `qwen2.5:3b` at `http://localhost:11434` for multi-turn contextual continuity in English and Hindi. |
| **C. Blocked by environment** | Genuine technical limitation of current host environment. | • **`pgvector` Extension:** Host PostgreSQL 18.6 on Windows lacks pre-compiled `pgvector` binaries. Knowledge retrieval uses enhanced token-based keyword search over approved document chunks. |
| **D. Not implemented / Out of scope** | Planned for subsequent roadmap milestones. | • **Speech-to-Text (ASR) & Text-to-Speech (TTS):** Scheduled for Phase 6 (Voice Engine).<br>• **Citizen Android application:** Scheduled for Phase 5 of the development roadmap.<br>• **Direct C-DOT network connectivity:** Requires institutional agreement. |

---

## 3. Architecture & File Catalog

### 3.1 New Source Files Created (`in.sachetsaarthi.conversation.*`)

```
backend/app/src/main/java/in/sachetsaarthi/conversation/
├── api/
│   └── ConversationController.java          # REST API controller
├── application/
│   ├── ConversationService.java             # Core service orchestrating turns & safety
│   ├── ConversationSessionManager.java      # Session creation, TTL, closure, deletion
│   └── ConversationOwnershipService.java    # Cryptographic token generation & validation
├── context/
│   ├── ConversationContextBuilder.java      # Multi-turn prompt boundary builder
│   └── ConversationSummarizer.java          # Context extraction (hazard, vulnerability, corrections)
├── domain/
│   ├── ConversationSession.java             # JPA Entity: conversation session record
│   ├── ConversationMessage.java             # JPA Entity: sequenced message record
│   ├── ConversationContextSummary.java      # JPA Entity: extracted context & summary
│   ├── ConversationStatus.java              # Enum: ACTIVE, EXPIRED, CLOSED, ARCHIVED
│   └── MessageRole.java                     # Enum: USER, ASSISTANT, SYSTEM
├── dto/
│   ├── CreateConversationRequest.java       # Session creation DTO
│   ├── CreateConversationResponse.java      # Session creation response with sessionToken
│   ├── SendMessageRequest.java              # Message submission DTO
│   ├── ConversationMessageResponse.java     # Grounded assistant response DTO
│   ├── MessageHistoryResponse.java          # Sequenced history message DTO
│   ├── ConversationDetailsResponse.java     # Session metadata DTO
│   └── UpdateLanguageRequest.java           # Preferred language update DTO
├── exception/
│   ├── ConversationNotFoundException.java   # HTTP 404
│   ├── ConversationUnauthorizedException.java# HTTP 403
│   ├── ConversationClosedException.java     # HTTP 409
│   └── ConversationExpiredException.java    # HTTP 409
└── repository/
    ├── ConversationSessionRepository.java   # Spring Data JPA session repository
    ├── ConversationMessageRepository.java   # Spring Data JPA message repository
    └── ConversationContextRepository.java   # Spring Data JPA context repository
```

### 3.2 Database Migration Created
- `backend/app/src/main/resources/db/migration/V5__conversation_engine.sql` (Creates `conversation_sessions`, `conversation_messages`, and `conversation_contexts` tables with foreign keys and indexes).

### 3.3 Automated Test Files Created
```
backend/app/src/test/java/in/sachetsaarthi/conversation/
├── application/
│   ├── ConversationOwnershipServiceTest.java# 5 unit tests
│   ├── ConversationSessionManagerTest.java  # 9 unit tests
│   └── ConversationServiceTest.java         # 6 unit tests
├── context/
│   ├── ConversationContextBuilderTest.java  # 4 unit tests
│   └── ConversationSummarizerTest.java      # 4 unit tests
├── api/
│   └── ConversationApiIntegrationTest.java  # 10 integration tests
└── demonstration/
    └── ConversationEndToEndDemonstrationTest.java # 1 full 16-step E2E test
```

### 3.4 Existing Files Modified
- `backend/app/src/main/java/in/sachetsaarthi/security/SecurityConfig.java`: Added `.requestMatchers("/api/v1/conversations/**").permitAll()`.
- `backend/app/src/main/java/in/sachetsaarthi/common/error/GlobalExceptionHandler.java`: Added centralized exception mapping for `ConversationNotFoundException`, `ConversationUnauthorizedException`, `ConversationClosedException`, and `ConversationExpiredException`.
- `backend/app/src/main/resources/application.yml`: Added `sachetsaarthi.conversation.*` configuration properties.

---

## 4. Multi-Turn Dialogue Walkthrough & Verification

The conversation engine handles multi-turn dialogue with continuous context awareness:

```
Citizen Turn 1 (English): "There is flooding in my area. What is happening?"
   ├── Language: en
   ├── Intent: FLOOD_GUIDANCE
   ├── Alert Revalidation: Active Flood Warning for Sector 7
   ├── Context Extracted: Hazard = FLOOD
   └── Response: Grounded advice to evacuate low-lying sectors and turn off mains.

Citizen Turn 2 (Hindi): "मेरे घर में 2 छोटे बच्चे हैं, हमें क्या करना चाहिए?"
   ├── Language: hi
   ├── Intent: CHILD_SAFETY
   ├── Memory Preserved: Retains Flood hazard from Turn 1 without re-asking
   ├── Vulnerability Extracted: "Citizen reported children in household"
   └── Response: Grounded Hindi guidance for child safety (clean water, safe high ground).

Citizen Turn 3 (Maithili): "हमर घर में पानी घुस गेल अछि, आबि की करी?"
   ├── Language: mai
   ├── Intent: FLOOD_GUIDANCE
   ├── Memory Preserved: Retains Flood hazard and household circumstances
   ├── Limitation Attached: Experimental Maithili generation notice
   └── Response: Grounded guidance in Maithili advising immediate electrical disconnection.

Citizen Turn 4 (Context Correction): "Sorry, we are on the 2nd floor, not the ground floor."
   ├── Context Extracted: "Latest Citizen Correction: 2nd floor"
   └── Summarizer: Updates context summary dynamically.

Citizen Turn 5 (Rule 5 Query): "Where is the nearest shelter?"
   ├── Grounding Check: Verified shelter locations are absent in approved records
   └── Safe Refusal: Directs citizen to local district administration; zero shelters invented.

Citizen Turn 6 (Alert Expiry Simulation): "Is the warning still active?"
   ├── Dynamic Revalidation: Detects alert expiry timestamp in past
   ├── Flag Set: expired = true
   └── Response: Clearly warns citizen that official warning has expired.
```

---

## 5. Security & Privacy Audit

| Security Feature | Implementation Mechanism | Verification Evidence |
|---|---|---|
| **Zero-Knowledge Ownership** | 256-bit random token returned once; stored as SHA-256 hash. | `ConversationOwnershipServiceTest` (5 tests passing). |
| **Cross-Session Isolation** | Token hash verified on every request; User A cannot access User B's session. | `ConversationApiIntegrationTest.crossSessionIsolationEnforced` passes. |
| **ID Enumeration Defense** | Guessing a UUID yields 403 Forbidden without the secret token. | `ConversationApiIntegrationTest.rejectsMessageWithInvalidToken` passes. |
| **Prompt Injection Defense** | Boundary delimiters isolate alert, knowledge, summary, and user input; memory marked untrusted. | `ConversationContextBuilderTest` (4 tests passing). |
| **System Prompt Leakage** | `ResponseValidator` scans output against leakage markers; sanitizes on detection. | `ConversationServiceTest.handlesPromptLeakage` passes. |
| **Data Minimization** | No citizen names, phone numbers, IP addresses, or biometrics stored. | Verified in JPA entities and Flyway schema. |

---

## 6. Database and Migration Audit

- **Flyway Migrations V1–V4:** Completely preserved and untouched.
- **New Migration V5:** `V5__conversation_engine.sql` adds `conversation_sessions`, `conversation_messages`, and `conversation_contexts`.
- **Database Compatibility:** Verified on H2 in PostgreSQL mode and local PostgreSQL 18.6.

---

## 7. Test Execution Results

Command executed:
```powershell
mvn test "-Dmaven.compiler.release=22"
```

### Summary:
- **Total Tests Run:** **148**
- **Failures:** **0**
- **Errors:** **0**
- **Skipped:** **0**
- **Build Outcome:** **BUILD SUCCESS**

### Milestone Breakdown:
- Milestone 1 & 2 (Alert Ingestion, Lifecycle, PostGIS Geo-matching): 44 tests
- Milestone 3 (Knowledge Ingestion, Text Extraction, Chunking, Categories): 17 tests
- Milestone 4 (Single-turn RAG, Language Detection, Intent, Ollama Provider): 48 tests
- Milestone 5 (Conversation Engine, Memory, Summarization, Security, E2E): 39 tests

---

## 8. Definition of Done Compliance

In accordance with Section 6 of **AGENTS.md**:

1. **Implementation Exists:** Full modular package `in.sachetsaarthi.conversation.*` implemented.
2. **Tests Pass:** All 148 tests run and pass cleanly without skips or failures.
3. **Security Requirements Checked:** Zero-knowledge token ownership, cross-session isolation, prompt injection defense, and leakage prevention verified.
4. **Failure Behavior Considered:** Graceful degradation on LLM unavailability; refusal on unverified facilities under Rule 5.
5. **Documentation Updated:** `MILESTONE_5_IMPLEMENTATION_PLAN.md`, `CONVERSATION_ENGINE_ARCHITECTURE.md`, `CONVERSATION_API_DOCUMENTATION.md`, `CONVERSATION_MEMORY_AND_CONTEXT.md`, `CONVERSATION_SECURITY_AND_PRIVACY.md`, `CONVERSATION_TESTING_GUIDE.md`, `CONVERSATION_KNOWN_LIMITATIONS.md`, and `MILESTONE_5_COMPLETION_REPORT.md` written and aligned.
6. **Acceptance Criteria Satisfied:** All requirements of the Milestone 5 prompt are met.
7. **Limitations Documented:** Absence of `pgvector` and experimental status of Maithili generation declared transparently.

---

## 9. Phase Gate & Transition Recommendations

Milestone 5 is formally complete and ready for user review.

In accordance with **AGENTS.md Section 10 (Phase Gate)**:
- Development on **Milestone 6 (Voice Engine: ASR/TTS & Accessibility)** will **NOT** begin automatically.
- Antigravity will pause and wait for explicit review and authorization from the user before starting Milestone 6.
