# Two-Way Communication — SachetSaarthi

## 1. Document Title

Two-Way Communication — SachetSaarthi

## 2. Purpose

This document defines the two-way communication modes for SachetSaarthi across normal, weak, and no-network conditions. It emphasizes that real-time remote communication is impossible without a communication medium.

## 3. Communication Modes

### Mode A: Normal Connectivity
1. Alert available.
2. Citizen asks a question.
3. Voice → text (ASR).
4. Language and intent identified.
5. Relevant alert context retrieved.
6. Verified knowledge retrieved (RAG).
7. Safety validation occurs.
8. AI generates grounded answer.
9. Answer delivered as text and speech.
10. Follow-up conversation continues.

### Mode B: Weak Connectivity / No Mobile Data
1. Read locally cached alerts.
2. Access approved emergency instructions (cached).
3. Use pre-approved emergency question flows.
4. Use offline speech where device-supported.
5. Store outgoing messages locally.
6. SMS fallback only when working cellular service AND authorized gateway available.
7. Sync eligible pending messages when connectivity returns.

### Mode C: No Network
1. Continue local access to previously received alerts.
2. Display locally cached instructions.
3. Run available local preset decision flows.
4. Use previously downloaded on-device speech where supported.
5. Store pending questions securely.
6. Show citizen: message has NOT been sent.

## 4. Physical Limitation Statement

If there is no internet, cellular service, SMS channel, satellite link, or other communication medium, actual real-time remote two-way communication is impossible.

**The application must never claim that an offline message was delivered.**

## 5. Message Status Lifecycle

| Status | Meaning |
|--------|---------|
| Pending | Message stored locally, not yet sent. |
| Sent | Message transmitted successfully. |
| Failed | Transmission failed; will retry. |
| Answered | Response received for the message. |

## 6. SMS and IVR

- Designed as provider adapters for FUTURE authorized integration.
- Do NOT assume SMS, IVR, or mobile operator integration is available.
- Not operational until authorized provider exists.

## 7. Delivery Claims

- Online: "Delivered" only when backend acknowledges receipt.
- Offline: Never "delivered." Show "Pending — stored locally."
- Weak: "Pending — will sync when connection returns."

## 8. Synchronization

- Pending messages sync when connectivity returns.
- Retry mechanism with backoff.
- Duplicate prevention.
- Conflict resolution.
- Message expiry (TTL for pending messages).

## 9. Testing Requirements

- Mode A/B/C communication tests.
- Message status transition tests.
- Pending queue tests.
- Sync on reconnect tests.
- SMS fallback mock tests (FUTURE).
- IVR fallback mock tests (FUTURE).
- "Never claim delivery" verification tests.
- Delivery acknowledgment tests (online only).

## 10. Related Documents

- [./OFFLINE_FIRST_ARCHITECTURE.md](./OFFLINE_FIRST_ARCHITECTURE.md) — Offline architecture.
- [./LOW_CONNECTIVITY_STRATEGY.md](./LOW_CONNECTIVITY_STRATEGY.md) — Low connectivity strategy.
- [./OFFLINE_SYNC_DESIGN.md](./OFFLINE_SYNC_DESIGN.md) — Sync design.
- [../SYSTEM_ARCHITECTURE.md](#../../SYSTEM_ARCHITECTURE.md) — Layer 5, cross-layer offline fallback.
- [../architecture/MODULE_RESPONSIBILITIES.md](../architecture/MODULE_RESPONSIBILITIES.md) — offline-sync, sms-integration, ivr-integration modules.
- [ANDROID_ARCHITECTURE.md](../mobile/ANDROID_ARCHITECTURE.md) — WorkManager, networking.
- [NON_NEGOTIABLE_RULES.md](../../NON_NEGOTIABLE_RULES.md) — Rule 6.
