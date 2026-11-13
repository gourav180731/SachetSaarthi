# Failure and Recovery — SachetSaarthi

## 1. Document Title

Failure and Recovery — SachetSaarthi

## 2. Purpose

This document defines failure scenarios, their impact, and recovery strategies for SachetSaarthi. It supports resilience design across all architecture layers.

## 3. Failure Scenarios and Recovery

| # | Failure Scenario | Impact | Recovery Strategy |
|---|------------------|--------|-------------------|
| F-01 | Backend unavailable | Citizen cannot send/receive conversations; AI responses unavailable | Offline cached alerts and guidance; pending message queue; show "not sent" status |
| F-02 | Database unavailable | Alert and conversation data inaccessible | Graceful degradation; read from cache where possible; alert on DB failure |
| F-03 | AI provider unavailable | Response generation unavailable | Safety fallback: explain limitation, direct to verified official contacts, do not guess |
| F-04 | Speech provider unavailable | Voice input/output unavailable | Text fallback; display message that voice is unavailable |
| F-05 | Internet disconnected | Backend unreachable | Offline mode: cached alerts, approved knowledge, preset flows, local queue |
| F-06 | Weak network | Slow/intermittent backend access | Offline-first design; retry with backoff; local cache priority |
| F-07 | No network | No remote communication | Local access only; never claim message delivered; store pending messages |
| F-08 | GPS unavailable | Location-based alert matching impaired | Use approximate location or user-confirmed location; degrade gracefully |
| F-09 | Expired alert accessed | Citizen acts on outdated info | Alert-context checks expiry; show alert as expired; do not present as active |
| F-10 | Invalid CAP XML | Alert ingestion fails | Reject with validation error; preserve original payload; alert admin |
| F-11 | Malformed XML | Parsing error / XXE risk | Secure parser rejects; XXE prevention; do not process |
| F-12 | Duplicate message | Duplicate alert processing | Duplicate/replay protection at alert-integration layer |
| F-13 | Pending sync failure | Messages not synchronized | Retry mechanism; conflict resolution; preserve pending state |
| F-14 | Safety engine unavailable | Responses cannot be validated | Block response generation; explain limitation; do not deliver unvalidated content |

## 4. Offline Failure Behavior

When network is unavailable:

- **READ:** Cached alerts and approved knowledge remain accessible.
- **WRITE:** Citizen messages stored in local pending queue.
- **STATUS:** App shows "message not sent — will sync when connection returns."
- **NO CLAIM:** The app never claims an offline message was delivered.

## 5. Recovery Procedures

| Scenario | Recovery |
|----------|----------|
| Backend restored | Sync pending messages; deduplicate; alert version check |
| Database restored | Verify data integrity; resume alert lifecycle |
| AI provider restored | Resume response generation with safety validation |
| Network restored | Sync queue; conflict resolution; alert version check |
| GPS restored | Resume location-based alert matching |

## 6. Resilience Design Principles

- Offline fallback is mandatory (Rule 6).
- Fail closed on safety: if safety cannot be validated, do not deliver.
- Fail open on information: show cached information, mark as cached/stale.
- Never claim delivery without a working communication medium.
- All failures audit-logged.

## 7. Related Documents

- [../SYSTEM_ARCHITECTURE.md](#../../SYSTEM_ARCHITECTURE.md) — Canonical architecture.
- [../MODULE_RESPONSIBILITIES.md](./MODULE_RESPONSIBILITIES.md) — Module failure scenarios.
- [OFFLINE_FIRST_ARCHITECTURE.md](../offline/OFFLINE_FIRST_ARCHITECTURE.md) — Offline architecture.
- [OFFLINE_SYNC_DESIGN.md](../offline/OFFLINE_SYNC_DESIGN.md) — Sync design.
- [../../testing/FAILURE_AND_RECOVERY.md — NOTE: see docs/testing/TESTING_STRATEGY.md] — Testing strategy.
