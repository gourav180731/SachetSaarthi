# CAP Integration — SachetSaarthi

## 1. Document Title

CAP Integration — SachetSaarthi

## 2. Purpose

This document specifies the Common Alerting Protocol (CAP) 1.2 integration for SachetSaarthi. It covers CAP XML ingestion, secure parsing, validation, normalization, and handling of CAP update, cancel, expiry, and referenced messages.

## 3. CAP 1.2 Reference

CAP 1.2 is the OASIS standard format reference for alert exchange. SachetSaarthi follows CAP 1.2 for the initial alert format.

**Important:** Do not invent CAP extensions or profile specifications. Use CAP 1.2 as published by OASIS.

## 4. CAP XML Ingestion Flow

```
CAP XML File → Secure Parser → CAP Validator → Normalizer → Normalized Alert
```

## 5. Secure XML Parsing (REQUIRED)

CAP XML must be parsed securely to prevent XML External Entity (XXE) attacks:

- **REQUIRED:** XXE prevention enabled on all XML parsers.
- **REQUIRED:** External entity resolution disabled.
- **REQUIRED:** DTD processing disabled where not needed.
- **REQUIRED:** File size limits on uploaded CAP XML.
- **REQUIRED:** XML bomb / entity expansion protection.

## 6. CAP Validation

CAP XML is validated:
- Against CAP 1.2 schema.
- Required fields present.
- Enumeration values valid (severity, urgency, certainty, status, message type, scope, category).
- Time consistency (effective ≤ onset ≤ expiry).
- Geographic information valid (polygons closed, coordinates valid).

Invalid CAP is rejected. The original payload is preserved with validation status.

## 7. Alert Normalization

All CAP alerts are normalized to the internal `NormalizedAlert` representation:

| CAP Field | Normalized Field | Preserved |
|-----------|------------------|-----------|
| identifier | identifier | Yes |
| sender | sender | Yes |
| sent | sent timestamp | Yes |
| status | status | Yes |
| msgType | message type | Yes |
| scope | scope | Yes |
| event | event | Yes |
| category | category | Yes |
| urgency | urgency | Yes |
| severity | severity | Yes |
| certainty | certainty | Yes |
| effective | effective time | Yes |
| onset | onset time | Yes |
| expires | expiry time | Yes |
| headline | headline | Yes |
| description | description | Yes |
| instruction | instruction | Yes |
| language | language | Yes |
| area/areaDesc | area description | Yes |
| area/polygon | polygon | Yes |
| area/circle | circle | Yes |
| references | references | Yes |
| — | source identity | Yes (adapter) |
| — | original payload | Yes (full CAP XML) |
| — | validation status | Yes |

**Preservation rule:** Never silently discard important CAP information. The original CAP payload is stored alongside normalized data.

## 8. CAP Update, Cancel, Expiry, and References

| CAP Operation | Handling |
|---------------|----------|
| Update | New version of existing alert; references previous alert identifier via `<references>`. Creates new alert version. |
| Cancel | Transitions referenced alert to Cancelled status. Citizens informed alert is cancelled. |
| Expiry | Alert transitions to Expired when `<expires>` time is reached. Not presented as active. |
| References | Preserved in alert_references table. Enables linking related alerts. |

## 9. Original Alert Preservation

- Original CAP XML payload stored in `original_payload` field.
- Distinction maintained between original CAP data and internal normalized data.
- Enables forensic traceability and re-normalization if schema changes.

## 10. Duplicate/Replay Protection

- Alert identifier + sender combination checked for duplicates.
- Replay of the same alert identifier rejected or handled as update based on `<references>`.
- Duplicate protection at alert-integration layer.

## 11. Security Considerations

- XXE prevention (REQUIRED).
- File upload size limits.
- Malformed XML rejected without processing.
- Source verification for CAP sender.
- Audit logging of all CAP ingestion events.
- Original payload preserved for audit.

## 12. Testing Requirements

- CAP XML parsing test (valid CAP).
- XXE injection test (malicious XML rejected).
- Malformed XML test (rejected gracefully).
- CAP validation test (invalid values rejected).
- Normalization test (CAP fields mapped correctly).
- Original payload preservation test.
- Update/cancel/expiry handling test.
- Duplicate/replay protection test.
- Reference preservation test.

## 13. Related Documents

- [../SYSTEM_ARCHITECTURE.md](#../../SYSTEM_ARCHITECTURE.md) — Layer 2 responsibilities.
- [../architecture/MODULE_RESPONSIBILITIES.md](../architecture/MODULE_RESPONSIBILITIES.md) — cap-parser and alert-integration modules.
- [./ALERT_SOURCE_STRATEGY.md](./ALERT_SOURCE_STRATEGY.md) — Alert source strategy.
- [./MANUAL_ALERT_SYSTEM.md](./MANUAL_ALERT_SYSTEM.md) — Manual alert system (CAP upload).
- [./ALERT_LIFECYCLE.md](./ALERT_LIFECYCLE.md) — Alert lifecycle.
- [./CDOT_FUTURE_INTEGRATION.md](./CDOT_FUTURE_INTEGRATION.md) — C-DOT future integration.
- [NON_NEGOTIABLE_RULES.md](../../NON_NEGOTIABLE_RULES.md) — Rules 3, 4, 5.
- [SECURITY.md](../security/SECURITY.md) — XXE prevention, input validation.
