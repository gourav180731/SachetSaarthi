# SachetSaarthi — Citizen Application Architecture (Milestone 9)

## 1. Overview and Purpose

The SachetSaarthi Citizen Application is a lightweight, responsive, accessible Progressive Web Application (PWA) designed to provide Indian citizens with immediate, voice-first and text-based emergency assistance.

In accordance with **Non-Negotiable Rule 1** and **Rule 5**, the Citizen Application is **strictly a complementary assistance layer**. It does not replace official CAP / Cell Broadcast / NDMA emergency broadcasts. It provides an immediate conversational interface where citizens can ask questions about an active emergency and receive verified, safe, and localized guidance.

---

## 2. Architecture Principles

1. **Voice-First and Multilingual:** One-tap audio recording and audio playback in English, Hindi, and Maithili.
2. **Lightweight & High Performance:** Zero external heavy framework dependencies. Pure standards-compliant HTML5, Modern CSS3, and Vanilla JavaScript (ES6+).
3. **PWA & Offline Capability:** Service Worker (`sw.js`) caches static shell assets (`index.html`, `app.css`, `app.js`, `manifest.json`) and provides an emergency offline fallback (`offline.html`) containing pre-cached safety protocols for floods, cyclones, and fires.
4. **Touch & Mobile First:** Primary action is a prominent microphone button (>= 80px diameter) with pulse animation during recording and minimum 48px touch targets for all interactive controls.
5. **No PII Retention:** No phone numbers, citizen identities, or mandatory accounts are required. Session tokens are ephemeral UUIDs stored in browser `sessionStorage`.

---

## 3. Component Architecture

```mermaid
flowchart TD
    subgraph Browser ["Citizen Device (Mobile / Desktop)"]
        UI["Citizen PWA Interface (index.html)"]
        SW["Service Worker (sw.js)"]
        Cache["Cache Storage (Static Shell + Fallback)"]
        Audio["Web Audio / MediaRecorder API"]
    end

    subgraph Backend ["SachetSaarthi Spring Boot Backend"]
        StaticCtl["ResourceHandler (/static/**)"]
        AlertAPI["Alert Query API (/api/v1/alerts/active)"]
        ConvAPI["Conversation API (/api/v1/conversations)"]
        VoiceAPI["Voice Engine API (/api/v1/voice)"]
        SafetyEngine["Emergency Safety Engine"]
    end

    UI --> SW
    SW --> Cache
    UI --> Audio
    UI -->|Active Alert Fetch| AlertAPI
    UI -->|Start Dialogue / Text Msg| ConvAPI
    UI -->|Record Audio / TTS Request| VoiceAPI
    ConvAPI --> SafetyEngine
```

---

## 4. Frontend Asset Inventory

| File Path | Purpose |
|---|---|
| `backend/app/src/main/resources/static/index.html` | Responsive HTML5 Single Page Application shell. |
| `backend/app/src/main/resources/static/css/app.css` | Accessible stylesheet with High-Contrast mode, Large-Text mode, and mobile layout. |
| `backend/app/src/main/resources/static/js/app.js` | Core interaction logic, `MediaRecorder` audio capture, REST API client, audio playback. |
| `backend/app/src/main/resources/static/manifest.json` | Web App Manifest for Android / iOS installability. |
| `backend/app/src/main/resources/static/sw.js` | Service Worker providing cache-first static shell and offline fallback. |
| `backend/app/src/main/resources/static/offline.html` | Standalone emergency offline survival advice and helpline directory. |

---

## 5. Security & Privacy Safeguards

- **Strict Audio Ephemerality:** Audio captured via the microphone is converted to standard WAV/WebM in memory and sent to `/api/v1/voice/conversations/{id}/messages`. Audio is never written to disk on either the browser or the server.
- **Content Security Policy Compatible:** Zero inline `eval()` scripts.
- **National Helplines Hardcoded:** Helplines `112` (National Emergency), `1070` (NDRF / State Emergency), and `1078` (Disaster Management) are anchored in the footer and immune to dynamic manipulation.
