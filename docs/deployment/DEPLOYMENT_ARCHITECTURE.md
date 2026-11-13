# Deployment Architecture — SachetSaarthi

## 1. Document Title

Deployment Architecture — SachetSaarthi

## 2. Purpose

This document defines the deployment architecture for SachetSaarthi's backend, database, and Android application.

## 3. Deployment Components

| Component | Technology | Deployment Target |
|-----------|------------|-------------------|
| Backend | Java, Spring Boot | Server/container |
| Database | PostgreSQL + PostGIS + pgvector | Database server |
| Cache | Redis (only if justified) | Cache server |
| Android app | Java, APK | Citizen devices |
| Admin web | React/TypeScript (PENDING) | Web server |

## 4. Containerization

- Docker: Evaluate for backend and database.
- Docker Compose: Evaluate for local development orchestration.
- Not required for initial development; introduced only if justified.

## 5. Deployment Environments

| Environment | Purpose |
|-------------|---------|
| Development | Local development |
| Test | Automated and manual testing |
| Staging | Pre-production validation |
| Production | Live deployment (after legal/institutional review) |

## 6. CI/CD

- Evaluate CI/CD pipeline.
- Automated build, test, and deployment.
- Dependency scanning in pipeline.
- No deployment to production without security review and legal approval.

## 7. Infrastructure Notes

- Backend: Java application server or container.
- Database: PostgreSQL server with PostGIS and pgvector extensions.
- Android: APK distributed to citizen devices (sideloading or app store, TBD).
- Admin: Web application hosted on server.

## 8. Related Documents

- [../SYSTEM_ARCHITECTURE.md](#../../SYSTEM_ARCHITECTURE.md) — Architecture.
- [../architecture/MODULE_RESPONSIBILITIES.md](../architecture/MODULE_RESPONSIBILITIES.md) — Module deployment.
- [./ENVIRONMENT_CONFIGURATION.md](./ENVIRONMENT_CONFIGURATION.md) — Environment config.
- [./BACKUP_AND_RECOVERY.md](./BACKUP_AND_RECOVERY.md) — Backup.
- [TECH_STACK.md](../../TECH_STACK.md) — Docker, CI/CD.
- [DEPENDENCY_POLICY.md](../../DEPENDENCY_POLICY.md) — Version policy.
- [MONITORING_AND_LOGGING.md](../operations/MONITORING_AND_LOGGING.md) — Monitoring.
