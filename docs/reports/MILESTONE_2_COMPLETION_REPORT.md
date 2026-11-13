# Milestone 2 Completion Report — PostgreSQL Verification, PostGIS Geographic Intelligence, Complete Alert Lifecycle

## 1. Summary

Milestone 2 completes the alert platform's data layer on **real PostgreSQL 18.6 with PostGIS 3.6.2**,
adds true spatial storage/indexing/matching, completes the alert lifecycle (update, cancel, CAP
update/cancel/references, duplicate handling), and adds new geographic APIs. Milestone 1 functionality
is preserved. All work was independently verified against the actual environment.

**Status: COMPLETE and verified** — with one environment note (pgvector not installed; it belongs to Phase 3).

## 2. Existing Implementation Inspected

The actual Milestone 1 source was inspected (not just the report): POMs, `application*.yml`,
`V1__initial_schema.sql`, entities (`Alert`, `AlertArea`, `AlertHistory`, `AlertSource`, enums),
repositories, services (`AlertService`, `AlertLifecycleService`, `CapIngestionService`), CAP parser,
`GeoJsonUtil`, DTOs, exception handling, controllers, tests, Docker Compose, `.env.example`.

**Material discrepancy found and fixed:** Milestone 1 declared Flyway but it **never actually ran**
(Milestone 1's H2 demo used `ddl-auto: create-drop`, and Flyway was disabled there). In Spring Boot 4,
auto-configuration is split into per-technology modules; `flyway-core` alone does not trigger migrations.
The missing `org.springframework.boot:spring-boot-flyway` module was added, after which Flyway executed
V1 and V2 on PostgreSQL. This is a real correction, not cosmetic.

## 3. Architecture Changes

- Spatial storage added via **native PostGIS columns + JdbcTemplate** rather than Hibernate-Spatial
  entity mapping, so the H2 profile keeps working while PostgreSQL gains real spatial capability.
- A `GeoService` interface with a `PostgisGeoService` (spatial profiles) and a `NoopGeoService`
  (`test` profile) makes the H2/PostgreSQL distinction explicit — H2 reports `spatialEnabled=false`.
- New `GeoPoint`/`GeoCoordinateValidator` centralise coordinate handling and the lat/lon order.

## 4. Files Created

### Main
- `alerts/geo/GeoPoint.java`, `GeoCoordinateValidator.java`, `GeoMatchResult.java`
- `alerts/geo/GeoService.java`, `PostgisGeoService.java`, `NoopGeoService.java`, `AlertAreaGeometryWriter.java`
- `alerts/dto/UpdateAlertRequest.java`, `GeoMatchRequest.java`, `GeoMatchResponse.java`
- `db/migration/V2__postgis_spatial.sql`
- `app/src/test/resources/application-postgres.yml`

### Tests
- `support/PostgresIntegrationTest.java`
- `alerts/PostgresMigrationIT.java` (8)
- `alerts/PostgisGeoServiceIT.java` (13)
- `alerts/CapLifecycleIT.java` (6)
- `alerts/PostgresPersistenceIT.java` (3)
- `alerts/geo/GeoCoordinateValidatorTest.java` (6)

### Docs
- `IMPLEMENTATION_PLAN_MILESTONE_2.md`, `MILESTONE_2_COMPLETION_REPORT.md` (this file)

## 5. Files Modified

- `backend/pom.xml` — Testcontainers BOM
- `backend/app/pom.xml` — `spring-boot-flyway`, Testcontainers deps, surefire/failsafe config
- `alerts/domain/Alert.java` — setters for update
- `alerts/service/AlertService.java` — geometry write, `updateAlert`, `cancelAlert`, `nearby`, `saveAndFlush`
- `alerts/service/CapIngestionService.java` — CAP Alert/Update/Cancel handling, references, duplicate pre-check
- `alerts/service/AlertLifecycleService.java` — allow DRAFT/VALIDATED → CANCELLED
- `alerts/api/AlertController.java` — `PUT /{id}`, `POST /{id}/cancel`, `GET /nearby`, `POST /geo/match`
- `common/error/GlobalExceptionHandler.java` — `DataIntegrityViolationException` → 409
- `alerts/geo/GeoJsonUtil.java` — `parseCircleGeoJson`
- `application-dev.yml` — default port 5432
- `alerts/api/AlertApiIntegrationTest.java` — new endpoint tests
- `alerts/service/AlertLifecycleServiceTest.java` — new transitions

## 6. Database Migrations

| Version | Description | Applied |
|---------|-------------|---------|
| V1 | initial schema | Yes |
| V2 | postgis spatial | Yes |

`V2__postgis_spatial.sql` adds `polygon geometry(Geometry,4326)`, `circle_center geometry(Point,4326)`,
`circle_radius_m double precision`; backfills from preserved GeoJSON text; creates GiST indexes
`idx_alert_areas_polygon_gist`, `idx_alert_areas_circle_center_gist`; adds SRID/radius CHECK constraints.
Original `polygon_geojson`/`circle_geojson` text columns are **preserved** (nothing dropped).
V1 was never edited.

## 7. PostgreSQL Verification (actual)

- Server: **PostgreSQL 18.6** on `localhost:5432` (service `postgresql-x64-18`).
- Dedicated role `sachetsaarthi` + database `sachetsaarthi` (password only in uncommitted `.env`).
- Flyway log: `Successfully validated 2 migrations`; `Current version of schema "public": 2`.
- Schema objects verified by query (tables, PK/FK, unique constraint `uq_alerts_sender_identifier`,
  indexes).
- Persistence across **backend restart** verified (see §15).
- **H2 was not used as PostgreSQL proof.** PostgreSQL tests run against the real server via the
  `postgres` profile.

## 8. PostGIS Verification (actual)

- `SELECT PostGIS_Full_Version();` → `POSTGIS="3.6.2 3.6.2" ... GEOS="3.14.1"`.
- `pg_extension` → `postgis v3.6.2`.
- `alert_areas` has `polygon :: geometry`, `circle_center :: geometry`, `circle_radius_m :: float8`
  (plus preserved text columns).
- GiST indexes present: `idx_alert_areas_polygon_gist`, `idx_alert_areas_circle_center_gist`.
- Startup log: `Hibernate Spatial integration enabled: true`.
- pgvector: **not available** on this installation (noted for Phase 3).

## 9. Spatial Operations Implemented

| Operation | Function | Boundary behaviour |
|-----------|----------|--------------------|
| Point in polygon | `ST_Covers(polygon, point)` | Boundary points count as **inside** |
| Point in circle | `ST_DWithin(circle_center::geography, point::geography, radius_m)` | Points exactly at radius count as **inside** |
| Active-alert match | Join + status/effective/expiry filters | EXPIRED/CANCELLED/DRAFT and future-effective excluded |

Circles are stored as centre + radius in metres (not polygons), preserving the original CAP circle text.

## 10. Alert Lifecycle Improvements

- `PUT /api/v1/alerts/{id}` update (headline, description, instruction, severity, urgency, certainty, times).
- `POST /api/v1/alerts/{id}/cancel` cancellation (terminal; excluded from active/geo results).
- CAP `msgType` dispatch: **Alert** (create, reject duplicates), **Update** (apply to referenced alert),
  **Cancel** (cancel referenced alert).
- CAP `<references>` ("sender,identifier,sent") resolved to the referenced alert; unresolvable updates
  still create a traceable record rather than failing silently.
- Duplicate handling: application-level pre-check **and** DB unique constraint (409 via handler).
- Expiry: scheduled job + read-model flag; geographic queries filter by status/time in SQL.

## 11. API Changes

| Method | Endpoint | Status |
|--------|----------|--------|
| PUT | `/api/v1/alerts/{id}` | New (admin) |
| POST | `/api/v1/alerts/{id}/cancel` | New (admin) |
| GET | `/api/v1/alerts/nearby?latitude&longitude` | New |
| POST | `/api/v1/alerts/geo/match` | New |
| GET/POST | existing alert endpoints | Preserved |

Additive only; no Milestone 1 endpoint removed or renamed.

## 12. Security Improvements

- New endpoints validated (Bean Validation; coordinate range checks → 400).
- `DataIntegrityViolationException` → 409 with no SQL/internal leakage.
- No credentials in code, YAML, migrations, or docs; real password only in git-ignored `.env`.
- Existing XXE protection and admin API-key gate preserved.

## 13. Tests Executed

```powershell
# Unit (H2)
mvn test "-Dmaven.compiler.release=22"

# Integration (real PostgreSQL + PostGIS)
mvn test "-Dmaven.compiler.release=22" `
  "-Dtest=PostgresMigrationIT,PostgisGeoServiceIT,CapLifecycleIT,PostgresPersistenceIT" `
  "-Dsurefire.failIfNoSpecifiedTests=false"
```

## 14. Actual Test Results

**Unit (H2 profile): 52 tests, 0 failures.**

| Test class | Tests |
|------------|-------|
| AlertApiIntegrationTest | 17 |
| CapXmlParserTest | 5 |
| SecureXmlParserTest | 7 |
| GeoCoordinateValidatorTest | 6 |
| GeoJsonUtilTest | 9 |
| AlertLifecycleServiceTest | 8 |

**Integration (real PostgreSQL 18.6 + PostGIS 3.6.2): 30 tests, 0 failures.**

| Test class | Tests |
|------------|-------|
| PostgresMigrationIT | 8 |
| PostgisGeoServiceIT | 13 |
| CapLifecycleIT | 6 |
| PostgresPersistenceIT | 3 |

**Total: 82 automated tests, 0 failures.**

## 15. Independent Verification Evidence

Commands and **actual** outputs:

**Flyway on PostgreSQL (startup log):**
```
Database: jdbc:postgresql://localhost:5432/sachetsaarthi (PostgreSQL 18.6)
Successfully validated 2 migrations
Current version of schema "public": 2
Schema "public" is up to date. No migration necessary.
HHH80000001: Hibernate Spatial integration enabled: true
```

**PostGIS version:**
```
POSTGIS="3.6.2 3.6.2" [EXTENSION] PGSQL="180" GEOS="3.14.1dev-CAPI-1.20.4" ...
```

**Schema / extension / indexes:**
```
postgis v3.6.2
circle_center :: geometry   polygon :: geometry   circle_radius_m :: float8
idx_alert_areas_polygon_gist   idx_alert_areas_circle_center_gist
flyway: 1 | initial schema | true ;  2 | postgis spatial | true
```

**Live HTTP demonstration (backend on real PostgreSQL, port 8080):**
| Step | Request | Actual result |
|------|---------|---------------|
| Health | `GET /api/v1/health` | 200 `{"status":"UP"}` |
| Create manual alert (polygon+circle) | `POST /api/v1/alerts/manual` | 201 |
| Geometry persisted | SQL `ST_SRID` | polygon_srid=4326, circle_srid=4326, radius_m=10000 |
| Nearby inside | `GET /nearby?lat=25.25&lon=85.25` | 200, matchCount=1, spatialEnabled=true, POLYGON |
| Nearby outside | `GET /nearby?lat=26.5&lon=86.5` | 200, matchCount=0 |
| Geo match POST | `POST /geo/match {25.30,85.30}` | 200, matchCount=1 |
| Invalid latitude | `GET /nearby?lat=91` | 400 |
| Update | `PUT /{id}` | 200, headline changed, severity EXTREME, messageType UPDATE |
| History | `GET /{id}/history` | 200, 2 entries |
| Cancel | `POST /{id}/cancel` | 200, status CANCELLED |
| Nearby after cancel | `GET /nearby` | 200, matchCount=0 |
| **Restart persistence** | restart → `GET /api/v1/alerts` | totalElements=2 (unchanged) |
| Retrieve pre-restart alert | `GET /{id}` | 200, M2-RESTART-001 |
| Geometry after restart | SQL | alerts=2, areas_with_polygon=1, areas_with_circle=1 |

## 16. Known Limitations

- Admin auth remains a placeholder API key (full identity/RBAC is Phase 11).
- pgvector is not installed on this PostgreSQL instance; vector/RAG storage is Phase 3.
- Testcontainers support is wired but was not executed (Docker daemon unavailable); the local
  PostgreSQL IT path is the verified one.
- Geographic matching returns alert metadata only (no shelter/route claims — per Rule 5).

## 17. Blocked Tasks

- **Docker / Testcontainers execution:** Docker daemon not running. Not required — local PostgreSQL
  integration tests provide the real-database evidence. Documented alternative in LOCAL_SETUP_GUIDE.md.
- **pgvector:** not available in this PostgreSQL build (no `vector.control`). Required for Phase 3;
  a compatible distribution or the pgvector extension must be installed then.

## 18. Instructions to Run

```powershell
# 1. Ensure PostgreSQL service + PostGIS (already enabled in 'sachetsaarthi' DB)
# 2. backend/.env points DB_URL to jdbc:postgresql://localhost:5432/sachetsaarthi
cd backend
$env:JAVA_HOME = "C:\Program Files\Java\jdk-22"

# Run (dev profile → PostgreSQL)
mvn -pl app spring-boot:run "-Dmaven.compiler.release=22"

# Unit tests
mvn test "-Dmaven.compiler.release=22"

# Integration tests (set DB_* env vars)
mvn test "-Dmaven.compiler.release=22" "-Dtest=*IT" "-Dsurefire.failIfNoSpecifiedTests=false"
```

## 19. Final Acceptance Checklist

| # | Criterion | Status |
|---|-----------|--------|
| 1 | Milestone 1 functionality still works | ✅ 52 unit tests pass |
| 2 | PostgreSQL actually running and tested | ✅ 18.6, integration tests |
| 3 | Flyway works against PostgreSQL | ✅ V1+V2 applied |
| 4 | Data persists across restart | ✅ verified live |
| 5 | PostGIS actually enabled | ✅ 3.6.2 |
| 6 | Geographic data in spatial columns | ✅ geometry columns |
| 7 | Spatial indexes exist and verified | ✅ 2 GiST indexes |
| 8 | Polygon matching works | ✅ inside/outside/boundary |
| 9 | Circle matching works | ✅ inside/outside/radius edge |
| 10 | Boundary cases tested | ✅ covered |
| 11 | Alert update and cancellation work | ✅ verified live |
| 12 | CAP references handled | ✅ update/cancel by reference |
| 13 | Duplicate processing controlled | ✅ app + DB constraint |
| 14 | Expired/cancelled excluded from active | ✅ verified in SQL + HTTP |
| 15 | Regression tests pass | ✅ |
| 16 | PostgreSQL/PostGIS integration tests pass | ✅ 30 |
| 17 | Documentation updated | ✅ |
| 18 | Independent verification evidence | ✅ §15 |

## 20. Evidence Classification

**A. Implemented and tested.** PostgreSQL/V1+V2 migrations; PostGIS storage + GiST indexes; polygon and
circle matching incl. boundary; status/expiry filtering; alert update/cancel; CAP update/cancel/references;
duplicate handling; restart persistence; new APIs; 82 automated tests.

**B. Implemented but not fully validated.** Testcontainers IT wiring (compiled, not executed — Docker off).

**C. Blocked by environment or external dependency.** Docker/Testcontainers execution; pgvector availability.

**D. Not implemented.** RAG/AI engine, conversation, safety engine, voice, Android app, admin UI,
offline sync (later milestones; explicitly out of scope here).

## 21. Related Documents

- [IMPLEMENTATION_PLAN_MILESTONE_2.md](./IMPLEMENTATION_PLAN_MILESTONE_2.md)
- [IMPLEMENTATION_STATUS.md](./IMPLEMENTATION_STATUS.md)
- [docs/backend/DATABASE_DESIGN.md](./docs/backend/DATABASE_DESIGN.md)
- [docs/location/GIS_AND_LOCATION.md](./docs/location/GIS_AND_LOCATION.md)
- [docs/alerts/ALERT_LIFECYCLE.md](./docs/alerts/ALERT_LIFECYCLE.md)
- [BACKEND_SETUP.md](./BACKEND_SETUP.md)
- [LOCAL_SETUP_GUIDE.md](./LOCAL_SETUP_GUIDE.md)
