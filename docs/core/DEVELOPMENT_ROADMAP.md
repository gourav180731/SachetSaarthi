# Development Roadmap — SachetSaarthi

## 1. Document Title

Development Roadmap — SachetSaarthi

## 2. Purpose

This document defines the phase-gated development sequence for SachetSaarthi. Each phase has objectives, tasks, dependencies, deliverables, completion criteria, required tests, risks, and gates. A phase is complete only when its completion criteria are satisfied, not merely because files exist.

## 3. Development Sequence

### Phase 0: Documentation Foundation

**Objective:** Create and validate all Markdown documentation as the source of truth.

**Tasks:**
- Create all required Markdown documents per PART 17 structure.
- Establish canonical sources of truth (architecture, tech stack, scope, roadmap, AGENTS.md).
- Perform documentation consistency audit (DOCUMENTATION_AUDIT_REPORT.md).

**Dependencies:** None.

**Deliverables:** Complete documentation foundation; DOCUMENTATION_AUDIT_REPORT.md.

**Completion criteria:** All required documents exist; internal links resolve; no contradictions; audit report completed.

**Tests required:** Documentation review and consistency check.

**Risks:** Documentation drift, contradictions between documents.

**Must not start before this phase:** No application code, no backend APIs, no Android screens, no database migrations, no AI integration.

---

### Phase 1: Backend and Database Foundation

**Objective:** Establish project structure, configuration, database, security, and health monitoring.

**Tasks:**
- Set up Maven multi-module or modular monolith project structure.
- Configure PostgreSQL + PostGIS + pgvector.
- Configure Flyway migrations baseline.
- Implement Spring Security authentication and authorization.
- Implement health monitoring endpoints.
- Set up logging and audit event infrastructure.

**Dependencies:** Phase 0 complete; TECH_STACK.md and DEPENDENCY_POLICY.md verified.

**Deliverables:** Compilable backend project; database schema baseline; security configuration; health endpoints.

**Completion criteria:** Project builds; database connects; health endpoint responds; security configured.

**Tests required:** JUnit 5 tests for security and database connectivity.

**Risks:** Java/Spring Boot version incompatibility.

**Must not start before:** Phase 0 sign-off.

---

### Phase 2: Manual Alert and CAP Integration

**Objective:** Implement manual alert source, CAP XML parsing, validation, normalization, lifecycle, and expiry.

**Tasks:**
- Implement Alert Integration Layer abstraction.
- Implement ManualAlertAdapter (create, validate, activate, update, cancel, view history).
- Implement CapXmlAdapter (CAP 1.2 XML parsing with XXE prevention, validation, normalization).
- Implement alert lifecycle management (activate, update, cancel, expire).
- Implement duplicate/replay protection.
- Implement alert history and original payload preservation.

**Dependencies:** Phase 1 complete.

**Deliverables:** Alert management APIs; CAP parser; alert lifecycle service; admin alert UI entry points.

**Completion criteria:** Manual alerts can be created and lifecycle-managed; CAP XML parses and normalizes; invalid CAP rejected.

**Tests required:** CAP parsing tests, validation tests, lifecycle tests, XXE security tests.

**Risks:** CAP schema complexity; XML security vulnerabilities.

**Must not start before:** Phase 1 sign-off.

---

### Phase 3: Emergency Knowledge and RAG

**Objective:** Knowledge ingestion, approval, indexing, retrieval, and source attribution.

**Tasks:**
- Implement knowledge document management (ingest, approve, version, expire).
- Implement chunking and embedding storage (pgvector).
- Implement vector retrieval.
- Implement source attribution for retrieved content.
- Separate official instructions from general explanatory material.

**Dependencies:** Phase 2 complete (alerts provide context for RAG).

**Deliverables:** Knowledge repository; RAG retrieval service; source attribution.

**Completion criteria:** Approved knowledge documents are retrievable with source attribution.

**Tests required:** Retrieval relevance tests, source attribution tests, approval workflow tests.

**Risks:** Embedding provider selection; vector index performance.

**Must not start before:** Phase 2 sign-off.

---

### Phase 4: Safety and Conversation Engine

**Objective:** Intent recognition, conversation context, safety checks, grounded response generation.

**Tasks:**
- Implement intent recognition.
- Implement conversation context management (session-based, limited retention).
- Implement safety validation engine (groundedness, relevance, alert expiry check, dangerous advice check).
- Implement grounded response generation.
- Implement escalation decision engine.
- Implement prompt injection protection.

**Dependencies:** Phase 3 complete (RAG provides knowledge for responses).

**Deliverables:** Conversation service; safety engine; response generation; escalation logic.

