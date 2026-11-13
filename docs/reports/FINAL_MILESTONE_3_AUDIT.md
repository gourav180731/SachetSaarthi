# Final Milestone 3 Audit — SachetSaarthi

## 1. Document Title

Final Milestone 3 Audit — Emergency Knowledge Management System

## 2. Purpose

This document records the final engineering review of the Milestone 3 implementation. It inspects
the actual codebase (not just reports), identifies issues, and documents corrections and remaining
limitations.

## 3. Existing Working Functionality

### A. Implemented and verified (from actual code inspection)

| # | Component | Location | Verified |
|---|-----------|----------|----------|
| 1 | Spring Boot 4.1.2 backend | `backend/app/pom.xml` | ✅ Builds and tests pass |
| 2 | Flyway migrations V1–V4 | `db/migration/V1-V4*.sql` | ✅ Applied to real PostgreSQL |
| 3 | PostgreSQL 18.6 + PostGIS 3.6.2 | `application-dev.yml` | ✅ Connected and tested |
| 4 | Manual alert ingestion | `alerts/api/AlertController.java` | ✅ 17 integration tests |
| 5 | CAP 1.2 XML ingestion | `alerts/cap/SecureXmlParser.java`, `CapXmlParser.java` | ✅ 12 tests (XXE, malformed, valid) |
| 6 | Normalized alert model | `alerts/domain/Alert.java` | ✅ Source-agnostic |
| 7 | Alert lifecycle + history | `alerts/service/AlertLifecycleService.java` | ✅ State machine tested |
| 8 | Alert expiry (scheduled) | `alerts/schedule/AlertExpiryJob.java` | ✅ Idempotent |
| 9 | PostGIS spatial matching | `alerts/geo/PostgisGeoService.java` | ✅ 13 integration tests |
| 10 | Polygon containment (ST_Covers) | `PostgisGeoService.java` | ✅ Boundary-inclusive |
| 11 | Circle matching (ST_DWithin) | `PostgisGeoService.java` | ✅ Radius-accurate |
| 12 | CAP Update/Cancel/References | `CapIngestionService.java` | ✅ 6 integration tests |
| 13 | Document upload (PDF/DOCX/TXT/MD) | `knowledge/api/KnowledgeController.java` | ✅ 4 integration tests |
| 14 | File validation | `knowledge/validation/FileValidator.java` | ✅ Extension/MIME/size/path-traversal |
| 15 | Secure file storage | `knowledge/storage/LocalDocumentStorage.java` | ✅ UUID names, SHA-256 |
| 16 | PDF text extraction | `knowledge/extraction/PdfTextExtractor.java` | ✅ Multi-page, page refs |
| 17 | DOCX text extraction | `knowledge/extraction/DocxTextExtractor.java` | ✅ Paragraphs + headings |
| 18 | TXT/Markdown extraction | `PlainTextExtractor.java`, `MarkdownExtractor.java` | ✅ UTF-8, BOM handling |
| 19 | Sentence-aware chunking | `knowledge/chunking/SentenceAwareChunker.java` | ✅ Configurable size/overlap |
| 20 | Approval workflow | `knowledge/service/KnowledgeApprovalService.java` | ✅ Submit/approve/reject/withdraw |
| 21 | Document versioning | `KnowledgeDocumentVersion` entity | ✅ Version tracking |
| 22 | Validity/expiry enforcement | `KnowledgeRetrievalService.java` | ✅ Filtered at retrieval |
| 23 | Trusted retrieval with provenance | `KnowledgeRetrievalService.java` | ✅ Title, version, page, section |
| 24 | Embedding provider abstraction | `knowledge/embedding/EmbeddingProvider.java` | ✅ Interface + test impl |
| 25 | VectorStore abstraction | `knowledge/vectorstore/VectorStore.java` | ✅ Interface + in-memory |
| 26 | 86 automated tests | `src/test/` | ✅ 0 failures |

## 4. Issues Discovered and Corrections Applied

### Issue 1: Flyway silently not running (Milestone 1–2)
- **Severity:** Critical
- **Description:** `flyway-core` alone does not trigger migrations in Spring Boot 4. The `spring-boot-flyway` module was missing.
- **Correction:** Added `spring-boot-flyway` dependency. Verified V1–V4 all apply.
- **Status:** FIXED

### Issue 2: `findByDocumentIdAndIsCurrentTrue` query method
- **Severity:** High
- **Description:** Spring Data JPA derived query used `isCurrent` property name, but the entity field is `current`. Caused `NoSuchBeanDefinitionException` at startup.
- **Correction:** Renamed to `findByDocumentIdAndCurrentTrue` in repository and all callers.
- **Status:** FIXED

### Issue 3: H2 `PageImpl` serialization warning
- **Severity:** Medium
- **Description:** Spring Data warned that serializing `PageImpl` is not supported for stable JSON.
- **Correction:** Added `@EnableSpringDataWebSupport(VIA_DTO)`.
- **Status:** FIXED

### Issue 4: 500 on unmapped routes (trailing slash)
- **Severity:** Medium
- **Description:** `GET /api/v1/alerts/` returned 500 instead of 404.
- **Correction:** Added `NoResourceFoundException` handler → 404.
- **Status:** FIXED

