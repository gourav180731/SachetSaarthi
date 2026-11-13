# Implementation Plan — Milestone 2

## 1. Document Title

Implementation Plan — Milestone 2: PostgreSQL Verification, PostGIS Geographic Intelligence, and Complete Alert Lifecycle

## 2. Purpose

Plan the second milestone: prove PostgreSQL compatibility for real (not just H2), implement true
PostGIS spatial storage/indexing/matching, complete the alert lifecycle (update, cancel, CAP
references, duplicate handling), and independently verify everything against the actual environment.

This is a continuation of the Milestone 1 codebase. All working Milestone 1 functionality is preserved.

## 3. Environment Findings (verified, not assumed)

| Item | Finding |
|------|---------|
| PostgreSQL | **18.6 installed and running** as Windows service `postgresql-x64-18`, listening on **5432** |
| psql | `C:\Program Files\PostgreSQL\18\bin\psql.exe` |
| pgAdmin 4 | Installed at `C:\Program Files\PostgreSQL\18\pgAdmin 4\` |
| Auth | `postgres` role connects with the supplied password over localhost/TCP |
| PostGIS | **Available 3.6.2** (postgis.control present); enabled in the new `sachetsaarthi` DB |
| pgvector | **Not available** (no vector.control, not in `pg_available_extensions`) — relevant only to Phase 3, noted |
| Existing DBs | `postgres`, `trai_audit`, `turant`, `SACHET_AI` — **left untouched** |
| New role/db | `sachetsaarthi` role + `sachetsaarthi` database created with PostGIS enabled |

**Credential handling:** The pgAdmin master password and the PostgreSQL role password are distinct.
A dedicated `sachetsaarthi` role was created with its own password. Real passwords live only in the
uncommitted `backend/.env` (git-ignored). Documentation and code contain placeholders only.

## 4. Scope

### 4.1 PostgreSQL verification
- Point the `dev` profile at the real local instance (port 5432).
- Run Flyway V1 against PostgreSQL; verify tables, PKs, FKs, unique constraints, indexes.
- Verify insert/update/retrieve/pagination/transaction rollback.
- Verify persistence across backend restart.
- Add a `postgres` Testcontainers profile **and** a documented local-PostgreSQL alternative.

### 4.2 PostGIS implementation
- Flyway V2: add `geometry(Geometry,4326)` columns to `alert_areas` (polygon, circle-point) plus a
  numeric `circle_radius_m`; backfill from existing GeoJSON text; keep GeoJSON for preservation.
- GiST spatial indexes on geometry columns; verify in `pg_indexes`.
- Circle modelled as centre `Point` + radius in metres (geography-accurate via `ST_DWithin`/`ST_Buffer`),
  not as a naive polygon. Original CAP circle text preserved.
- Point-in-polygon (ST_Covers vs ST_Contains — boundary documented), point-in-circle (ST_DWithin),
  validation, and geographic alert matching.

### 4.3 Geographic intelligence engine
- `GeoService` (Postgres/PostGIS-backed) behind an interface so H2 tests still run.
- Validate coordinates; reject out-of-range.
- `nearby(lat, lon)`: return active, effective, non-expired alerts whose areas contain the point.
- Respect status (exclude EXPIRED/CANCELLED/DRAFT) and effective/expiry windows.

### 4.4 Complete alert lifecycle
- Update (`PUT`), Cancel (`POST /cancel`), Expire (scheduled, idempotent) — using existing status model.
- CAP `Update` and `Cancel` msgType handling: associate with referenced alert; do not create unrelated alerts.
- CAP `<references>` validation and persistence into `alert_references`.
- Duplicate handling: unique (sender, identifier); legitimate updates via references are not rejected.

### 4.5 API
- `GET /api/v1/alerts/nearby?latitude&longitude`
- `POST /api/v1/alerts/geo/match`
- `PUT /api/v1/alerts/{id}` (admin)
- `POST /api/v1/alerts/{id}/cancel` (admin)
- Existing endpoints preserved.

## 5. Affected Files

### New (backend)
- `alerts/geo/` — `GeoService` (interface), `PostgisGeoService`, `GeoPoint`, `GeoMatchResult`
- `alerts/dto/` — `UpdateAlertRequest`, `GeoMatchRequest`, `GeoMatchResponse`
- `alerts/repository/` — spatial query methods
- `db/migration/V2__postgis_spatial.sql`
- Tests — `PostgisGeoServiceIT`, `AlertLifecycleIT`, `PostgresMigrationIT`, spatial unit tests
- `application-postgres.yml`

### Modified (backend)
- `alerts/domain/AlertArea.java` — geometry columns (Hibernate Spatial)
- `alerts/service/AlertService.java` — update/cancel + geo-backed nearby
- `alerts/service/CapIngestionService.java` — update/cancel/reference handling
- `alerts/api/AlertController.java` — new endpoints
- `alerts/repository/AlertRepository.java`
- `application-dev.yml` — port 5432 default

### Database
- New Flyway migration `V2__postgis_spatial.sql` (V1 is already applied; never edited).

## 6. Risks

| Risk | Mitigation |
|------|-----------|
| Hibernate Spatial/PostGIS mapping complexity | Keep geometry as native columns; use JPQL native queries for spatial ops |
| H2 vs PostGIS divergence | Spatial integration tests run on real PostgreSQL; unit tests stay on H2 |
| Existing GeoJSON data loss | Keep original GeoJSON columns; backfill; validate before conversion |
| Testcontainers unavailable (Docker off) | Provide local-PostgreSQL IT profile using the running instance |
| Breaking Milestone 1 APIs | Additive changes only; regression suite re-run |
| Coordinate order confusion | Document lon/lat vs lat/lon; centralise conversion in one util |

## 7. Dependencies

- PostgreSQL 18 (running) + PostGIS 3.6.2 (enabled).
- Hibernate Spatial (already in POM).
- Testcontainers PostgreSQL (to be added, optional when Docker unavailable).

## 8. Acceptance Criteria

1. Milestone 1 tests still pass.
2. Flyway V1+V2 apply to real PostgreSQL.
3. Data persists across restart.
4. PostGIS extension verified by query.
5. Spatial columns + GiST indexes verified by query.
6. Point-in-polygon works (inside/outside/boundary tested).
7. Circle matching works (inside/outside/radius edge tested).
8. Alert update and cancellation work.
9. CAP update/cancel/references handled.
10. Duplicates controlled without rejecting legitimate updates.
11. Expired/cancelled alerts excluded from active results.
12. PostgreSQL + PostGIS integration tests execute and pass.
13. Documentation updated.
14. Independent verification evidence included.

## 9. Related Documents

- [IMPLEMENTATION_STATUS.md](./IMPLEMENTATION_STATUS.md)
- [MILESTONE_1_COMPLETION_REPORT.md](./MILESTONE_1_COMPLETION_REPORT.md)
- [docs/backend/DATABASE_DESIGN.md](./docs/backend/DATABASE_DESIGN.md)
- [docs/location/GIS_AND_LOCATION.md](./docs/location/GIS_AND_LOCATION.md)
- [docs/alerts/ALERT_LIFECYCLE.md](./docs/alerts/ALERT_LIFECYCLE.md)
- [docs/alerts/CAP_INTEGRATION.md](./docs/alerts/CAP_INTEGRATION.md)
