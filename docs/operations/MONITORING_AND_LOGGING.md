# Monitoring and Logging — SachetSaarthi

## 1. Document Title

Monitoring and Logging — SachetSaarthi

## 2. Purpose

This document defines monitoring, logging, and observability requirements for SachetSaarthi.

## 3. Monitoring

| Area | What to Monitor | Tools |
|------|----------------|-------|
| Backend health | Application uptime, health endpoint | Spring Boot Actuator |
| Database health | Connection pool, query performance | PostgreSQL monitoring |
| API performance | Response times, error rates | Actuator metrics |
| AI provider | Availability, latency, errors | Provider metrics |
| Offline sync | Pending queue size, sync success | Custom metrics |
| Security events | Failed logins, unauthorized access | Audit logs |

## 4. Logging

| Log Type | Content | Retention |
|----------|---------|-----------|
| Application logs | Requests, errors, startup | Configurable |
| Audit logs | AuthN/AuthZ, alert actions, admin actions | Configurable (longer) |
| Security logs | Failed access, rate limit hits | Configurable |
| Safety logs | Safety validation events, escalations | Configurable |

**Logging rules:**
- No PII in logs.
- No credentials in logs.
- No raw voice recordings in logs.
- Audit logs tamper-resistant.

## 5. Health Endpoints

- /actuator/health — Application health.
- /actuator/info — Application info.
- Restricted in production.

## 6. Alerting

- Alert on backend downtime.
- Alert on database failure.
- Alert on security events (repeated failed logins).
- Alert on safety events (escalations).

## 7. Related Documents

- [../SYSTEM_ARCHITECTURE.md](#../../SYSTEM_ARCHITECTURE.md) — Cross-layer monitoring.
- [../architecture/MODULE_RESPONSIBILITIES.md](../architecture/MODULE_RESPONSIBILITIES.md) — monitoring module.
- [DEPLOYMENT_ARCHITECTURE.md](../deployment/DEPLOYMENT_ARCHITECTURE.md) — Deployment monitoring.
- [INCIDENT_RESPONSE.md](../security/INCIDENT_RESPONSE.md) — Incident detection via monitoring.
- [TECH_STACK.md](../../TECH_STACK.md) — Monitoring tools.
- [SECURITY.md](../security/SECURITY.md) — Audit logging.
