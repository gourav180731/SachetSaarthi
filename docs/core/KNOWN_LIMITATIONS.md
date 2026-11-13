# Known Limitations & Release Boundaries — SachetSaarthi

## 1. Purpose

Honest, current list of verified capabilities, environment requirements, integration dependencies, and constitutional non-claims as of **Milestone 15** (Complete Release Readiness).

---

## 2. Implemented & Verified Subsystems (Milestones 1–15)

| Subsystem | Verified Capability | Milestone |
|---|---|---|
| **Alert Ingestion & Lifecycle** | CAP 1.2 XML parsing, XXE defense, manual alert entry, PostgreSQL persistence | Milestone 1 |
| **Geospatial PostGIS Matching** | Point-in-polygon and circular spatial queries, coordinate order standardization | Milestone 2 |
| **Emergency Knowledge Management** | PDF, DOCX, TXT, MD text extraction, sentence chunking, dual-custody approval, provenance | Milestone 3 |
| **AI RAG Response Engine** | Question processing, intent classification, Ollama `qwen2.5:3b`, citation verification | Milestone 4 |
| **Conversation Engine (Multi-Turn)** | Zero-knowledge session tokens, history budgeting, dynamic alert revalidation | Milestone 5 |
| **Emergency Safety Engine** | Deterministic life-safety rule checks, hallucination prevention, zero-PII audit logging | Milestone 6 |
| **Voice Engine (ASR & TTS)** | Audio validation, WAV TTS synthesis, Web Speech API integration, SPI architecture | Milestone 7 |
| **Multilingual Intelligence** | Devanagari Unicode normalization, Hindi/Maithili classification, NDMA glossary, simple language filter | Milestone 8 |
| **Citizen Application** | Offline-first responsive PWA shell, active alert banner, voice buttons | Milestone 9 |
| **Accessibility Compliance** | WCAG 2.1 Level AA compliance, high contrast, focus indicators, screen reader optimization | Milestone 10 |
| **Offline Assistance & Sync** | Versioned hazard packs, SHA-256 cryptographic verification, staleness evaluation | Milestone 11 |
| **Alert Sync & Citizen Notification** | Web Push SPI, subscription registry, emergency broadcast, vibration alerts | Milestone 12 |
| **Admin Dashboard & Review Console** | Web console (`/admin/index.html`), metrics aggregation, knowledge review queue, audit trail | Milestone 13 |
| **Security, Monitoring & Deployment**| Token-bucket rate limiter (60 req/min), Actuator health indicators, unprivileged Dockerfile | Milestone 14 |
| **System Master Integration** | Cross-subsystem master integration test, 231 passing automated tests | Milestone 15 |

---

## 3. Host Environment & Runtime Prerequisites (Category B)

1. **Local LLM Inference (Ollama):**  
   - Tested against `qwen2.5:3b` running on local Ollama service (`http://localhost:11434`).
   - If the Ollama daemon is offline or uninstalled, the system automatically falls back to `DeterministicFallbackLlmProvider`, returning verified knowledge text without fabricating responses.
2. **PostgreSQL / PostGIS Database:**  
   - Real database integration tests execute against local PostgreSQL 18.6 with PostGIS 3.6.2.
   - On lightweight development profiles using H2, spatial queries gracefully report `spatialEnabled=false`.
3. **Compilation Environment:**  
   - Build target is Java 25 LTS; currently compiled and verified on Java 22 with `-Dmaven.compiler.release=22`. Spring Boot 4.1.2 supports Java 17–27.

---

## 4. Integration Dependencies Awaiting Official Handover (Category C)

1. **Live C-DOT Production Push:**  
   - The CAP ingestion endpoint (`POST /api/v1/alerts/cap`) is fully functional and tested. Direct connection to C-DOT production networks requires institutional clearance and formal handover.
2. **Production Web Push Service (VAPID):**  
   - The notification subsystem operates via the `WebPushProvider` SPI and is verified using `MockWebPushProvider`. Deployment to production requires configuring official VAPID public/private keys and push service endpoints.
3. **Vector Database Extension (`pgvector`):**  
   - Host PostgreSQL environment does not currently have the `pgvector` extension installed; retrieval currently operates via approved keyword and token ranking. The repository abstraction is designed for immediate migration to pgvector cosine similarity once the extension is enabled.
4. **Bhashini Government AI Integration:**  
   - Multilingual engine is designed for plug-in connection to Government of India Bhashini APIs once authorized API credentials are provided.

---

## 5. Explicit Non-Claims & Safety Boundaries (Category D)

In strict accordance with the **AGENTS.md Operating Constitution** and **NON_NEGOTIABLE_RULES.md**:

1. **NO Alert Dissemination Replacement (Rule 1):**  
   SachetSaarthi is **not** an emergency warning dissemination infrastructure. Official warnings must continue to be broadcast via Cell Broadcast and official sirens. SachetSaarthi is strictly an interactive post-warning assistance layer.
2. **NO Fabricated Emergency Information (Rule 5):**  
   SachetSaarthi never fabricates rescue availability, shelter locations, evacuation routes, road closures, or unverified contact numbers. If approved knowledge is missing, the system explicitly acknowledges uncertainty and directs citizens to official helpline numbers (e.g. `112`, `1078`).
3. **NO Acoustic Maithili ASR Claims:**  
   While Maithili text normalization, language detection, and regional terminology are verified, SachetSaarthi does not claim production-grade acoustic speech recognition for Maithili until calibrated against native-speaker speech datasets.
4. **NO Citizen PII or Voice Audio Retention (Rule 7):**  
   The platform stores zero citizen phone numbers, names, or location trails. Voice audio is processed entirely in memory and purged immediately after transcription.

---

## 6. Related Documents

- [FINAL_SYSTEM_READINESS_REPORT.md](./FINAL_SYSTEM_READINESS_REPORT.md)
- [IMPLEMENTATION_STATUS.md](./IMPLEMENTATION_STATUS.md)
- [NON_NEGOTIABLE_RULES.md](./NON_NEGOTIABLE_RULES.md)
- [AGENTS.md](./AGENTS.md)
