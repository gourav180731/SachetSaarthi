# Module Responsibilities — SachetSaarthi

## 1. Document Title

Module Responsibilities — SachetSaarthi

## 2. Purpose

This document defines the logical modules of SachetSaarthi, their purposes, responsibilities, boundaries, inputs, outputs, dependencies, interfaces, failure scenarios, security requirements, and testing requirements.

**Architectural note:** These are logical modules within a modular monolith. They are NOT microservices. Do not implement them as separate services unless documented evidence justifies a change.

## 3. Module List

| # | Module | Layer |
|---|--------|-------|
| 1 | alert | Layer 2 |
| 2 | alert-integration | Layer 2 |
| 3 | cap-parser | Layer 2 |
| 4 | alert-context | Layer 3 |
| 5 | conversation | Layer 3 |
| 6 | intent | Layer 3 |
| 7 | knowledge | Layer 3 |
| 8 | rag | Layer 3 |
| 9 | ai-provider | Layer 3 |
| 10 | voice | Layer 4A |
| 11 | language | Layer 4A |
| 12 | safety | Layer 3 |
| 13 | gis | Layer 3 |
| 14 | escalation | Layer 3 |
| 15 | offline-sync | Cross-layer / Layer 5 |
| 16 | sms-integration | Layer 5 (FUTURE) |
| 17 | ivr-integration | Layer 5 (FUTURE) |
| 18 | accessibility | Layer 4B |
| 19 | identity | Cross-layer |
| 20 | authorization | Cross-layer |
| 21 | audit | Cross-layer |
| 22 | administration | Layer 5 (admin) |
| 23 | monitoring | Cross-layer |

## 4. Module Specifications

### 1. alert

