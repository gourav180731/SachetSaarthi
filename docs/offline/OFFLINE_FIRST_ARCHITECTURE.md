# Offline First Architecture — SachetSaarthi

## 1. Document Title

Offline First Architecture — SachetSaarthi

## 2. Purpose

This document defines the offline-first architecture for SachetSaarthi. Offline and low-connectivity operation is mandatory (Rule 6) and designed from the beginning, not added as an afterthought.

## 3. Operating Modes

SachetSaarthi supports three operating modes:

| Mode | Condition | Capabilities |
|------|-----------|--------------|
| Mode A | Normal connectivity | Full AI conversation, RAG, voice, online sync |
| Mode B | Weak connectivity / no mobile data | Cached alerts, approved knowledge, preset flows, offline speech where supported, local queue, SMS fallback (if authorized), sync on reconnect |
| Mode C | No network | Local cached alerts, cached instructions, preset flows, local speech where supported, pending queue, "not sent" status |

## 4. Architecture Diagram

```mermaid
graph TD
    Citizen[Citizen] <--> App[Android App]
    App <--> LocalDB[(Room Local DB - Encrypted)]
    LocalDB <--> CachedAlerts[Cached Alerts]
    LocalDB <--> CachedKnowledge[Cached Approved Knowledge]
    LocalDB <--> PendingQueue[Pending Message Queue]
    LocalDB <--> LangPacks[Language Packs]
    App <--> Backend[Backend (Online)]
    Backend <--> CloudDB[(PostgreSQL)]
    PendingQueue -.->|Sync on reconnect| Backend
    CachedAlerts -.->|Update from backend| Backend
    
    subgraph Offline [Offline / Low Connectivity]
        LocalDB
        CachedAlerts
        CachedKnowledge
        PendingQueue
        LangPacks
        LocalASR[Local ASR - where supported]
        LocalTTS[Local TTS - where supported]
    end
    
    App -.-> LocalASR
    App -.-> LocalTTS
    
    style Offline fill:#ff9,stroke:#333
    style PendingQueue fill:#f99,stroke:#333
```

## 5. Offline Architecture Components

| Component | Purpose | Offline Behavior |
|-----------|---------|------------------|
| Local database (Room) | Local persistence | Full read/write offline |
| Encrypted local storage | Data at rest protection | Encrypted always |
| Cached alerts | Previously received alerts | Readable offline |
| Cached approved knowledge | Emergency guidance | Readable offline |
| Language packs | Offline language support | Where device-supported |
| Preset emergency flows | Pre-approved question flows | Available offline |
| Outgoing message queue | Store messages to send | Sync on reconnect |
| Local ASR/TTS | On-device speech | Where supported |
| Pending/sent/failed/answered | Message status tracking | Tracked locally |

## 6. Three Modes Detail

### Mode A: Normal Connectivity
- Full conversation via AI backend.
- Voice → ASR → text → intent → RAG → safety → response → TTS.
- Online alert updates.
- Real-time sync.

### Mode B: Weak Connectivity / No Mobile Data
- Read locally cached alerts.
- Access approved emergency instructions (cached).
- Use pre-approved emergency question flows.
- Use offline speech where device-supported.
- Store outgoing messages locally.
- SMS fallback ONLY when working cellular service and authorized gateway available.
- Sync pending messages when connectivity returns.

### Mode C: No Network
- Continue local access to previously received alerts.
- Display locally cached instructions.
- Run available local preset decision flows.
- Use previously downloaded on-device speech where supported.
- Store pending questions securely.
- Show citizen: message has NOT been sent.

## 7. Important Physical Limitation

If there is no internet, cellular service, SMS channel, satellite link, or other communication medium, actual real-time remote two-way communication is impossible.

**The application must never claim that an offline message was delivered.**

## 8. Offline Data Management

| Aspect | Requirement |
|--------|-------------|
| Local database | Room, encrypted |
| Cached alerts | Versioned, with expiry checks |
| Cached knowledge | Approved documents only |
| Language packs | Downloadable, versioned |
| Preset flows | Pre-approved, versioned |
| Outgoing queue | Persisted, retry mechanism |
| Duplicate prevention | Message ID deduplication |
| Message expiry | Pending messages expire after TTL |
| Conflict resolution | Last-write-wins or merge on sync |
| Alert version checks | Verify cached alert still current on sync |
| Data cleanup | Remove expired/stale cached data |
| Battery/storage | Manage resource usage |

## 9. SMS and IVR

SMS and IVR are designed as provider adapters for FUTURE authorized integration. Do NOT assume SMS, IVR, or mobile operator integration is available.

## 10. Failure Behavior

| Failure | Offline Behavior |
|---------|------------------|
| Backend unavailable | Use cached data; queue outgoing messages |
| Network weak | Prefer local cache; retry with backoff |
| Network lost | Mode C; never claim delivery |
| Local storage full | Cleanup expired data; alert citizen |
| Battery low | Reduce background sync frequency |

## 11. Testing Requirements

- Offline mode tests (read cached alerts/knowledge).
- Pending queue persistence tests.
- Sync on reconnect tests.
- Conflict resolution tests.
- Duplicate prevention tests.
- Message expiry tests.
- Alert version check tests.
- Data cleanup tests.
- Battery/storage management tests.
- SMS/IVR adapter mock tests (FUTURE).
- "Never claim delivery" verification tests.

## 12. Related Documents

- [../SYSTEM_ARCHITECTURE.md](#../../SYSTEM_ARCHITECTURE.md) — Cross-layer offline fallback.
- [../architecture/MODULE_RESPONSIBILITIES.md](../architecture/MODULE_RESPONSIBILITIES.md) — offline-sync module.
- [./LOW_CONNECTIVITY_STRATEGY.md](./LOW_CONNECTIVITY_STRATEGY.md) — Low connectivity strategy.
- [./TWO_WAY_COMMUNICATION.md](./TWO_WAY_COMMUNICATION.md) — Two-way communication.
- [./OFFLINE_SYNC_DESIGN.md](./OFFLINE_SYNC_DESIGN.md) — Offline sync design.
- [ANDROID_ARCHITECTURE.md](../mobile/ANDROID_ARCHITECTURE.md) — Room, WorkManager.
- [DATABASE_DESIGN.md](../backend/DATABASE_DESIGN.md) — offline_sync_records.
- [TECH_STACK.md](../../TECH_STACK.md) — Offline technology.
- [NON_NEGOTIABLE_RULES.md](../../NON_NEGOTIABLE_RULES.md) — Rule 6.
