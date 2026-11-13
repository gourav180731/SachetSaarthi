# Known Limitations — AI-Powered RAG Response Engine (Milestone 4)

## 1. Overview

In accordance with Section 3 and Section 4 of **AGENTS.md**, this document provides an honest, comprehensive declaration of the current limitations, environmental constraints, and scope boundaries of the Milestone 4 AI response engine.

---

## 2. Knowledge Retrieval Limitations

### 2.1 Absence of `pgvector` (Blocked by Environment)
- **Status:** **C. Blocked by environment.**
- **Details:** The host development environment runs PostgreSQL 18.6 on Windows without pre-compiled `pgvector` binaries, C/C++ compiler tools (MSVC, GCC), or package manager support.
- **Current Retrieval Mechanism:** The AI pipeline uses enhanced token-based keyword ranking with exact substring match precedence (relevance score 1.0) and frequency-weighted keyword scoring over non-stop words.
- **Impact:** Semantic similarity search (retrieving chunks that convey the same meaning with completely different vocabulary) is not available until `pgvector` or an external vector store is provisioned.
- **Planned Resolution:** Milestone 3 established the `VectorStore` interface and `InMemoryVectorStore`. Once pgvector binaries or a containerized PostGIS/pgvector instance is deployed, dense embeddings can be activated without altering business logic.

---

## 3. Multilingual and Language Detection Limitations

### 3.1 Heuristic Language Detection
- **Mechanism:** `LanguageDetector` uses Devanagari Unicode script range checking (`\u0900`–`\u097F`), Latin character checking (`[a-zA-Z]`), and a curated lexicon of distinctive Maithili markers (`अछि`, `गेल`, `आबि`, `भेल`, `तऽ`, `की करी`, `अहाँ`, `हमर`).
- **Limitation:** Short mixed-language phrases or transliterated Roman text (e.g., "baadh me kya kare") may be classified as English rather than Hindi/Maithili.
- **Mitigation:** The API accepts an explicit `preferredLanguage` parameter in `AiQuestionRequest` that overrides automatic heuristic detection.

### 3.2 Maithili Generation Capability
- **Status:** **Experimental.**
- **Details:** Lightweight open-weights LLMs (such as `qwen2.5:3b` or Llama 3) have extensive exposure to Hindi and English in their training corpora, but relatively scarce representation of Maithili.
- **Policy:** The system does not falsely claim native Maithili fluency. When a response is generated in Maithili, `RagOrchestrator` automatically injects a transparency notice into the `limitations` array:
  > *"Maithili language response generation is experimental and under active evaluation. When in doubt, refer to official Hindi or English advisories."*

---

## 4. Interaction & Conversational Scope

### 4.1 Single-Turn Stateless Processing
- **Scope:** Milestone 4 implements single-turn question answering (`POST /api/v1/ai/ask`).
- **Limitation:** The engine does not maintain multi-turn dialogue history, session identifiers, or conversational context across sequential API calls.
- **Future Milestone:** Multi-turn session management, conversation trees, and contextual follow-ups are assigned to **Phase 5 (Conversation Engine)**.

### 4.2 Voice Input & Output (ASR / TTS)
- **Status:** **Not Implemented (Out of Scope for Milestone 4).**
- **Details:** The current implementation processes text JSON requests only. Voice-first audio capture, Whisper speech recognition, and multilingual speech synthesis belong to **Phase 6 (Voice Engine)**.

---

## 5. Safety and Hallucination Boundaries

### 5.1 Factual Grounding Verification
- **Mechanism:** Grounding is enforced via:
  1. Strict system prompt boundary markers.
  2. Low temperature (`0.1`).
  3. Pre-generation retrieval thresholding (`INSUFFICIENT_KNOWLEDGE`).
  4. Post-generation citation cross-referencing against retrieved chunk UUIDs (`[src:UUID]`).
  5. System prompt leakage pattern scanning.
- **Limitation:** Natural Language Inference (NLI) entailment models (evaluating whether sentence $S_1$ semantically entails $S_2$) are not executed on device due to computational constraints.

### 5.2 External Emergency Claims (Rule 5)
- The system will **never** invent shelter names, route clearances, or unverified contact numbers.
- If a citizen asks for information not present in the database, the system returns `INSUFFICIENT_KNOWLEDGE` and directs the citizen to official helpline numbers (112, 1078).

---

## 6. Official Integration Boundaries

- **C-DOT / NDMA Connectivity:** SachetSaarthi operates as an independent citizen-assistance layer. It has **no live network integration** with internal C-DOT or NDMA servers.
- **Alert Ingestion:** All emergency alerts processed by the RAG engine originate from the local alert repository (populated via CAP 1.2 XML ingestion or manual administrative entry).
