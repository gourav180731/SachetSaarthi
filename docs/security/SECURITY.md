# Security — SachetSaarthi

## 1. Document Title

Security — SachetSaarthi

## 2. Purpose

This document defines the security architecture and requirements for SachetSaarthi. Security is designed from the beginning, not added as an afterthought.

## 3. Security Principles

| Principle | Description |
|-----------|-------------|
| Defense in depth | Multiple layers of security controls. |
| Least privilege | Users and services have minimum required access. |
| Deny by default | Access denied unless explicitly allowed. |
| Never trust input | All input validated and sanitized. |
| Encryption everywhere | Data encrypted in transit and at rest. |
| Audit everything | Security-relevant events logged. |
| No secrets in code | Credentials never hard-coded or committed. |

## 4. Authentication

- Spring Security manages authentication.
- Citizens and admins authenticate before accessing protected endpoints.
- Passwords hashed with strong algorithm (bcrypt/scrypt/argon2).
- Multi-factor authentication recommended for admin accounts (PENDING DECISION).
- Session management with secure, HttpOnly, SameSite cookies.

## 5. Authorization

- Role-based access control (RBAC).
- Roles: citizen, admin.
- Permissions checked on every request.
- Admin operations restricted to authenticated admins.
- Citizen data access restricted to the citizen's own data.

## 6. Secure API Design

- All API endpoints require authentication (except public health/alert listing where appropriate).
- HTTPS only (encryption in transit).
- Standardized error responses (no sensitive details exposed).
- Input validation on all request parameters and bodies.
- Rate limiting to prevent API abuse.
- Idempotency keys for state-changing operations.

## 7. Encryption in Transit

- TLS 1.2 or higher for all API communications.
- HTTPS for Android app to backend.
- HTTPS for admin web to backend.
- Certificates from trusted CAs (no self-signed in production).

## 8. Encryption at Rest

- Database data encrypted at rest (PostgreSQL transparent data encryption or application-level).
- Local Android Room database encrypted.
- Backup data encrypted.
- Encryption keys managed through secret management.

## 9. Secret Management

- API keys, passwords, certificates never committed to version control.
- Stored in environment variables or secret manager (HashiCorp Vault, AWS Secrets Manager, or equivalent).
- Different secrets per environment (dev, test, production).
- Secret rotation policy.

**Never commit:**
- API keys.
- Passwords.
- Access tokens.
- Private certificates.
- Production credentials.
- Real citizen data.
- Sensitive government data.

## 10. Input Validation

- Spring Validation on all request DTOs.
- Allow-list validation where possible.
- Length limits on all text inputs.
- Type validation on all fields.
- Reject invalid input with clear error messages.

## 11. CAP XML Security

- **REQUIRED:** XXE (XML External Entity) prevention on all XML parsers.
- **REQUIRED:** External entity resolution disabled.
- **REQUIRED:** DTD processing disabled where not needed.
- **REQUIRED:** File size limits on uploaded CAP XML.
- **REQUIRED:** XML bomb / entity expansion protection.
- Malformed XML rejected without processing.
- CAP schema validation.

## 12. Rate Limiting

- Rate limiting on API endpoints (per client/IP).
- Higher limits for authenticated users, lower for anonymous.
- Alerting on rate limit violations.

## 13. Audit Logging

- All authentication events (login, logout, failure).
- All authorization decisions (access granted/denied).
- All alert lifecycle operations (create, update, cancel, expire).
- All admin actions.
- All safety validation events.
- Audit logs tamper-resistant and append-only.
- Audit logs do not contain unnecessary PII.

## 14. Dependency Scanning

- Regular dependency vulnerability scanning.
- SCA (Software Composition Analysis) in CI/CD.
- Vulnerable dependencies updated promptly.

## 15. Secure File Uploads

- File type validation (CAP XML only where applicable).
- File size limits.
- Virus/malware scanning where available.
- Uploaded files stored outside web root.
- No execution of uploaded files.

## 16. Data Minimization

- Collect only data necessary for the service.
- No unnecessary personal information in conversations.
- Raw voice recordings not retained by default.
- Location data minimized.

## 17. Consent

- Location permission: explicit user consent.
- Voice recording: explicit user consent where applicable.
- Data processing consent where legally required.

## 18. Backup Security

- Backups encrypted.
- Backup access restricted.
- Backup restoration tested regularly.
- Backup retention policy defined.

## 19. Access Monitoring

- Monitor for unauthorized access attempts.
- Alert on suspicious activity.
- Regular access review.

## 20. Incident Response

See INCIDENT_RESPONSE.md for incident handling procedures.

## 21. Production Readiness

- Technical controls do NOT constitute legal compliance.
- Institutional and legal review required before production deployment.
- Security assessment by qualified professionals before production.

## 22. Related Documents

- [../SYSTEM_ARCHITECTURE.md](#../../SYSTEM_ARCHITECTURE.md) — Cross-layer security.
- [../architecture/MODULE_RESPONSIBILITIES.md](../architecture/MODULE_RESPONSIBILITIES.md) — identity, authorization, audit modules.
- [./PRIVACY_AND_DATA_PROTECTION.md](./PRIVACY_AND_DATA_PROTECTION.md) — Privacy requirements.
- [./THREAT_MODEL.md](./THREAT_MODEL.md) — Threat model.
- [./INCIDENT_RESPONSE.md](./INCIDENT_RESPONSE.md) — Incident response.
- [PRIVACY_AND_DATA_PROTECTION.md](PRIVACY_AND_DATA_PROTECTION.md) — Privacy (duplicate reference).
- [TECH_STACK.md](../../TECH_STACK.md) — Spring Security.
- [DEPENDENCY_POLICY.md](../../DEPENDENCY_POLICY.md) — Dependency scanning.
- [NON_NEGOTIABLE_RULES.md](../../NON_NEGOTIABLE_RULES.md) — Rule 7.
- [AGENTS.md](../../AGENTS.md) — No hard-coded credentials.
