# Implementation Plan — Milestone 1

## 1. Document Title

Implementation Plan — Milestone 1: Alert Ingestion Backend

## 2. Purpose

This document presents the concrete plan for Milestone 1 (Phases 1–2 combined): a working alert ingestion backend. It lists files, dependencies, database changes, APIs, tests, risks, and acceptance criteria.

## 3. Scope

Milestone 1 delivers:
- Working Spring Boot 4.1.2 backend (Java 22 build, Java 25 target).
- PostgreSQL connectivity (PostGIS + pgvector).
- Flyway migrations + initial schema.
- Health endpoint.
- Manual alert creation API.
- CAP XML ingestion API.
- Common normalized alert model.
- Alert retrieval API, expiry handling, validation, secure XML parsing.
- Unit + integration tests, Postman collection, setup documentation.

## 4. Verified Dependency Versions

| Dependency | Version | Source |
|------------|---------|--------|
| Java (target) | 25 LTS | DEPENDENCY_POLICY.md |
| Java (build env) | 22.0.2 | Local environment (compatible) |
| Spring Boot | 4.1.2 | spring.io — current stable |
| Spring AI | 2.0.2 | spring.io — current (Phase 3+) |
| PostgreSQL | 16+ | To be provisioned via Docker |
| PostGIS | Bundled with `postgis/postgis` image | |
| pgvector | Provisioned with DB | |
| Flyway | Managed by Spring Boot | |
| Maven | 3.9.9 (local) | |
| JUnit | 5.x | Managed by Spring Boot |

## 5. Modules to Implement (Milestone 1)

| Module | Contents |
|--------|----------|
| common | Error responses, global exception handler, base entities |
| config | OpenAPI config, CORS, Jackson, JPA config |
| security | Security config (permit health; API key/basic for admin endpoints scaffold) |
| alerts | Alert entity, NormalizedAlert model, lifecycle, repositories, services, controllers, DTOs |
| alerts.adapter | AlertAdapter interface, ManualAlertAdapter, CapXmlAdapter |
| alerts.cap | CAP 1.2 XML parser (XXE-safe), CAP model, validator |
| audit | Audit event entity + service (minimal for Milestone 1) |

## 6. Database Changes (Flyway V1)

Initial schema for Milestone 1:
- `alert_sources`
- `alerts`
- `alert_areas`
- `alert_instructions`
- `alert_references`
- `alert_history`
- `audit_events`

PostGIS geometry columns for `alert_areas` (polygon, circle). pgvector columns deferred to Phase 3.

## 7. APIs (Milestone 1)

| Method | Endpoint | Auth | Purpose |
|--------|----------|------|---------|
| GET | `/api/v1/health` | Public | Health check |
| POST | `/api/v1/alerts/manual` | Admin | Create manual alert |
| POST | `/api/v1/alerts/cap` | Admin | Ingest CAP XML |
| GET | `/api/v1/alerts` | Auth | List alerts |
| GET | `/api/v1/alerts/{alertId}` | Auth | Get alert |
| PUT | `/api/v1/alerts/{alertId}` | Admin | Update alert |
| POST | `/api/v1/alerts/{alertId}/cancel` | Admin | Cancel alert |

## 8. Tests (Milestone 1)

- Unit: CAP parser (valid, malformed, XXE), normalization, lifecycle transitions, expiry.
- Integration: manual alert create/retrieve, CAP ingest, invalid CAP rejection, expired alert detection, API validation errors.
- Repository: alert persistence, area persistence.

## 9. Risks

| Risk | Mitigation |
|------|------------|
| PostgreSQL unavailable | Provide H2-based test config; document Docker/native setup |
| PostGIS/pgvector image unavailability | Use `postgis/postgis` image; pgvector for Phase 3 |
| Java 25 not installed | Build on Java 22 (verified compatible) |
| CAP schema complexity | Implement core CAP 1.2 fields; validate strictly |

## 10. Acceptance Criteria

- Backend builds with `mvn clean install`.
- Backend starts and connects to PostgreSQL.
- Flyway migrations execute.
- Health endpoint responds.
- Manual flood alert can be created and retrieved.
- Valid CAP XML ingested and normalized; original payload preserved.
- Invalid/malicious CAP XML rejected safely.
- Expired alert identified correctly.
- All automated tests pass.

## 11. Related Documents

- [IMPLEMENTATION_STATUS.md](./IMPLEMENTATION_STATUS.md)
- [DEVELOPMENT_ROADMAP.md](./DEVELOPMENT_ROADMAP.md)
- [DEPENDENCY_POLICY.md](./DEPENDENCY_POLICY.md)
- [docs/backend/DATABASE_DESIGN.md](./docs/backend/DATABASE_DESIGN.md)
- [docs/backend/API_DESIGN.md](./docs/backend/API_DESIGN.md)
- [docs/alerts/CAP_INTEGRATION.md](./docs/alerts/CAP_INTEGRATION.md)
