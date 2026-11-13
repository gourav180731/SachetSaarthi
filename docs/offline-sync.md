# Offline & Low-Connectivity Synchronization Architecture

## 1. Resilience Philosophy

Disasters frequently sever cellular towers and fiber backhauls. A citizen-assistance platform that fails when offline is ineffective during acute emergencies. SACHETSAARTHI provides full offline-first resilience for distress reporting and cached safety guidance.

---

## 2. PWA & Client-Side Storage

1. **Service Worker Caching (`sw.js`):**
   Caches static assets, offline fallback pages, and pre-packaged emergency guidelines in CacheStorage.
2. **IndexedDB Distress Queue (`sachetsaarthi_offline`):**
   When connectivity drops, distress requests submitted via `DistressRequestModal` are written immediately to the `distress_queue` store with `syncStatus: "WAITING_TO_SYNC"`.
3. **User Transparency:**
   The UI displays a clear reassurance banner informing the citizen that their report is safely queued locally and will automatically synchronize the moment connectivity returns.

---

## 3. Server-Side Idempotency & Deduplication

When network connectivity resumes:
1. The client flushes pending items to `POST /api/v1/sync/distress`.
2. Each submission includes a client-generated unique `idempotencyKey` (e.g., `DEV-CHROME-1731234567890-4821`).
3. `OfflineSyncCoordinatorService` checks `offline_sync_records` by key:
   - **First Arrival:** Creates the `RescueCase`, records sync audit as `ACKNOWLEDGED`, and returns newly assigned server case ID and case number.
   - **Duplicate Arrival (Re-try / network bounce):** Recognizes existing key, skips duplicate case creation, logs status as `DUPLICATE_SKIPPED`, and returns the original server case ID.
4. Guaranteed zero duplicate dispatches while ensuring 100% data transmission reliability.
