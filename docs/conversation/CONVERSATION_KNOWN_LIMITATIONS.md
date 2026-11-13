# Known Limitations — Conversation Engine (Milestone 5)

## 1. Overview

In accordance with Section 3 and Section 4 of **AGENTS.md**, this document provides a truthful declaration of the current limitations, environment boundaries, and scope constraints of the Milestone 5 Conversation Engine.

---

## 2. Conversational Context & Memory Boundaries

### 2.1 History Budget Limits
- **Constraint:** Recent dialogue history included in the prompt is capped at **3,000 characters** and up to **10 recent messages**.
- **Impact:** In extended conversations (e.g. > 15 turns), very early dialogue turns drop off from verbatim prompt inclusion. The system relies on the compact summary in `conversation_contexts` to preserve the hazard type, household vulnerability, and latest corrections.
- **Rationale:** Small open-weights local models (such as `qwen2.5:3b`) have optimal prompt performance within 2,048–4,096 tokens. Passing unlimited history degrades generation latency and factual fidelity.

### 2.2 Semantic Ambiguity in Follow-ups
- Short, ambiguous follow-ups (e.g. `"Is it safe?"` or `"Now?"`) depend entirely on whether the previous turn established a clear hazard context. If the citizen asks an ambiguous question without any prior context or active alert, the engine advises checking official local warnings rather than guessing.

---

## 3. Multilingual and Language Capabilities

### 3.1 Maithili Generation Capability
- **Status:** **Experimental.**
- **Details:** The local `qwen2.5:3b` model demonstrates coherent English and Hindi generation, but its Maithili fluency is experimental due to limited pre-training corpora representation.
- **Transparency Notice:** Any turn where Maithili is detected or selected automatically appends an explicit warning to `limitations`:
  > *"Maithili language generation is experimental; verify critical instructions with official emergency authorities."*

### 3.2 Script and Transliteration
- **Supported Scripts:** Devanagari (Hindi, Maithili) and Latin (English).
- **Limitation:** Romanized Hindi or Romanized Maithili (e.g., `"humra bahar jaana chahiye kya"`) is treated under Latin script heuristics as English unless the user explicitly sets `preferredLanguage: "hi"` or `"mai"`.

---

## 4. Voice and Client Scope Boundaries

### 4.1 Speech-to-Text (ASR) and Text-to-Speech (TTS)
- **Status:** **Not Implemented (Out of Scope for Milestone 5).**
- **Details:** Milestone 5 implements the backend REST dialogue engine. Whisper voice recognition and multilingual speech synthesis belong to **Phase 6 (Voice Engine)**.

### 4.2 Citizen Mobile Interface (Android)
- **Status:** **Out of Scope for Milestone 5.**
- **Details:** Interactions currently execute via HTTP REST endpoints (`POST /api/v1/conversations/*`). The native Android application is scheduled for Phase 5 of the development roadmap.

---

## 5. Knowledge Retrieval and Database Limitations

### 5.1 Absence of `pgvector`
- **Status:** **C. Blocked by environment.**
- **Details:** The host development environment (PostgreSQL 18.6 on Windows) lacks compiled `pgvector` extension binaries. Retrieval uses token-based keyword search over approved chunks with exact phrase match precedence.

### 5.2 External Emergency Claims (Rule 5)
- The system will **never** invent shelter names, route clearances, live road closures, or unverified contact numbers.
- If a citizen asks for unverified information (e.g., *"Where is the nearest shelter?"*), the system returns an explicit insufficiency notice and directs the citizen to official local administration or helpline 112.
