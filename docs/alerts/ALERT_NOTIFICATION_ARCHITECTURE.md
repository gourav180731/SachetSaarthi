# SachetSaarthi — Alert Synchronization & Citizen Notification Architecture (Milestone 12)

## 1. Context and Architectural Boundaries

Official alert delivery in India is managed by national infrastructure such as Cell Broadcast, C-DOT CAP 1.2 feeds, and NDMA / SACHET systems.

In accordance with **Non-Negotiable Rule 1 & Rule 2**:
- SachetSaarthi is **strictly an assistance layer** and never replaces official alert infrastructure.
- SachetSaarthi's notification engine is an in-app and Web Push delivery mechanism that provides active citizens with live updates, cancellation notices, and emergency advisories during active disaster events.

---

## 2. Notification Dispatch Architecture

```mermaid
flowchart TD
    subgraph Ingest ["Alert Pipeline"]
        CAP["CAP 1.2 Ingest"]
        Manual["Manual Ingest (Dev/Staging)"]
        Lifecycle["Alert Lifecycle Manager"]
    end

    subgraph NotifEngine ["Notification Engine"]
        NotifService["CitizenNotificationService"]
        MemStream["Active Notification Log"]
        SubRegistry["Push Subscription Registry"]
    end

    subgraph Delivery ["Delivery Providers"]
        WebPushSPI["WebPushProvider SPI"]
        MockPush["MockWebPushProvider (Staging/Offline)"]
        VapidPush["VAPID Web Push Daemon (Prod)"]
    end

    subgraph Client ["Citizen Devices"]
        SW["Service Worker (sw.js push event)"]
        PWA["Citizen PWA Interface"]
    end

    CAP --> Lifecycle
    Manual --> Lifecycle
    Lifecycle -->|Alert Ingested / Updated / Cancelled| NotifService
    NotifService --> MemStream
    NotifService --> SubRegistry
    SubRegistry --> WebPushSPI
    WebPushSPI --> MockPush
    WebPushSPI --> VapidPush
    VapidPush -->|W3C Push Protocol| SW
    SW -->|Show Notification & Vibrate| PWA
```

---

## 3. Notification Priorities & Emergency Classifications

| Priority | Criteria | Vibration & Interaction |
|---|---|---|
| `URGENT_LIFE_SAFETY` | Severe/Extreme CAP alerts, flash flood immediate warnings, cyclone landfall | Intense vibration pattern `[200, 100, 200, 100, 400]`, persistent notification requiring citizen dismissal. |
| `HIGH` | Weather warnings, river rise advisories, shelter availability updates | Standard vibration and banner. |
| `NORMAL` | Knowledge pack update, safety preparation checklists | Quiet notification banner. |
| `LOW` | System maintenance notices, test broadcasts | Silent in-app badge update. |

---

## 4. REST Endpoints

| Method | Endpoint | Description |
|---|---|---|
| `GET` | `/api/v1/notifications/active` | Retrieves non-expired notifications filtered by optional `lang` parameter. |
| `POST` | `/api/v1/notifications/subscribe` | Registers browser Web Push endpoint and cryptographic keys (`p256dh`, `auth`). |
| `POST` | `/api/v1/notifications/unsubscribe` | Removes endpoint from notification dispatch registry. |
| `POST` | `/api/v1/notifications/broadcast` | Broadcasts emergency advisory or NDMA situational update to citizens. |
