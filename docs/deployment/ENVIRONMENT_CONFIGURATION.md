# Environment Configuration — SachetSaarthi

## 1. Document Title

Environment Configuration — SachetSaarthi

## 2. Purpose

This document defines environment configuration management for SachetSaarthi. Configuration is externalized and secrets are never hard-coded.

## 3. Configuration Sources

| Source | Purpose | Example |
|--------|---------|---------|
| application.properties / application.yml | Spring Boot config | DB URL, server port |
| Environment variables | Environment-specific overrides | DB credentials, API keys |
| Secret manager | Sensitive configuration | API keys, certificates |
| Profiles | dev, test, staging, production | spring.profiles.active |

## 4. Configuration by Environment

| Setting | Development | Test | Staging | Production |
|---------|-------------|------|---------|------------|
| Database | Local PostgreSQL | Test PostgreSQL | Staging PostgreSQL | Production PostgreSQL |
| Log level | DEBUG | INFO | INFO | WARN/ERROR |
| API keys | Test keys | Test keys | Staging keys | Production keys |
| CORS | Permissive | Restricted | Restricted | Restricted |
| Health endpoints | Enabled | Enabled | Enabled | Restricted |

## 5. Secret Management

- Secrets never hard-coded in source code.
- Secrets stored in environment variables or secret manager.
- Different secrets per environment.
- Secret rotation policy.

**Never commit:** API keys, passwords, tokens, certificates, production credentials.

## 6. Feature Flags

- Feature flags used to enable/disable features per environment (PENDING DECISION).
- Offline mode, voice features, admin features configurable.

## 7. Related Documents

- [./DEPLOYMENT_ARCHITECTURE.md](./DEPLOYMENT_ARCHITECTURE.md) — Deployment.
- [./BACKUP_AND_RECOVERY.md](./BACKUP_AND_RECOVERY.md) — Backup config.
- [TECH_STACK.md](../../TECH_STACK.md) — Spring Boot configuration.
- [DEPENDENCY_POLICY.md](../../DEPENDENCY_POLICY.md) — Version policy.
- [SECURITY.md](../security/SECURITY.md) — Secret management.
- [AGENTS.md](../../AGENTS.md) — No hard-coded credentials.
