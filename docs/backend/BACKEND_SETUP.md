# Backend Setup — SachetSaarthi

## 1. Purpose

How to build and run the SachetSaarthi backend locally.

## 2. Prerequisites

| Tool | Version | Notes |
|------|---------|-------|
| JDK | 25 LTS (target) or any Java 17–27 | Spring Boot 4.1.2 supports Java 17–27. This repo was developed/verified on Java 22. |
| Maven | 3.6.3+ | Verified with 3.9.9 |
| PostgreSQL | 16+ with PostGIS | Provided via Docker (`postgis/postgis`) or native install |
| Docker | Optional | If unavailable, install PostgreSQL natively |

## 3. Java version note (IMPORTANT)

`DEPENDENCY_POLICY.md` targets **Java 25 LTS**. If your machine has a different compatible JDK
(Spring Boot 4.1.2 supports Java 17–27), pass the release explicitly:

```powershell
mvn clean test "-Dmaven.compiler.release=22"     # example for JDK 22
```

For JDK 25, the default build works with no override:

```powershell
mvn clean test
```

Set `JAVA_HOME` to the JDK you want to use, e.g.:

```powershell
$env:JAVA_HOME = "C:\Program Files\Java\jdk-22"
```

## 4. Database setup

### Option A — Docker (recommended)

```powershell
cd backend
docker compose up -d
```

This starts PostgreSQL 16 + PostGIS on host port **5433** (to avoid clashing with a native
PostgreSQL on 5432), with database/user/password all `sachetsaarthi`.

### Option B — Native PostgreSQL

1. Install PostgreSQL 16+ and PostGIS.
2. Create the database and user:

```sql
CREATE USER sachetsaarthi WITH PASSWORD 'sachetsaarthi';
CREATE DATABASE sachetsaarthi OWNER sachetsaarthi;
\c sachetsaarthi
CREATE EXTENSION IF NOT EXISTS postgis;
```

3. Point the app at it via environment variables (see section 5).

## 5. Configuration

Copy `.env.example` to `.env` (do not commit `.env`) and adjust:

```
DB_URL=jdbc:postgresql://localhost:5433/sachetsaarthi
DB_USERNAME=sachetsaarthi
DB_PASSWORD=sachetsaarthi
SACHET_ADMIN_API_KEY=dev-admin-key-change-me
```

Configuration precedence: environment variables > `application-dev.yml` defaults.

## 6. Build and run

```powershell
cd backend
$env:JAVA_HOME = "C:\Program Files\Java\jdk-22"

# Build + test (Java 22 example)
mvn clean install "-Dmaven.compiler.release=22"

# Run the application (dev profile, PostgreSQL)
mvn -pl app spring-boot:run "-Dmaven.compiler.release=22"
```

The API is served at `http://localhost:8080`.

## 7. Verify

```powershell
curl http://localhost:8080/api/v1/health
# {"status":"UP","service":"sachetsaarthi","timestamp":"..."}
```

Swagger UI: `http://localhost:8080/swagger-ui.html`
OpenAPI JSON: `http://localhost:8080/api-docs`

## 8. Run tests

Tests use the `test` profile (H2 in-memory), so **no database is required**:

```powershell
mvn test "-Dmaven.compiler.release=22"
```

## 9. Relevant endpoints (Milestone 1)

| Method | Endpoint | Auth |
|--------|----------|------|
| GET | `/api/v1/health` | Public |
| POST | `/api/v1/alerts/manual` | `X-Admin-Api-Key` |
| POST | `/api/v1/alerts/cap` | `X-Admin-Api-Key` |
| GET | `/api/v1/alerts` | Public (Milestone 1) |
| GET | `/api/v1/alerts/{id}` | Public (Milestone 1) |
| GET | `/api/v1/alerts/{id}/history` | Public (Milestone 1) |

## 9. Solving Common Problems

### Flyway / schema
- **PostgreSQL**: Flyway runs automatically on startup (profile `dev`). Migrations must be sequential; never edit an applied migration.
- **H2 (`test`/`h2` profiles)**: Flyway is disabled; Hibernate manages the schema. H2 is **not** proof of PostgreSQL compatibility.

### PostgreSQL connection
- Start the PostgreSQL service (`postgresql-x64-18`) or `docker compose up -d`.
- Default dev connection: `jdbc:postgresql://localhost:5432/sachetsaarthi` (overridable via `DB_URL`).

### PostGIS
- PostGIS must be enabled in the target database: `CREATE EXTENSION IF NOT EXISTS postgis;`
- Verify with `SELECT PostGIS_Full_Version();`.

## 10. PostgreSQL + pgAdmin Configuration (verified)

| Item | Value |
|------|-------|
| PostgreSQL version | 18.6 (Windows service `postgresql-x64-18`) |
| Host / port | `localhost` / `5432` |
| PostGIS | 3.6.2 |
| Dedicated role | `sachetsaarthi` (password in `backend/.env`, not committed) |
| Database | `sachetsaarthi` |

**pgAdmin connection:** In pgAdmin, register a server with host `localhost`, port `5432`,
maintenance database `sachetsaarthi`, username `sachetsaarthi`, and the password from your
`.env`. The pgAdmin *master* password and the PostgreSQL *role* password are different things —
do not assume they are the same.

**Note:** pgvector is NOT available on this PostgreSQL installation (Phase 3 concern).

## 11. Run the tests

```powershell
# Unit tests (H2) — 52 tests
mvn test "-Dmaven.compiler.release=22"

# PostgreSQL + PostGIS integration tests — 30 tests (requires a running PostgreSQL)
$env:DB_URL="jdbc:postgresql://localhost:5432/sachetsaarthi"
$env:DB_USERNAME="sachetsaarthi"
$env:DB_PASSWORD="<from .env>"
mvn test "-Dmaven.compiler.release=22" `
  "-Dtest=PostgresMigrationIT,PostgisGeoServiceIT,CapLifecycleIT,PostgresPersistenceIT" `
  "-Dsurefire.failIfNoSpecifiedTests=false"
```

## 12. Related Documents

- [LOCAL_SETUP_GUIDE.md](./LOCAL_SETUP_GUIDE.md)
- [IMPLEMENTATION_STATUS.md](./IMPLEMENTATION_STATUS.md)
- [MILESTONE_2_COMPLETION_REPORT.md](./MILESTONE_2_COMPLETION_REPORT.md)
- [docs/backend/DATABASE_DESIGN.md](./docs/backend/DATABASE_DESIGN.md)
- [docs/location/GIS_AND_LOCATION.md](./docs/location/GIS_AND_LOCATION.md)
