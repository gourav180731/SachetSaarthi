# Testing Guide — SachetSaarthi

## 1. Purpose

How to run the test suites and what each covers. Test counts reflect **Milestone 5 (148 tests)**.

## 2. Test Categories

| Category | Profile | DB | Count | Requires PostgreSQL |
|----------|---------|----|-------|---------------------|
| Unit / H2 integration (M1, M2, M3, M4, M5) | `test` | H2 | 118 | No |
| PostgreSQL + PostGIS integration | `postgres` | Real PostgreSQL 18 + PostGIS 3.6 | 30 | Yes |

See [CONVERSATION_TESTING_GUIDE.md](./CONVERSATION_TESTING_GUIDE.md) and [AI_TESTING_GUIDE.md](./AI_TESTING_GUIDE.md) for detailed test specifications, fixtures, and synthetic data policies.

**H2 is not proof of PostgreSQL compatibility.** Only the `postgres`-profile tests verify the real database.

## 3. Run Full Automated Test Suite (148 Tests)

```powershell
cd backend
$env:JAVA_HOME = "C:\Program Files\Java\jdk-22"
mvn test "-Dmaven.compiler.release=22"
```

Covers:
- **Milestone 1 & 2 (44 tests):** CAP 1.2 parsing, XXE prevention, coordinate validation, alert lifecycle state machine, PostGIS spatial queries, nearby alerts.
- **Milestone 3 (17 tests):** Document upload, PDF/DOCX/TXT/Markdown text extraction, sentence-aware chunking, approval workflow, document expiration.
- **Milestone 4 (48 tests):** Question processing, Devanagari Unicode preservation, heuristic language detection (English/Hindi/Maithili), 17 emergency intents, alert context resolution, context boundary framing, Ollama local generation (`qwen2.5:3b`), system prompt leakage scanning, citation validation, end-to-end multi-intent demonstration.
- **Milestone 5 (39 tests):** Conversation sessions, zero-knowledge ownership tokens, cross-session security isolation, message history ordering, context summarization, vulnerability tracking (children, elderly, mobility), citizen corrections, topic switching, alert expiry revalidation, and 16-step end-to-end multi-turn demonstration.

## 4. Run Milestone 5 Conversation Tests Only

```powershell
cd backend
mvn test "-Dmaven.compiler.release=22" "-Dtest=*Conversation*" "-Dsurefire.failIfNoSpecifiedTests=false"
```

## 5. Run Milestone 4 AI Tests Only

```powershell
cd backend
mvn test "-Dmaven.compiler.release=22" `
  "-Dtest=*Ai*,*Rag*,*Llm*,*Question*,*Language*,*Intent*,*ContextAssembler*,*ResponseValidator*" `
  "-Dsurefire.failIfNoSpecifiedTests=false"
```

## 6. Run Integration Tests (PostgreSQL + PostGIS)

Prereqs: PostgreSQL running with PostGIS; `sachetsaarthi` database and role; set credentials.

```powershell
$env:DB_URL = "jdbc:postgresql://localhost:5432/sachetsaarthi"
$env:DB_USERNAME = "sachetsaarthi"
$env:DB_PASSWORD = "<from backend/.env>"
mvn test "-Dmaven.compiler.release=22" `
  "-Dtest=PostgresMigrationIT,PostgisGeoServiceIT,CapLifecycleIT,PostgresPersistenceIT" `
  "-Dsurefire.failIfNoSpecifiedTests=false"
```

Covers:
- **PostgresMigrationIT** — Flyway applied, tables, PK/FK/unique constraints, PostGIS extension,
  spatial columns, GiST indexes, SRID checks.
- **PostgisGeoServiceIT** — geometry persistence, polygon inside/outside/boundary, circle
  inside/outside/radius edge, status/expiry filtering, overlapping alerts, update persistence.
- **CapLifecycleIT** — CAP Alert/Update/Cancel, references, duplicates, payload preservation.
- **PostgresPersistenceIT** — insert/retrieve/pagination, unique constraint, transaction rollback.

> Integration tests write to the shared `sachetsaarthi` database and clean their own rows in `@BeforeEach`.
> Do not point them at a database whose data you cannot afford to have test rows removed from.

## 7. Testcontainers (optional)

`spring-boot-testcontainers` and `org.testcontainers:postgresql` are on the test classpath. If Docker
is available, Testcontainers can supply a disposable PostgreSQL+PostGIS instance. Not executed in this
environment (Docker daemon unavailable); the local-PostgreSQL path is the verified one.

## 8. Test Data Policy

Synthetic data only (see [docs/testing/TEST_DATA_POLICY.md](./docs/testing/TEST_DATA_POLICY.md)).
No real citizen or government data.

## 9. Related Documents

- [CONVERSATION_TESTING_GUIDE.md](./CONVERSATION_TESTING_GUIDE.md)
- [AI_TESTING_GUIDE.md](./AI_TESTING_GUIDE.md)
- [docs/testing/TESTING_STRATEGY.md](./docs/testing/TESTING_STRATEGY.md)
- [MILESTONE_5_COMPLETION_REPORT.md](./MILESTONE_5_COMPLETION_REPORT.md)
- [BACKEND_SETUP.md](./BACKEND_SETUP.md)