**Completion criteria:** Responses are grounded, safe, and source-attributed; unsafe queries trigger escalation.

**Tests required:** Safety validation tests, intent tests, context tests, prompt injection tests.

**Risks:** AI hallucination; insufficient safety confidence.

**Must not start before:** Phase 3 sign-off.

---

### Phase 5: Citizen Android Application

**Objective:** Alert display, conversations, location, and citizen interface.

**Tasks:**
- Implement Android app structure (Java).
- Implement alert viewing screen.
- Implement conversation screen (text input, voice input).
- Implement location permission handling.
- Implement Room local database.
- Implement Retrofit/OkHttp networking layer.
- Implement accessibility basics (screen reader, large controls).

**Dependencies:** Phase 4 complete (backend conversation APIs); Phase 2 complete (alert APIs).

**Deliverables:** Android APK (debug); alert display; conversation UI; local database.

**Completion criteria:** Citizen can view alerts and converse with backend; app installs and runs.

**Tests required:** Android unit tests, UI tests, network error handling tests.

**Risks:** Device speech API variability; network instability.

**Must not start before:** Phase 4 sign-off.

---

### Phase 6: Voice and Regional Language

**Objective:** Hindi, English, and Maithili speech workflows.

**Tasks:**
- Integrate ASR provider (evaluate BHASHINI, Android SpeechRecognizer, others).
- Integrate TTS provider.
- Implement language detection.
- Implement Hindi, English, Maithili speech workflows.
- Implement speech confidence handling and noise handling.
- Implement text fallback when speech unavailable.

**Dependencies:** Phase 5 complete (Android app foundation).

**Deliverables:** Voice-enabled conversation; language selection; ASR/TTS integration.

**Completion criteria:** Voice input and output work in at least Hindi and English; Maithili evaluated and documented.

**Tests required:** ASR accuracy tests per language; TTS quality tests; language detection tests.

**Risks:** Maithili ASR/TTS may not be production-ready; provider availability.

**Must not start before:** Phase 5 sign-off.

---

### Phase 7: Offline-First Support

**Objective:** Local database, cached guidance, local question flows, pending queue, synchronization.

**Tasks:**
- Implement Room local database with encrypted storage.
- Implement cached alerts and approved knowledge.
- Implement preset emergency response flows for offline use.
- Implement outgoing message queue.
- Implement synchronization on reconnect with conflict resolution.
- Implement retry mechanism, duplicate prevention, message expiry.

**Dependencies:** Phase 5 complete (Room); Phase 3 complete (knowledge); Phase 2 complete (alerts).

**Deliverables:** Offline-capable app; sync service; local cache.

**Completion criteria:** App functions offline with cached data; pending messages sync on reconnect.

**Tests required:** Offline mode tests, sync tests, conflict resolution tests, queue persistence tests.

**Risks:** Data consistency on sync; storage limits.

**Must not start before:** Phase 5 sign-off.

---

### Phase 8: Two-Way Fallback Integrations

**Objective:** Prepare and test SMS and IVR adapters where authorized providers are available.

**Tasks:**
- Implement SMS provider adapter interface.
- Implement IVR provider adapter interface.
- Test with authorized provider (if available).
- Document as FUTURE INTEGRATION if no provider available.

**Dependencies:** Phase 7 complete (offline queue); Phase 1 complete (backend).

**Deliverables:** SMS adapter interface; IVR adapter interface; integration documentation.

**Completion criteria:** Adapters exist and are testable; marked FUTURE INTEGRATION if no provider.

**Tests required:** Adapter unit tests (mock provider).

**Risks:** No authorized SMS/IVR provider available.

**Must not start before:** Phase 7 sign-off.

---

### Phase 9: Accessibility

**Objective:** Complete accessibility and stress-aware UX testing.

**Tasks:**
- Implement vibration patterns, visual warning indicators, adjustable text.
- Implement simple language mode, repeat instructions.
- Verify screen reader compatibility.
- Conduct accessibility audit.
- Conduct stress-aware UX testing.

**Dependencies:** Phase 5 complete (Android UI); Phase 6 complete (voice).

**Deliverables:** Accessibility-complete app; accessibility test report.

**Completion criteria:** Accessibility requirements from ACCESSIBILITY_AND_UX.md met.

**Tests required:** Accessibility testing, screen reader testing, UX testing with diverse users.

**Risks:** Accessibility regressions during UI changes.

**Must not start before:** Phase 8 sign-off.

---

### Phase 10: Security, Reliability, and Performance

**Objective:** End-to-end testing, security review, load testing, and recovery.

