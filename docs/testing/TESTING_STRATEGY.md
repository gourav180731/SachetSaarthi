# Testing Strategy — SachetSaarthi

## 1. Document Title

Testing Strategy — SachetSaarthi

## 2. Purpose

This document defines the testing strategy for SachetSaarthi. Testing covers functional, failure, security, and performance testing. A feature is complete only when its tests pass (AGENTS.md definition of done).

## 3. Test Levels

| Level | Description | Tools |
|-------|-------------|-------|
| Unit | Individual modules/classes | JUnit 5 |
| Integration | Module interactions | Spring Boot Test |
| End-to-end | Full user flows | Android testing tools |
| System | Complete system validation | Manual + automated |
| Acceptance | Against acceptance criteria | Manual + automated |

## 4. Functional Testing

| Area | Tests |
|------|-------|
| Manual alert | Create, validate, activate, update, cancel, view history |
| CAP XML | Upload, parse, validate, normalize |
| Alert lifecycle | State transitions, expiry, duplicate protection |
| Conversation context | Follow-up questions, context retention |
| Voice | ASR, TTS, language detection (Hindi, English, Maithili) |
| Regional language | Per-language accuracy |
| RAG retrieval | Relevance, source attribution |
| Safety checks | Groundedness, relevance, dangerous advice |
| Accessibility | Screen reader, text size, contrast, vibration |
| Offline | Cached data, pending queue, sync |

## 5. Failure Testing

| Scenario | Expected Behavior |
|----------|-------------------|
| Backend unavailable | Offline cached data; pending queue; never claim delivery |
| Database unavailable | Graceful degradation; alert on failure |
| AI provider unavailable | Safety fallback; do not guess; direct to official contacts |
| Speech provider unavailable | Text fallback |
| Internet disconnected | Offline mode; cached data |
| Weak network | Retry with backoff; local cache priority |
| No network | Local access only; never claim delivery |
| GPS unavailable | Approximate location or user-confirmed location |
| Expired alert | Not shown as active |
| Invalid CAP | Rejected with validation error |
| Malformed XML | Rejected; XXE prevention |
| Duplicate message | Rejected/deduplicated |
| Pending sync failure | Retry; preserve pending state |

## 6. Security Testing

| Area | Tests |
|------|-------|
| Unauthorized access | AuthN/AuthZ bypass attempts |
| Invalid inputs | Validation boundary tests |
| Malicious XML | XXE injection, XML bomb |
| Prompt injection | Attempts to override safety instructions |
| File upload attacks | File type/size limits |
| API abuse | Rate limiting |
| Data leakage | PII in logs/responses |
| Credential exposure | Secret scanning; no hard-coded credentials |

## 7. Performance Testing

- Measurable targets defined only after architecture and workload assumptions documented.
- Separate targets: prototype, demonstration, production.
- No invented benchmark results.
- Load testing with JMeter or equivalent.

## 8. Android Testing

- Unit tests (JUnit).
- UI tests (Espresso).
- Room database tests.
- Network error handling tests.
- Accessibility tests (TalkBack).
- Offline mode tests.

## 9. Test Data Policy

See TEST_DATA_POLICY.md. Synthetic data only. No real citizen data.

## 10. Definition of Done (Testing)

A feature is complete only when:
1. Implementation exists.
2. Tests pass.
3. Security requirements checked.
4. Failure behavior considered.
5. Documentation updated.
6. Acceptance criteria satisfied.
7. Limitations documented.

## 11. Related Documents

- [../SYSTEM_ARCHITECTURE.md](#../../SYSTEM_ARCHITECTURE.md) — Failure boundaries.
- [../architecture/FAILURE_AND_RECOVERY.md](../architecture/FAILURE_AND_RECOVERY.md) — Failure scenarios.
- [../architecture/MODULE_RESPONSIBILITIES.md](../architecture/MODULE_RESPONSIBILITIES.md) — Module testing requirements.
- [./PERFORMANCE_AND_SCALABILITY.md](./PERFORMANCE_AND_SCALABILITY.md) — Performance targets.
- [./ACCEPTANCE_CRITERIA.md](./ACCEPTANCE_CRITERIA.md) — Acceptance criteria.
- [./TEST_DATA_POLICY.md](./TEST_DATA_POLICY.md) — Test data.
- [TECH_STACK.md](../../TECH_STACK.md) — Testing tools.
- [DEVELOPMENT_ROADMAP.md](../../DEVELOPMENT_ROADMAP.md) — Phase testing.
- [AGENTS.md](../../AGENTS.md) — Definition of done.
