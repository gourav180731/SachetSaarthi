# Offline Sync Design — SachetSaarthi

## 1. Document Title

Offline Sync Design — SachetSaarthi

## 2. Purpose

This document defines the offline synchronization design: local queue, pending messages, sync on reconnect, conflict resolution, duplicate prevention, message expiry, and data cleanup.

## 3. Sync Components

| Component | Purpose |
|-----------|---------|
| Outgoing message queue | Store messages to send when online |
| Pending message store | Persisted pending messages |
| Sync trigger | Connectivity change or manual sync |
| Conflict resolution | Resolve conflicts on sync |
| Duplicate prevention | Deduplicate messages |
| Message expiry | TTL for pending messages |
| Alert version check | Verify cached alert currency |

## 4. Sync Flow

```mermaid
sequenceDiagram
    participant Citizen
    participant App as Android App
    participant LocalDB as Room Local DB
    participant Queue as Pending Queue
    participant Backend as Backend API
    
    Citizen->>App: Send message (offline)
    App->>LocalDB: Store as pending
    LocalDB->>Queue: Add to queue
    Note over App,Queue: Message status = pending (NOT sent)
    
    Note over App,Backend: Connectivity restored
    
    App->>Backend: Sync pending messages
    Backend->>App: Acknowledge / conflict
    App->>LocalDB: Update status to sent/failed
    App->>Citizen: Show sync result
```

## 5. Message Status

| Status | Description |
|--------|-------------|
| Pending | Stored locally, awaiting sync. |
| Sent | Transmitted and acknowledged. |
| Failed | Transmission failed; queued for retry. |
| Answered | Response received. |

## 6. Conflict Resolution

On sync, conflicts resolved by:
- Last-write-wins for simple fields.
- Merge for conversation messages.
- Alert version checks: server version takes precedence for alerts.
- Citizen notified of conflicts where resolution is ambiguous.

## 7. Duplicate Prevention

- Message IDs generated client-side.
- Server deduplicates by message ID.
- Client tracks sent message IDs to avoid resend.

## 8. Message Expiry

- Pending messages have TTL (time-to-live).
- Expired pending messages removed or flagged.
- Citizen notified if message could not be sent within TTL.

## 9. Data Cleanup

- Expired pending messages removed.
- Stale cached alerts removed on version check.
- Old conversation history pruned per retention policy.
- Storage limits monitored.

## 10. Battery and Storage Management

- Background sync via WorkManager (respects battery constraints).
- Sync frequency balanced with battery impact.
- Storage quotas enforced; oldest data cleaned first.

## 11. Security

- Encrypted local storage for pending messages.
- Pending messages do not contain unnecessary PII.
- Sync over HTTPS only (encryption in transit).
- Sync events audit-logged.

## 12. Testing Requirements

- Pending queue persistence tests.
- Sync on reconnect tests.
- Conflict resolution tests.
- Duplicate prevention tests.
- Message expiry tests.
- Alert version check tests.
- Data cleanup tests.
- Battery/storage management tests.
- Sync failure and retry tests.
- Encryption of local pending data tests.

## 13. Related Documents

- [./OFFLINE_FIRST_ARCHITECTURE.md](./OFFLINE_FIRST_ARCHITECTURE.md) — Offline architecture.
- [./LOW_CONNECTIVITY_STRATEGY.md](./LOW_CONNECTIVITY_STRATEGY.md) — Low connectivity strategy.
- [./TWO_WAY_COMMUNICATION.md](./TWO_WAY_COMMUNICATION.md) — Two-way communication.
- [../SYSTEM_ARCHITECTURE.md](#../../SYSTEM_ARCHITECTURE.md) — Cross-layer offline fallback.
- [../architecture/MODULE_RESPONSIBILITIES.md](../architecture/MODULE_RESPONSIBILITIES.md) — offline-sync module.
- [ANDROID_ARCHITECTURE.md](../mobile/ANDROID_ARCHITECTURE.md) — Room, WorkManager.
- [DATABASE_DESIGN.md](../backend/DATABASE_DESIGN.md) — offline_sync_records.
- [NON_NEGOTIABLE_RULES.md](../../NON_NEGOTIABLE_RULES.md) — Rule 6.
