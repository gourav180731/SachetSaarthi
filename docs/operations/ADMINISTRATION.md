# Administration — SachetSaarthi

## 1. Document Title

Administration — SachetSaarthi

## 2. Purpose

This document defines the administration interface and operational procedures for SachetSaarthi.

## 3. Administration Interface

- Web administration interface (React and TypeScript, PENDING DECISION).
- Admin manages alerts, knowledge documents, users, and system configuration.
- Admin interface separate from citizen app.

## 4. Admin Capabilities

| Capability | Description |
|------------|-------------|
| Alert management | Create, validate, activate, update, cancel, view history |
| CAP XML upload | Upload and validate CAP 1.2 XML files |
| Knowledge management | Ingest, approve, reject, version, expire documents |
| User management | Create users, assign roles |
| System configuration | Configure providers, feature flags |
| Audit review | View audit logs |
| Health monitoring | View system health |

## 5. Admin Roles

| Role | Permissions |
|------|-------------|
| Admin | Full administration access |
| Operator | Alert management (create/validate/activate/cancel) |
| Reviewer | Knowledge document approval |
| Citizen | Citizen app access only |

## 6. Admin Security

- Admin authentication required.
- Role-based access control.
- All admin actions audit-logged.
- Admin credentials never hard-coded.
- MFA recommended for admin (PENDING DECISION).

## 7. Operational Procedures

- Daily: Review health dashboard, pending alerts.
- Weekly: Review audit logs, knowledge approval queue.
- Monthly: Review security events, backup integrity.
- Quarterly: Recovery testing, access review.

## 8. Related Documents

- [../SYSTEM_ARCHITECTURE.md](#../../SYSTEM_ARCHITECTURE.md) — Administration module.
- [../architecture/MODULE_RESPONSIBILITIES.md](../architecture/MODULE_RESPONSIBILITIES.md) — administration module.
- [./MONITORING_AND_LOGGING.md](./MONITORING_AND_LOGGING.md) — Health monitoring.
- [SECURITY.md](../security/SECURITY.md) — Admin security.
- [PRIVACY_AND_DATA_PROTECTION.md](../security/PRIVACY_AND_DATA_PROTECTION.md) — Admin data access.
- [SUPPORT_AND_MAINTENANCE.md](SUPPORT_AND_MAINTENANCE.md) — Support.
- [TECH_STACK.md](../../TECH_STACK.md) — Admin web stack.
