# Performance and Scalability — SachetSaarthi

## 1. Document Title

Performance and Scalability — SachetSaarthi

## 2. Purpose

This document defines performance and scalability considerations for SachetSaarthi. Measurable targets are defined only after architecture and workload assumptions are documented.

## 3. Performance Target Categories

| Category | Description | Status |
|----------|-------------|--------|
| Prototype targets | Internal demo/testing targets | Not yet defined |
| Demonstration targets | C-DOT demo targets | Not yet defined |
| Production targets | Production deployment targets | Not yet defined |

**Rule:** No unsupported performance claims. No benchmark results invented. Targets to be defined during Phase 10 based on measured workload assumptions.

## 4. Performance Areas

| Area | Considerations |
|------|----------------|
| API response time | Alert retrieval, conversation response |
| RAG retrieval time | Vector search latency |
| ASR/TTS latency | Speech processing time |
| Offline sync time | Pending message synchronization |
| Database query time | Alert, conversation queries |
| Concurrent users | Simultaneous citizens using app |
| Geographic query time | PostGIS point-in-polygon |

## 5. Scalability Considerations

- Modular monolith can scale vertically initially.
- Horizontal scaling considered if load requires.
- Database read replicas for read-heavy alert access.
- Vector search performance monitored.

## 6. Load Testing

- JMeter or equivalent for backend load testing.
- Scenarios: alert listing, conversation, sync, CAP upload.
- Load levels: prototype, demonstration, production.
- Results documented, not invented.

## 7. Related Documents

- [../SYSTEM_ARCHITECTURE.md](#../../SYSTEM_ARCHITECTURE.md) — Architecture.
- [../architecture/MODULE_RESPONSIBILITIES.md](../architecture/MODULE_RESPONSIBILITIES.md) — Module performance.
- [./TESTING_STRATEGY.md](./TESTING_STRATEGY.md) — Performance testing.
- [./ACCEPTANCE_CRITERIA.md](./ACCEPTANCE_CRITERIA.md) — Acceptance criteria.
- [TECH_STACK.md](../../TECH_STACK.md) — Load testing tools.
- [DEVELOPMENT_ROADMAP.md](../../DEVELOPMENT_ROADMAP.md) — Phase 10 performance testing.
- [AGENTS.md](../../AGENTS.md) — No unsupported claims.
