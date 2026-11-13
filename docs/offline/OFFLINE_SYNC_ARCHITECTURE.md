# SachetSaarthi — Offline and Low-Network Emergency Assistance Architecture (Milestone 11)

## 1. Context and Problem Statement

During major catastrophic events (such as Severe Cyclones, Flash Floods, and Earthquakes), telecommunication towers and power grids often experience severe degradation or complete collapse. 

In strict adherence to **Non-Negotiable Rule 5 & 6**:
- **Rule 5:** SachetSaarthi never fabricates emergency information (no fake shelters, unverified roads, or imaginary rescuers).
- **Rule 6:** Offline functionality must be designed intentionally from the start. Any cached or offline guidance presented to citizens must be explicitly stamped with its version, provenance, and a clear warning that real-time live situation updates are unavailable.

---

## 2. Architecture & Offline Knowledge Packs

```mermaid
flowchart TD
    subgraph Server ["SachetSaarthi Backend"]
        PackGen["Pack Compiler & SHA-256 Hasher"]
        PackReg["Offline Pack Registry"]
        SyncAPI["Offline Sync API (/api/v1/offline/**)"]
    end

    subgraph Client ["Citizen Device (PWA / Mobile)"]
        SW["Service Worker Cache"]
        IDB["IndexedDB / LocalStorage Pack Cache"]
        OfflineUI["Offline Fallback Engine (offline.html)"]
    end

    PackGen --> PackReg
    PackReg --> SyncAPI
    SyncAPI -->|Fetch Manifest & Packs on Connection| SW
    SW --> IDB
    IDB -->|Network Disconnected| OfflineUI
```

---

## 3. Versioned Offline Knowledge Packs

Each emergency pack is a self-contained, cryptographically signed JSON artifact containing:
- `packId`: Unique identifier (`PACK-FLOOD-V1`, `PACK-CYCLONE-V1`, `PACK-EARTHQUAKE-V1`, `PACK-FIRE-V1`).
- `category`: Standardized `EmergencyCategory`.
- `version`: Semantic version string.
- `sha256Checksum`: 64-character hexadecimal SHA-256 hash ensuring pack integrity.
- `generatedAt`: Immutable UTC timestamp of pack publication.
- `staleAfterHours`: Expiration TTL after which the client interface flags the pack as stale.
- `rules`: Multilingual emergency rules categorized by `DO`, `DO_NOT`, `PREPARE`, `SUPPLIES` in English, Hindi, and Maithili.
- `emergencyContacts`: Authoritative emergency helplines (`112`, `1070`, `1078`, `108`, `101`).

---

## 4. REST Synchronization Endpoints

| Method | Endpoint | Description |
|---|---|---|
| `GET` | `/api/v1/offline/manifest` | Returns list of all available offline packs with checksums and staleness thresholds. |
| `GET` | `/api/v1/offline/packs/{packId}` | Downloads the full emergency pack JSON. |
| `POST` | `/api/v1/offline/verify` | Validates a client's stored checksum and download timestamp against server state (`UP_TO_DATE`, `STALE`, `CHECKSUM_MISMATCH`, `NOT_FOUND`). |

---

## 5. Offline Integrity & Staleness Warning Invariant

When operating disconnected:
1. The UI displays a persistent offline indicator: `⚠️ OFFLINE CACHED MODE`.
2. All displayed advice is accompanied by the notice:
   > *"Live updates unavailable. Following verified offline safety guidelines. In immediate life-threatening danger, call 112 over cellular voice."*
3. If the downloaded pack timestamp exceeds `staleAfterHours`, the interface displays a high-visibility warning: `⚠️ CAUTION: Offline pack is stale (> X hours old). Seek active broadcast updates via transistor radio or official sirens.`