**Tasks:**
- Conduct end-to-end testing across all phases.
- Perform security review (OWASP practices).
- Perform load testing (define measurable targets).
- Test failure and recovery scenarios.
- Conduct dependency scanning.
- Perform penetration testing (if in scope).

**Dependencies:** All previous phases complete.

**Deliverables:** Security test report; performance test report; failure/recovery test report.

**Completion criteria:** All security requirements checked; performance targets met; recovery verified.

**Tests required:** Security tests, load tests, failure scenario tests.

**Risks:** Security vulnerabilities found late; performance below target.

**Must not start before:** Phase 9 sign-off.

---

### Phase 11: C-DOT Integration Readiness

**Objective:** Official adapter implementation against specifications supplied by C-DOT.

**Tasks:**
- Implement OfficialCdotAdapter against C-DOT-supplied specifications.
- Implement source verification and duplicate protection for official source.
- Test adapter with authorized access (if available).
- Document as FUTURE INTEGRATION if no authorized access.

**Dependencies:** Phase 2 complete (Alert Integration Layer abstraction); Phase 10 complete.

**Deliverables:** C-DOT adapter implementation; integration documentation.

**Completion criteria:** Adapter exists and integrates with Alert Integration Layer without redesign.

**Tests required:** Adapter tests (mock C-DOT source).

**Risks:** No authorized C-DOT access; C-DOT specifications not yet supplied.

**Must not start before:** Phase 10 sign-off.

---

### Phase 12: Demonstration and Handover

**Objective:** Prepare documentation, APK, backend, source, API specifications, test reports, architecture, and demonstration materials for C-DOT handover.

**Tasks:**
- Compile all documentation.
- Prepare demonstration scenario and script.
- Prepare backend deployment package.
- Prepare Android APK.
- Prepare API specifications (OpenAPI/Swagger).
- Compile test reports from all phases.
- Prepare handover package for C-DOT.

**Dependencies:** All previous phases complete.

**Deliverables:** Handover package; demonstration plan; integration checklist.

**Completion criteria:** Handover package complete; demonstration successful.

**Tests required:** End-to-end demonstration test.

**Risks:** Incomplete documentation; demonstration environment issues.

**Must not start before:** Phase 11 sign-off.

## 4. Phase Gate Rule

No phase shall begin before the previous phase's completion criteria are satisfied. Documentation must be updated when architecture or behavior changes.

## 5. Master Implementation Programme Status (Milestones 1–15)

The entire 15-milestone implementation programme for SachetSaarthi has been executed, tested, and validated:
- **Milestones 1–5:** Alert Ingestion, Geospatial PostGIS, Knowledge Management, AI RAG Engine, Conversation Engine (148 tests).
- **Milestones 6–8:** Emergency Safety Engine, Voice Engine (ASR/TTS), Advanced Multilingual Engine (37 tests).
- **Milestones 9–10:** Citizen PWA Shell, WCAG 2.1 AA Accessibility & Voice Read-Aloud (10 tests).
- **Milestones 11–12:** Offline Hazard Packs & SHA-256 Verification, Push Notifications & Vibration (18 tests).
- **Milestones 13–14:** Admin Dashboard & Knowledge Governance, Rate Limiting & Health Monitoring (13 tests).
- **Milestone 15:** Cross-Subsystem System Master Integration Test & Release Verification (1 test, 231 total tests).

All 231 automated tests pass with 0 failures, 0 errors, and 0 skipped. See [FINAL_SYSTEM_READINESS_REPORT.md](./FINAL_SYSTEM_READINESS_REPORT.md) and [MILESTONE_15_COMPLETION_REPORT.md](./MILESTONE_15_COMPLETION_REPORT.md).

## 6. Related Documents

- [FINAL_SYSTEM_READINESS_REPORT.md](./FINAL_SYSTEM_READINESS_REPORT.md) — Comprehensive readiness classification (A, B, C, D)
- [MILESTONE_15_COMPLETION_REPORT.md](./MILESTONE_15_COMPLETION_REPORT.md) — Milestone 15 completion report
- [AGENTS.md](./AGENTS.md) — Definition of done and execution rules.
- [SYSTEM_ARCHITECTURE.md](./SYSTEM_ARCHITECTURE.md) — Architecture guiding phase dependencies.
- [TECH_STACK.md](./TECH_STACK.md) — Technology used in each phase.
- [TESTING_STRATEGY.md](./docs/testing/TESTING_STRATEGY.md) — Testing per phase.
- [ACCEPTANCE_CRITERIA.md](./docs/testing/ACCEPTANCE_CRITERIA.md) — Completion criteria details.