- **Purpose:** Manage alert entities and lifecycle state.
- **Responsibilities:** CRUD for alerts, alert state transitions (active, updated, cancelled, expired), alert area association.
- **Must not do:** Ingest external alerts directly (that is alert-integration's role); distribute official alerts.
- **Inputs:** Alert create/update requests, alert IDs.
- **Outputs:** Alert entities, alert state changes, alert history records.
- **Dependencies:** alert-integration (normalized alerts), database.
- **Interfaces:** AlertRepository, AlertService API.
- **Failure scenarios:** Duplicate alert ID, invalid state transition, expired alert accessed.
- **Security:** Role-based access (admin only for create/update/cancel).
- **Testing:** Lifecycle state machine tests, duplicate rejection tests.

### 2. alert-integration

- **Purpose:** Orchestrate alert ingestion from all sources through adapters.
- **Responsibilities:** Adapter selection, alert normalization, duplicate/replay protection, source verification.
- **Must not do:** Assume a specific source is always available; couple business logic to ManualAlertAdapter.
- **Inputs:** Raw alert payloads from adapters.
- **Outputs:** Normalized alert representation.
- **Dependencies:** cap-parser, alert, alert sources (adapters).
- **Interfaces:** AlertIntegrationService, AlertAdapter interface.
- **Failure scenarios:** Invalid source, duplicate message, normalization failure.
- **Security:** Source verification, adapter authentication.
- **Testing:** Adapter routing tests, duplicate detection tests, normalization tests.

### 3. cap-parser

- **Purpose:** Parse CAP 1.2 XML securely.
- **Responsibilities:** Secure XML parsing (XXE prevention), CAP schema validation, field extraction, original payload preservation.
- **Must not do:** Execute external entities, silently discard CAP fields.
- **Inputs:** CAP XML file/string.
- **Outputs:** Parsed CAP structure, validation status, original payload.
- **Dependencies:** alert-integration.
- **Interfaces:** CapParser interface, CapValidationResult.
- **Failure scenarios:** Malformed XML, XXE attack, schema violation, invalid CAP fields.
- **Security:** XXE prevention, file size limits, XML bomb protection.
- **Testing:** XXE injection tests, malformed XML tests, valid CAP parsing tests, schema validation tests.

### 4. alert-context

- **Purpose:** Provide alert context to conversation and intelligence modules.
- **Responsibilities:** Resolve which alert(s) apply to a citizen query, geographic alert matching, alert expiry/cancellation checks.
- **Must not do:** Generate emergency instructions; invent alert details.
- **Inputs:** Citizen query, location (optional), alert references.
- **Outputs:** Relevant alert context, alert applicability flag.
- **Dependencies:** alert, gis.
- **Interfaces:** AlertContextService.
- **Failure scenarios:** No applicable alert, expired alert, location unavailable.
- **Security:** Location data minimization.
- **Testing:** Alert matching tests, expiry check tests, geographic matching tests.

### 5. conversation

- **Purpose:** Manage citizen conversation sessions and messages.
- **Responsibilities:** Session creation, message storage, conversation context, message history, retention/deletion.
- **Must not do:** Retain unnecessary personal information indefinitely; generate responses (that is rag + safety).
- **Inputs:** Citizen messages, session IDs.
- **Outputs:** Conversation messages, session state, context.
- **Dependencies:** intent, safety, rag, database, offline-sync.
- **Interfaces:** ConversationService, MessageRepository.
- **Failure scenarios:** Session loss, message queue overflow, sync conflict.
- **Security:** Session encryption, access control, data minimization.
- **Testing:** Session tests, context retention tests, message ordering tests.

### 6. intent

- **Purpose:** Recognize citizen intent from messages.
- **Responsibilities:** Intent classification, entity extraction (hazard type, location, action), ambiguity detection.
- **Must not do:** Provide emergency instructions; determine safety (that is safety module).
- **Inputs:** Citizen text messages, language.
- **Outputs:** Intent label, entities, confidence score.
- **Dependencies:** ai-provider, language.
- **Interfaces:** IntentRecognizer interface.
- **Failure scenarios:** Low confidence intent, ambiguous intent, unrecognized language.
- **Security:** Input validation, no PII in intent logs.
- **Testing:** Intent classification tests per language, confidence threshold tests.

### 7. knowledge

- **Purpose:** Manage the emergency knowledge repository.
- **Responsibilities:** Document ingestion, approval workflow, versioning, expiry, source attribution, categorization by hazard.
- **Must not do:** Include unapproved documents in retrieval; invent knowledge content.
- **Inputs:** Knowledge documents, approval requests, version updates.
- **Outputs:** Approved knowledge documents, document metadata.
- **Dependencies:** database, rag.
- **Interfaces:** KnowledgeRepository, ApprovalWorkflow.
- **Failure scenarios:** Unapproved document accessed, expired document, version conflict.
- **Security:** Approval gating, admin-only document management.
- **Testing:** Approval workflow tests, versioning tests, source attribution tests.

### 8. rag

- **Purpose:** Verified Retrieval-Augmented Generation for emergency guidance.
- **Responsibilities:** Vector retrieval, relevant chunk selection, source attribution, hazard-relevant retrieval.
- **Must not do:** Retrieve unapproved documents; generate responses without safety validation.
- **Inputs:** Query, alert context, hazard type, language.
- **Outputs:** Retrieved chunks with source attribution, relevance scores.
- **Dependencies:** knowledge, ai-provider, gis, pgvector.
- **Interfaces:** RagService, RetrievalResult.
- **Failure scenarios:** No relevant chunks, low relevance, missing source attribution.
- **Security:** Document access control, no unapproved source leakage.
- **Testing:** Retrieval relevance tests, source attribution tests, hazard-filtering tests.

### 9. ai-provider

- **Purpose:** Abstract LLM and embedding provider integrations.
- **Responsibilities:** Provider interface implementation, request/response translation, provider failover, response formatting.
- **Must not do:** Hard-code a single provider; leak provider-specific contracts to business logic.
- **Inputs:** Prompts, embedding requests, provider config.
- **Outputs:** LLM responses, embeddings.
- **Dependencies:** Provider-specific SDKs (abstracted).
- **Interfaces:** LlmProvider interface, EmbeddingProvider interface.
- **Failure scenarios:** Provider unavailable, API error, rate limit exceeded.
- **Security:** Secret management for provider API keys, no key leakage in logs.
- **Testing:** Provider mock tests, failover tests, API error handling tests.

### 10. voice

- **Purpose:** Manage voice interaction (ASR, TTS, playback).
- **Responsibilities:** Speech-to-text, text-to-speech, audio playback, voice interaction state.
- **Must not do:** Retain raw voice recordings by default; assume provider supports Maithili.
- **Inputs:** Audio input, text for TTS, language preference.
- **Outputs:** Transcribed text, spoken audio.
- **Dependencies:** language, accessibility.
- **Interfaces:** AsrProvider interface, TtsProvider interface, VoiceService.
- **Failure scenarios:** ASR failure, TTS failure, no audio hardware, unsupported language.
- **Security:** Audio privacy, no default recording retention.
- **Testing:** ASR accuracy per language, TTS quality tests, fallback-to-text tests.

### 11. language

- **Purpose:** Language detection and identification.
- **Responsibilities:** Detect language of text/audio, handle code-mixed conversations, dialect handling.
- **Must not do:** Treat Maithili as simple Hindi translation.
- **Inputs:** Text or audio, language hints.
- **Outputs:** Detected language, confidence, script.
- **Dependencies:** voice, ai-provider.
- **Interfaces:** LanguageDetector interface.
- **Failure scenarios:** Undetectable language, low confidence detection, mixed-language ambiguity.
- **Security:** No language data used for profiling.
- **Testing:** Language detection tests per language, code-mixed handling tests.

### 12. safety

- **Purpose:** Safety validation engine for all generated responses.
- **Responsibilities:** Groundedness check, relevance to alert, expiry/cancellation check, dangerous advice detection, unsupported claim detection, escalation decision input.
- **Must not do:** Approve invented emergency information; override safety with conversational completeness.
- **Inputs:** Generated response, alert context, retrieved knowledge, citizen context.
- **Outputs:** Safety verdict (PASS/REVIEW/BLOCK), safety events, escalation recommendation.
- **Dependencies:** rag, alert-context, knowledge.
- **Interfaces:** SafetyValidator interface, SafetyResult.
- **Failure scenarios:** Unsafe response blocked, safety engine unavailable, false positive block.
- **Security:** Safety events logged without unnecessary PII.
- **Testing:** Safety validation tests, dangerous advice detection tests, escalation trigger tests.

### 13. gis

- **Purpose:** Geographic information system integration.
- **Responsibilities:** Point-in-polygon checks, alert polygon intersection, coordinate validation, location uncertainty handling.
- **Must not do:** Recommend routes without verified evidence; present unverified shelters.
- **Inputs:** Citizen coordinates, alert areas (polygons/circles), location permission status.
- **Outputs:** Applicable alerts, intersection results, location uncertainty.
- **Dependencies:** PostGIS, alert, alert-context.
- **Interfaces:** GisService interface.
- **Failure scenarios:** GPS unavailable, invalid coordinates, location precision insufficient.
- **Security:** Location permission handling, data minimization, approximate vs precise location.
- **Testing:** Point-in-polygon tests, coordinate validation tests, GPS failure tests.

### 14. escalation

- **Purpose:** Determine when to escalate to official emergency services.
- **Responsibilities:** Escalation decision based on safety verdict, citizen need, question beyond capability, alert severity.
- **Must not do:** Invent helpline numbers; guarantee rescue availability.
- **Inputs:** Safety verdict, citizen context, alert severity, official contacts (verified only).
- **Outputs:** Escalation recommendation, verified official contact (if available).
- **Dependencies:** safety, alert-context, official_contacts (verified).
- **Interfaces:** EscalationEngine interface.
- **Failure scenarios:** No verified contact available, escalation channel unavailable.
- **Security:** Official contact data access control.
- **Testing:** Escalation trigger tests, no-contact-available handling tests.

### 15. offline-sync

- **Purpose:** Manage offline operation and synchronization.
- **Responsibilities:** Local queue, pending message storage, sync on reconnect, conflict resolution, duplicate prevention, message expiry.
- **Must not do:** Claim delivery when no medium available; sync without connectivity.
- **Inputs:** Outgoing messages, connectivity status, sync triggers.
- **Outputs:** Synced messages, sync status, conflict resolutions.
- **Dependencies:** Room (local DB), database, conversation, offline storage.
- **Interfaces:** SyncService, OfflineQueue.
- **Failure scenarios:** Sync failure, conflict, storage full, battery low.
- **Security:** Encrypted local storage, secure pending message handling.
- **Testing:** Sync tests, conflict resolution tests, queue persistence tests, retry tests.

### 16. sms-integration

- **Purpose:** SMS provider adapter (FUTURE INTEGRATION).
- **Responsibilities:** SMS send/receive via provider adapter.
- **Must not do:** Assume SMS gateway is available; claim delivery without provider.
- **Inputs:** SMS messages, provider config.
- **Outputs:** SMS send status.
- **Dependencies:** offline-sync (queue).
- **Interfaces:** SmsProvider interface.
- **Failure scenarios:** No provider, gateway error, rate limit.
- **Security:** Provider credentials secret management.
- **Testing:** Mock provider tests.
- **Status:** FUTURE INTEGRATION — not operational.

### 17. ivr-integration

- **Purpose:** IVR provider adapter (FUTURE INTEGRATION).
- **Responsibilities:** IVR call handling via provider adapter.
- **Must not do:** Assume IVR gateway is available.
- **Inputs:** IVR call requests, provider config.
- **Outputs:** IVR interaction status.
- **Dependencies:** offline-sync (queue).
- **Interfaces:** IvrProvider interface.
- **Failure scenarios:** No provider, gateway error.
- **Security:** Provider credentials secret management.
- **Testing:** Mock provider tests.
- **Status:** FUTURE INTEGRATION — not operational.

### 18. accessibility

- **Purpose:** Accessibility features for citizens under stress.
- **Responsibilities:** Text/audio/visual/vibration output, adjustable text, simple language, repeat instructions, accessibility preferences.
- **Must not do:** Replace core conversation; assume all features available on all devices.
- **Inputs:** Accessibility preferences, output requests.
- **Outputs:** Accessible format outputs.
- **Dependencies:** voice, Android accessibility APIs.
- **Interfaces:** AccessibilityService, AccessibilityPreferences.
- **Failure scenarios:** Feature unavailable on device, preference conflict.
- **Security:** Preference data minimization.
- **Testing:** Screen reader testing, vibration/visual indicator tests, adjustable text tests.

### 19. identity

- **Purpose:** User authentication and identity management.
- **Responsibilities:** User registration, authentication, session management, profile.
- **Must not do:** Collect unnecessary personal data; store plaintext passwords.
- **Inputs:** Credentials, registration data.
- **Outputs:** Authenticated sessions, user identity.
- **Dependencies:** authorization, audit.
- **Interfaces:** AuthService, UserRepository.
- **Failure scenarios:** Invalid credentials, session expiry, account lockout.
- **Security:** Password hashing, MFA where applicable, session encryption.
- **Testing:** Authentication tests, session tests, lockout tests.

### 20. authorization

- **Purpose:** Role-based access control.
- **Responsibilities:** Role assignment, permission checking, access decisions.
- **Must not do:** Grant excessive privileges; hard-code roles in business logic.
- **Inputs:** User identity, resource, action.
- **Outputs:** Allow/deny decision.
- **Dependencies:** identity.
- **Interfaces:** AuthorizationService, PermissionChecker.
- **Failure scenarios:** Unauthorized access attempt, missing role.
- **Security:** Least privilege, deny by default.
- **Testing:** RBAC tests, permission boundary tests.

### 21. audit

- **Purpose:** Audit logging of significant system events.
- **Responsibilities:** Event logging, tamper-resistant logs, retention, security event capture.
- **Must not do:** Log PII unnecessarily; allow log tampering.
- **Inputs:** Audit events, event metadata.
- **Outputs:** Audit log entries.
- **Dependencies:** All modules (event sources).
- **Interfaces:** AuditService, AuditRepository.
- **Failure scenarios:** Log storage full, logging failure.
- **Security:** Log integrity, access control to logs.
- **Testing:** Audit event completeness tests, log integrity tests.

### 22. administration

- **Purpose:** Web administration interface for alert and knowledge management.
- **Responsibilities:** Admin alert management, knowledge approval, user management, system configuration.
- **Must not do:** Expose admin functions to citizens; allow unauthorized admin access.
- **Inputs:** Admin actions, configuration changes.
- **Outputs:** Admin UI, management results.
- **Dependencies:** alert, knowledge, identity, authorization, audit.
- **Interfaces:** Admin REST API, Admin UI.
- **Failure scenarios:** Unauthorized admin access, configuration error.
- **Security:** Admin authentication, authorization, audit of admin actions.
- **Testing:** Admin authorization tests, knowledge approval tests.

### 23. monitoring

- **Purpose:** System monitoring, health checks, and observability.
- **Responsibilities:** Health endpoints, metrics, alerting on failures, log aggregation.
- **Must not do:** Expose internal system details publicly; collect citizen PII in metrics.
- **Inputs:** System metrics, health checks.
- **Outputs:** Health status, metrics, alerts.
- **Dependencies:** All modules.
- **Interfaces:** HealthController, MetricsExporter.
- **Failure scenarios:** Monitoring system failure, metric gaps.
- **Security:** Metric endpoint access control.
- **Testing:** Health check tests, metric accuracy tests.

## 5. Module Boundary Rules

1. Modules communicate through defined interfaces only.
2. No module bypasses another module's responsibilities (e.g., conversation does not parse CAP directly).
3. The alert-integration module is the single entry point for all alert sources.
4. The safety module gates all Layer 3 responses before delivery.
5. FUTURE modules (sms-integration, ivr-integration) are interface-only until authorized providers exist.

## 6. Related Documents

- [../SYSTEM_ARCHITECTURE.md](#../../SYSTEM_ARCHITECTURE.md) — Canonical architecture.
- [../TECH_STACK.md](../../TECH_STACK.md) — Technology stack.
- [../DEVELOPMENT_ROADMAP.md](../../DEVELOPMENT_ROADMAP.md) — Development roadmap.
- [./INTEGRATION_ARCHITECTURE.md](./INTEGRATION_ARCHITECTURE.md) — Integration architecture.
- [NON_NEGOTIABLE_RULES.md](../../NON_NEGOTIABLE_RULES.md) — Non-negotiable rules.
