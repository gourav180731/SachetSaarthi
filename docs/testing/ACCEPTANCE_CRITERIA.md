# Acceptance Criteria — SachetSaarthi

## 1. Document Title

Acceptance Criteria — SachetSaarthi

## 2. Purpose

This document defines acceptance criteria that must be satisfied for features to be considered complete. Aligned with AGENTS.md definition of done.

## 3. General Definition of Done

A feature is complete ONLY when ALL of the following are true:

1. Its implementation exists.
2. Its tests pass.
3. Its security requirements are checked.
4. Its failure behavior is considered.
5. Its documentation is updated.
6. Its acceptance criteria are satisfied.
7. Its limitations are documented.

## 4. Phase-Specific Acceptance Criteria

### Phase 0: Documentation Foundation
- All required Markdown documents exist.
- Internal links resolve.
- No contradictory technology versions.
- No contradictory architectural responsibilities.
- Documentation consistency audit complete (DOCUMENTATION_AUDIT_REPORT.md).

### Phase 1: Backend and Database Foundation
- Project builds successfully.
- Database connects (PostgreSQL + PostGIS + pgvector).
- Health endpoint responds.
- Spring Security configured.
- Flyway migrations baseline applied.
- JUnit tests for security and database connectivity pass.

### Phase 2: Manual Alert and CAP Integration
- Manual alerts can be created, validated, activated, updated, cancelled.
- CAP XML parses securely (XXE prevention).
- CAP validation rejects invalid alerts.
- Alert normalization preserves CAP fields.
- Alert lifecycle state transitions work.
- Duplicate/replay protection works.
- Alert history immutable.
- Original payload preserved.
- Admin can view alert history.

### Phase 3: Emergency Knowledge and RAG
- Knowledge documents ingested with source identity.
- Approval workflow (pending/approved/rejected).
- Only approved documents retrievable.
- Vector retrieval returns relevant chunks.
- Source attribution provided.
- Versioning and expiry tracked.

### Phase 4: Safety and Conversation Engine
- Intent recognition works per language.
- Conversation context retained across turns.
- Safety validation checks all 7 safety conditions.
- Grounded responses generated.
- Unsafe responses blocked.
- Escalation triggered when needed.
- Prompt injection protection works.

### Phase 5: Citizen Android Application
- App installs and runs on Android.
- Citizen can view active alerts.
- Citizen can converse (text and voice).
- Room local database works.
- Retrofit/OkHttp networking works.
- Location permission handled.
- Accessibility basics (screen reader, large controls).

### Phase 6: Voice and Regional Language
- Voice input/output works in Hindi and English.
- Maithili evaluated and documented (not claimed unless tested).
- Language detection works.
- Text fallback when voice unavailable.
- ASR/TTS accuracy documented per language.

### Phase 7: Offline-First Support
- App functions offline with cached data.
- Pending messages stored locally.
- Sync on reconnect works.
- Conflict resolution works.
- Duplicate prevention works.
- Message expiry works.
- Alert version checks work.
- Data cleanup works.

### Phase 8: Two-Way Fallback Integrations
- SMS adapter interface exists (FUTURE INTEGRATION).
- IVR adapter interface exists (FUTURE INTEGRATION).
- Marked as not operational if no provider.

### Phase 9: Accessibility
- Accessibility requirements met.
- Screen reader compatible.
- Vibration/visual indicators work.
- Adjustable text works.
- Repeat instructions work.
- Simple language mode works.

### Phase 10: Security, Reliability, and Performance
- Security review complete (OWASP practices).
- Load testing complete with measured targets.
- Failure/recovery testing complete.
- Dependency scanning complete.
- Penetration testing (if in scope).

### Phase 11: C-DOT Integration Readiness
- OfficialCdotAdapter implemented against C-DOT specifications.
- Adapter integrates with Alert Integration Layer without redesign.
- Marked FUTURE INTEGRATION if no authorized access.

### Phase 12: Demonstration and Handover
- Documentation complete.
- APK prepared.
- Backend deployment package prepared.
- API specifications (OpenAPI/Swagger) complete.
- Test reports compiled.
- Handover package complete for C-DOT.
- Demonstration successful.

## 5. Cross-Cutting Acceptance Criteria

| Criterion | Description |
|-----------|-------------|
| No invented emergency information | No fabricated shelter, rescue, routes, helplines |
| Official alert independence | Official alerts work without SachetSaarthi backend |
| Offline operation | App works offline with cached data |
| No false delivery claims | Never claim offline message delivered |
| Maithili not falsely claimed | Maithili support only if tested |
| No C-DOT false claims | No C-DOT connectivity without authorization |
| Synthetic test data only | No real citizen data |
| No hard-coded credentials | Secrets managed externally |
| Privacy controls | Audio not retained by default |

## 6. Related Documents

- [./TESTING_STRATEGY.md](./TESTING_STRATEGY.md) — Testing approach.
- [./PERFORMANCE_AND_SCALABILITY.md](./PERFORMANCE_AND_SCALABILITY.md) — Performance targets.
- [./TEST_DATA_POLICY.md](./TEST_DATA_POLICY.md) — Test data.
- [DEVELOPMENT_ROADMAP.md](../../DEVELOPMENT_ROADMAP.md) — Phase completion criteria.
- [AGENTS.md](../../AGENTS.md) — Definition of done.
- [NON_NEGOTIABLE_RULES.md](../../NON_NEGOTIABLE_RULES.md) — Non-negotiable rules.