### Issue 5: Geometry not persisted (writeAreaGeometry)
- **Severity:** High
- **Description:** `AlertService.writeAreaGeometry` ran before `saveAndFlush`, so area rows didn't exist yet.
- **Correction:** Changed `save()` to `saveAndFlush()` before writing geometry.
- **Status:** FIXED

### Issue 6: CAP duplicate handling on PostgreSQL
- **Severity:** Medium
- **Description:** Duplicate CAP alerts hit the DB unique constraint before the application-level check, causing `DataIntegrityViolationException` instead of a clean `IntegrationException`.
- **Correction:** Added pre-check in `handleAlert()` + `DataIntegrityViolationException` → 409 handler.
- **Status:** FIXED

### Issue 7: Cancelled alert test failure
- **Severity:** Low
- **Description:** Manual alerts start as DRAFT; `cancelAlert` required ACTIVE→CANCELLED only. Test created DRAFT alerts and tried to cancel.
- **Correction:** Allowed DRAFT/VALIDATED → CANCELLED transitions.
- **Status:** FIXED

### Issue 8: KnowledgePipelineIT cleanup
- **Severity:** Low
- **Description:** Tests used stale data from previous runs; `@BeforeEach` cleanup was missing.
- **Correction:** Added `@BeforeEach` cleanup of all knowledge tables.
- **Status:** FIXED

### Issue 9: `expiredDocumentExcludedFromRetrieval` test
- **Severity:** Low
- **Description:** Expiry date was set on an in-memory object but never persisted before approval.
- **Correction:** Added `updateValidity()` method to `KnowledgeDocumentService` and called it in the test.
- **Status:** FIXED

### Issue 10: pgvector unavailable
- **Severity:** Environment blocker (not a code issue)
- **Description:** No C compiler, no pre-built binary, no package manager support on this Windows PostgreSQL installation.
- **Correction:** Documented honestly. `VectorStore` interface + `InMemoryVectorStore` for testing. No fake claims.
- **Status:** DOCUMENTED (not fixable in this environment)

## 5. Remaining Limitations

| Limitation | Classification | Notes |
|------------|---------------|-------|
| pgvector unavailable | C (environment blocker) | No C compiler, no binary, no package manager |
| No real embedding provider | C (environment blocker) | Requires model selection + verification |
| No OCR | C/D | Image-only PDFs detected but not OCR'd |
| Admin auth is placeholder API key | D (Phase 11) | Full RBAC not implemented |
| Synchronous processing | B (implemented, not async) | Runs in HTTP thread |
| No LLM/RAG answer generation | D (Milestone 4) | Out of scope for M3 |
| No Android app | D (Phase 5) | No Android SDK |
| No admin web UI | D (Phase 11) | Not implemented |
| No offline sync | D (Phase 7) | Not implemented |

## 6. Security Findings

- Admin authentication is a placeholder API key (`X-Admin-Api-Key`). Full identity/RBAC is Phase 11.
- Alert read endpoints are public in the current milestone (locked down in Phase 11).
- File upload validation is robust (extension, MIME, size, path traversal, empty file).
- XXE protection is implemented and tested.
- No credentials in code, YAML, migrations, or docs.
- No document content in logs.
- Uploaded content treated as untrusted data (not executed).

## 7. Test Evidence

### Unit tests (H2 profile)
```
mvn test -Dmaven.compiler.release=22
Tests run: 52, Failures: 0, Errors: 0, Skipped: 0
BUILD SUCCESS
```

### Integration tests (real PostgreSQL 18.6 + PostGIS 3.6.2)
```
mvn test -Dmaven.compiler.release=22 -Dtest=PostgresMigrationIT,PostgisGeoServiceIT,CapLifecycleIT,PostgresPersistenceIT,KnowledgePipelineIT -Dsurefire.failIfNoSpecifiedTests=false
Tests run: 34, Failures: 0, Errors: 0, Skipped: 0
BUILD SUCCESS
```

### Total: 86 automated tests, 0 failures.

## 8. Database Status

| Migration | Description | Status |
|-----------|-------------|--------|
| V1 | initial schema | Applied |
| V2 | postgis spatial | Applied |
| V3 | knowledge management (8 tables) | Applied |
| V4 | knowledge categories seed (9) | Applied |

PostgreSQL 18.6, PostGIS 3.6.2, 17 tables total (9 alert + 8 knowledge).

## 9. API Status

All endpoints listed in API_DOCUMENTATION.md are implemented and verified. OpenAPI/Swagger available
at `/swagger-ui.html`.

## 10. Milestone 4 Readiness

The knowledge retrieval system is safe to use as a foundation for Milestone 4. See
`MILESTONE_4_READINESS_REPORT.md` for details.

## 11. Related Documents

- [MILESTONE_3_COMPLETION_REPORT.md](./MILESTONE_3_COMPLETION_REPORT.md)
- [MILESTONE_4_READINESS_REPORT.md](./MILESTONE_4_READINESS_REPORT.md)
- [IMPLEMENTATION_PLAN_MILESTONE_4.md](./IMPLEMENTATION_PLAN_MILESTONE_4.md)
- [IMPLEMENTATION_STATUS.md](./IMPLEMENTATION_STATUS.md)
- [KNOWN_LIMITATIONS.md](./KNOWN_LIMITATIONS.md)
- [API_DOCUMENTATION.md](./API_DOCUMENTATION.md)
- [TESTING_GUIDE.md](./TESTING_GUIDE.md)
