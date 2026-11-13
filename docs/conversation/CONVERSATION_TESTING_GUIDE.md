# Conversation Testing Guide — SachetSaarthi

## 1. Overview

This document details the automated testing suite for Milestone 5: the **Conversation Engine / Multi-turn Dialogue Sessions**.

The test suite validates:
- Cryptographic ownership verification and session isolation.
- Dialogue sequencing and context continuity.
- Household vulnerability tracking (children, elderly, mobility).
- Topic switching and citizen corrections.
- Dynamic alert revalidation (active, expired, cancelled).
- Strict adherence to **Rule 5** (anti-hallucination of shelters, routes, helplines).
- Backward compatibility of existing APIs (`POST /api/v1/ai/ask`).

---

## 2. Test Suite Breakdown

The backend currently includes **148 automated tests** with **39 tests dedicated to Milestone 5**:

| Test Class | Category | Test Count | Scope & Verification |
|---|---|---|---|
| `ConversationOwnershipServiceTest` | Unit | 5 | 256-bit token generation, SHA-256 deterministic hashing, valid token verification, wrong token rejection (403), null/blank token rejection (401/403). |
| `ConversationSessionManagerTest` | Unit | 9 | Session creation, active status, TTL assignment, lookup with token verification, expired session rejection (409), closed session rejection (409), language update, cascaded deletion. |
| `ConversationSummarizerTest` | Unit | 4 | Multilingual hazard detection (Flood, Fire, Cyclone), child vulnerability extraction, elderly & mobility needs extraction, citizen correction extraction, topic switching from Flood to Fire. |
| `ConversationContextBuilderTest` | Unit | 4 | Context boundary delimiters (`=== OFFICIAL EMERGENCY ALERT ===`, etc.), safety rule injection, expired alert warning, cancelled alert warning, exclusion of internal SYSTEM messages. |
| `ConversationServiceTest` | Unit | 6 | End-to-end service orchestration: message persistence, assistant answer generation, expired alert limitation, prompt leakage sanitization, LLM provider fallback, message history filtering. |
| `ConversationApiIntegrationTest` | Integration | 10 | MockMvc tests for `POST /conversations`, `POST /messages`, missing token rejection (403), invalid token rejection (403), cross-session isolation (User A cannot access User B), sequence ordering, PATCH language, POST close, 409 rejection on closed session, DELETE cascading, and single-turn `/api/v1/ai/ask` backward compatibility. |
| `ConversationEndToEndDemonstrationTest` | E2E | 1 | 16-step end-to-end multi-turn dialogue test from active alert creation to English/Hindi/Maithili turns, context follow-up, citizen correction, unverified shelter query refusal, alert expiry revalidation, history retrieval, and session closure. |

---

## 3. Running the Test Suite

All commands are executed from the `backend/` directory in Windows PowerShell.

### 3.1 Run Milestone 5 Conversation Tests (39 Tests)

```powershell
cd backend
mvn test "-Dmaven.compiler.release=22" "-Dtest=*Conversation*" "-Dsurefire.failIfNoSpecifiedTests=false"
```

**Expected Result:**
```
[INFO] Tests run: 39, Failures: 0, Errors: 0, Skipped: 0
[INFO] BUILD SUCCESS
```

---

### 3.2 Run the Complete Regression Test Suite (148 Tests)

```powershell
cd backend
$env:JAVA_HOME = "C:\Program Files\Java\jdk-22"
mvn test "-Dmaven.compiler.release=22"
```

**Expected Result:**
```
[INFO] Tests run: 148, Failures: 0, Errors: 0, Skipped: 0
[INFO] BUILD SUCCESS
```

---

### 3.3 Run the 16-Step Multi-Turn Demonstration Test

```powershell
cd backend
mvn test "-Dmaven.compiler.release=22" "-Dtest=ConversationEndToEndDemonstrationTest"
```

---

## 4. Critical Invariants Verified

1. **Rule 5 Anti-Hallucination Invariant:**
   - In Step 12 of `ConversationEndToEndDemonstrationTest`, the citizen asks: *"Where is the nearest shelter?"*. The system responds that verified shelter locations are unavailable in official records and directs the citizen to official local administration. No shelter is fabricated.
2. **Session Isolation Invariant:**
   - In `ConversationApiIntegrationTest.crossSessionIsolationEnforced`, User A creates Conversation A, and User B creates Conversation B. User A attempting to read Conversation B with Token A is rejected with `403 Forbidden`.
3. **Alert Continuity Invariant:**
   - In Step 14 of `ConversationEndToEndDemonstrationTest`, the alert's expiry timestamp is set to the past. The very next turn dynamically detects that the alert is expired, sets `expired: true`, and injects an expiration warning into `limitations`.
4. **Multilingual Unicode Invariant:**
   - Devanagari script for Hindi (`छोटे बच्चे हैं`) and Maithili (`हमर घर में पानी घुस गेल अछि`) is preserved across turns without corruption.
