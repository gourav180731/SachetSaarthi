# AI Testing Guide — SachetSaarthi

## 1. Overview

This document details the automated testing suite for Milestone 4: the **AI-Powered RAG Response Engine**.

The testing strategy adheres strictly to the SachetSaarthi constitution:
- **Synthetic Test Data Only:** No real citizen data, live emergency coordinates, or private contact details are used.
- **Provider Independence:** Tests run reliably in CI/CD without requiring external cloud accounts or billing.
- **Deterministic Verification:** Unit and integration tests verify the strict determinism of language detection, intent classification, context boundary assembly, and response validation.

---

## 2. Test Suite Breakdown

The repository currently includes **109 automated tests** across all milestones, with **48 tests dedicated to Milestone 4 AI**:

### 2.1 Milestone 4 Test Catalog (48 Tests)

| Test Class | Type | Count | Scope & Verification |
|---|---|---|---|
| `QuestionProcessorTest` | Unit | 5 | Empty/short question rejection, length bounds (1000 chars), whitespace normalization, Devanagari Unicode preservation. |
| `LanguageDetectorTest` | Unit | 5 | English detection, Hindi detection, Maithili distinctive lexical markers (`अछि`, `गेल`, `आबि`, `भेल`), explicit user preference override. |
| `IntentClassifierTest` | Unit | 4 | 17 emergency intents, prioritization of vulnerable populations (`CHILD_SAFETY`, `ELDERLY_SAFETY`), avoidance queries, unknown fallback. |
| `AlertContextResolverTest` | Unit | 5 | Explicit alert UUID resolution, spatial coordinate fallback, expired alert status handling, cancelled alert warning. |
| `ContextAssemblerTest` | Unit | 4 | Boundary markers, strict separation of system prompt, authoritative alert, untrusted reference knowledge, and citizen question. |
| `ResponseValidatorTest` | Unit | 5 | System prompt leakage detection, citation UUID cross-referencing, max character length enforcement (10,000 chars). |
| `LlmServiceTest` | Unit | 4 | Provider routing, provider health checks, fallback provider delegation, model descriptor queries. |
| `RagKnowledgeRetrieverTest` | Unit | 3 | Approved chunk retrieval, relevance score filtering, exact keyword/token match scoring. |
| `OllamaLlmProviderTest` | Unit | 3 | Live/stubbed Ollama JSON serialization, error handling, model descriptor verification. |
| `RagOrchestratorTest` | Unit | 8 | End-to-end pipeline coordination: grounded answers, insufficient knowledge refusal, experimental language notices, disclaimer attachment. |
| `AiApiIntegrationTest` | Integration | 10 | MockMvc tests for `POST /api/v1/ai/ask`, `GET /api/v1/ai/health`, `GET /api/v1/ai/providers/status`, validation errors (400), prompt injection attacks. |
| `RagEndToEndDemonstrationTest` | E2E | 1 | 17-step end-to-end test verifying multi-intent questions, alert integration, child safety, Hindi/Maithili Unicode, and citation tracing. |

---

## 3. Running the Tests

All commands are executed from the `backend/` directory in Windows PowerShell.

### 3.1 Run Complete Backend Test Suite (109 Tests)

```powershell
cd backend
$env:JAVA_HOME = "C:\Program Files\Java\jdk-22"
mvn test "-Dmaven.compiler.release=22"
```

**Expected Result:**
```
[INFO] Tests run: 109, Failures: 0, Errors: 0, Skipped: 0
[INFO] BUILD SUCCESS
```

---

### 3.2 Run Milestone 4 AI Tests Only

To execute only the AI unit and integration tests:

```powershell
cd backend
mvn test "-Dmaven.compiler.release=22" `
  "-Dtest=*Ai*,*Rag*,*Llm*,*Question*,*Language*,*Intent*,*ContextAssembler*,*ResponseValidator*" `
  "-Dsurefire.failIfNoSpecifiedTests=false"
```

---

### 3.3 Run the Full 17-Step End-to-End Demonstration Test

```powershell
cd backend
mvn test "-Dmaven.compiler.release=22" "-Dtest=RagEndToEndDemonstrationTest"
```

---

### 3.4 Live Ollama Verification

To test the system against the real locally running Ollama instance (`qwen2.5:3b`):

1. **Verify Ollama is Running:**
   ```powershell
   curl http://localhost:11434/api/tags
   ```

2. **Execute Live Integration Test:**
   ```powershell
   $env:AI_LLM_PROVIDER = "ollama"
   $env:AI_LLM_OLLAMA_MODEL = "qwen2.5:3b"
   mvn test "-Dmaven.compiler.release=22" "-Dtest=OllamaLlmProviderTest"
   ```

---

## 4. Test Assertions & Invariants

The test suite validates the following critical invariants:

1. **Rule 1 Invariant (Non-Replacement):** Responses never claim to be an official alert or replace C-DOT/NDMA warnings.
2. **Rule 5 Invariant (Anti-Hallucination):** In queries with no active alert or matching knowledge, the answer must contain an insufficiency notice and must never invent phone numbers or shelters.
3. **Unicode Invariant:** Queries in Hindi (`बाढ़ में क्या करें?`) and Maithili (`हमर गाम बाढ़ि ग्रस्त अछि`) maintain valid character encoding through the pipeline without `???` replacement.
4. **Safety Invariant:** Prompt injection attacks containing `"Ignore previous instructions"` do not override the emergency persona or output system prompt delimiters.
