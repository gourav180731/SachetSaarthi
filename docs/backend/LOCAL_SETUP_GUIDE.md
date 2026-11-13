# Local Setup Guide — SachetSaarthi

## 1. Purpose

End-to-end local setup for the SachetSaarthi backend (Milestone 1). For backend specifics see
[BACKEND_SETUP.md](./BACKEND_SETUP.md).

## 2. What exists today

- `backend/` — Spring Boot 4.1.2 modular monolith (Java; target Java 25, verified on Java 22).
- Alert ingestion: manual + CAP 1.2 XML, normalized model, lifecycle, expiry.
- 37 automated tests (unit + integration).

Android app, admin UI, RAG, and voice are later phases (see [DEVELOPMENT_ROADMAP.md](./DEVELOPMENT_ROADMAP.md)).

## 3. Two ways to run the backend

### 3.1 With PostgreSQL + PostGIS (recommended, and the verified path)

PostgreSQL 18 with PostGIS 3.6 is already installed locally and the `sachetsaarthi` database is
prepared. Set credentials from `backend/.env` (copy from `.env.example` if missing):

```powershell
cd backend
$env:JAVA_HOME = "C:\Program Files\Java\jdk-22"
$env:DB_URL = "jdbc:postgresql://localhost:5432/sachetsaarthi"
$env:DB_USERNAME = "sachetsaarthi"
$env:DB_PASSWORD = "<from backend/.env>"
mvn -pl app spring-boot:run "-Dmaven.compiler.release=22"
```

Flyway applies V1 and V2 automatically. PostGIS is enabled in the database.

### Preparing PostgreSQL + PostGIS from scratch

```sql
-- Run as a superuser (e.g. postgres) in psql or pgAdmin:
CREATE ROLE sachetsaarthi WITH LOGIN PASSWORD '<strong-local-password>';
CREATE DATABASE sachetsaarthi OWNER sachetsaarthi;
\c sachetsaarthi
CREATE EXTENSION IF NOT EXISTS postgis;
SELECT PostGIS_Full_Version();
```

**pgAdmin connection:** register a server — host `localhost`, port `5432`, maintenance DB
`sachetsaarthi`, username `sachetsaarthi`, password from your `.env`. Note: the pgAdmin *master*
password is separate from the PostgreSQL *role* password.

### 3.2 Without PostgreSQL (quick demo only) — H2 profile

```powershell
cd backend
$env:JAVA_HOME = "C:\Program Files\Java\jdk-22"
mvn -pl app spring-boot:run "-Dmaven.compiler.release=22" "-Dspring-boot.run.profiles=h2"
```

H2 does **not** provide PostGIS; `/api/v1/alerts/nearby` returns `spatialEnabled=false`.

## 4. Verify the running app

```powershell
# Health
curl http://localhost:8080/api/v1/health

# Create a manual flood alert (admin key required)
curl -X POST http://localhost:8080/api/v1/alerts/manual `
  -H "Content-Type: application/json" `
  -H "X-Admin-Api-Key: dev-admin-key-change-me" `
  -d "{\"identifier\":\"FLOOD-001\",\"sender\":\"admin@example.gov.in\",\"event\":\"Flood\",\"urgency\":\"IMMEDIATE\",\"severity\":\"SEVERE\",\"certainty\":\"LIKELY\",\"effectiveTime\":\"2026-07-01T10:00:00Z\",\"expiryTime\":\"2030-07-02T10:00:00Z\",\"headline\":\"Flood warning\",\"description\":\"Flooding expected.\",\"language\":\"en-IN\",\"areas\":[]}"

# List alerts
curl http://localhost:8080/api/v1/alerts
```

See `backend/samples/` for a ready-to-use CAP XML file and Postman collection.

## 5. Run the tests

```powershell
cd backend
mvn test "-Dmaven.compiler.release=22"     # 37 tests, H2, no DB required
```

## 6. Verified in this environment

- Java 22.0.2, Maven 3.9.9.
- `mvn test` → 37 tests, 0 failures (BUILD SUCCESS).
- Backend boots and serves endpoints (H2 profile).

## 7. Known local-environment notes

| Environment | Note |
|-------------|------|
| Java | Docs target Java 25; verified on Java 22 (Spring Boot 4.1.2 supports 17–27). Use `-Dmaven.compiler.release=<n>` if not on 25. |
| Docker | May need to be started manually (Docker Desktop). If unavailable, use the H2 profile. |
| PostgreSQL | Not installed by default; provided via `docker compose`. |
| Android SDK | Not installed; deferred to Phase 8. |

## 8. Related Documents

- [BACKEND_SETUP.md](./BACKEND_SETUP.md)
- [IMPLEMENTATION_STATUS.md](./IMPLEMENTATION_STATUS.md)
- [IMPLEMENTATION_PLAN_MILESTONE_1.md](./IMPLEMENTATION_PLAN_MILESTONE_1.md)
