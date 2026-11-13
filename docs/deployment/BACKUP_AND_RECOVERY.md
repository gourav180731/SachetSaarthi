# Backup and Recovery — SachetSaarthi

## 1. Document Title

Backup and Recovery — SachetSaarthi

## 2. Purpose

This document defines backup and recovery procedures for SachetSaarthi's database and application data.

## 3. Backup Scope

| Data | Backup Frequency | Encryption | Retention |
|------|-----------------|------------|-----------|
| PostgreSQL database | Daily | Encrypted | Configurable |
| Application config | Daily | Encrypted | Configurable |
| Knowledge documents | Daily | Encrypted | Configurable |
| Audit events | Daily | Encrypted | Configurable (longer) |
| Local Android DB | Not backed up (device-local) | Encrypted | N/A |

## 4. Recovery Procedures

| Scenario | Recovery Action |
|----------|-----------------|
| Database corruption | Restore from latest encrypted backup |
| Data loss | Point-in-time recovery (if configured) |
| Configuration loss | Restore from encrypted config backup |
| Complete site loss | Restore to alternate infrastructure |

## 5. Backup Security

- Backups encrypted at rest.
- Backup access restricted to authorized personnel.
- Backup restoration tested regularly.
- Backup retention policy defined per data category.

## 6. Recovery Testing

- Restoration tested quarterly (PENDING DECISION).
- Recovery time objective (RTO) and recovery point objective (RPO) defined (PENDING DECISION).
- Backup integrity verified.

## 7. Related Documents

- [./DEPLOYMENT_ARCHITECTURE.md](./DEPLOYMENT_ARCHITECTURE.md) — Deployment.
- [./ENVIRONMENT_CONFIGURATION.md](./ENVIRONMENT_CONFIGURATION.md) — Config.
- [DATABASE_DESIGN.md](../backend/DATABASE_DESIGN.md) — Database.
- [SECURITY.md](../security/SECURITY.md) — Encryption.
- [MONITORING_AND_LOGGING.md](../operations/MONITORING_AND_LOGGING.md) — Monitoring backup health.
