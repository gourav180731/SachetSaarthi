# Low Connectivity Strategy — SachetSaarthi

## 1. Document Title

Low Connectivity Strategy — SachetSaarthi

## 2. Purpose

This document defines the strategy for operating under weak connectivity or no mobile data conditions (Mode B). It covers cached access, preset flows, offline speech, local queuing, SMS fallback, and synchronization.

## 3. Mode B: Weak Connectivity / No Mobile Data

### 3.1 Read Locally Cached Alerts
- Previously received alerts stored in local encrypted database.
- Citizens can view active and recent cached alerts.
- Cached alerts marked with timestamp and "cached" indicator.

### 3.2 Access Approved Emergency Instructions
- Approved knowledge documents cached locally.
- Citizens can access emergency guidance without backend.
- Only approved documents cached (no unapproved content).

### 3.3 Pre-Approved Emergency Question Flows
- Preset decision flows for common emergency questions.
- Available offline without AI backend.
- Examples: "What should I do in a flood?", "Where is the nearest official shelter?" (only if verified shelter data cached).

### 3.4 Offline Speech
- Use on-device ASR/TTS where actually supported.
- Do not claim offline Maithili ASR/TTS without testing.
- Text fallback always available.

### 3.5 Store Outgoing Messages Locally
- Citizen messages stored in local pending queue.
- Message status: pending.
- Messages not claimed as sent.

### 3.6 SMS Fallback
- SMS fallback ONLY when:
  - Working cellular service available, AND
  - Authorized SMS gateway available.
- SMS designed as provider adapter (FUTURE INTEGRATION).
- Do not assume SMS gateway is available.

### 3.7 Synchronize on Reconnect
- When connectivity returns, sync eligible pending messages.
- Conflict resolution applied.
- Duplicate prevention applied.
- Alert version checks performed.

## 4. Transition Between Modes

```
Mode A (Normal) ↔ Mode B (Weak) ↔ Mode C (No Network)
```

Transitions detected via connectivity monitoring. App adapts UI and behavior accordingly.

## 5. UI Indicators

- Connectivity status indicator (online/weak/offline).
- "Cached" label on offline content.
- "Pending — will sync when connection returns" for outgoing messages.
- Never show "delivered" for offline/queued messages.

## 6. Data Freshness

- Cached alerts include fetch timestamp.
- Alert version checks on sync to detect stale cached data.
- Citizen warned when viewing potentially stale cached information.

## 7. Related Documents

- [./OFFLINE_FIRST_ARCHITECTURE.md](./OFFLINE_FIRST_ARCHITECTURE.md) — Offline architecture.
- [./TWO_WAY_COMMUNICATION.md](./TWO_WAY_COMMUNICATION.md) — Two-way communication modes.
- [./OFFLINE_SYNC_DESIGN.md](./OFFLINE_SYNC_DESIGN.md) — Sync design.
- [../SYSTEM_ARCHITECTURE.md](#../../SYSTEM_ARCHITECTURE.md) — Cross-layer offline fallback.
- [../architecture/MODULE_RESPONSIBILITIES.md](../architecture/MODULE_RESPONSIBILITIES.md) — offline-sync module.
- [ANDROID_ARCHITECTURE.md](../mobile/ANDROID_ARCHITECTURE.md) — WorkManager, connectivity.
- [NON_NEGOTIABLE_RULES.md](../../NON_NEGOTIABLE_RULES.md) — Rule 6.
