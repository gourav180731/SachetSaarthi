# SachetSaarthi — Frontend Rebuild Plan (React + TypeScript + Vite)

**Project:** SachetSaarthi — AI-Powered Voice-First Conversational Emergency Assistance System  
**Objective:** Build a complete, professional, modern, independently runnable frontend using React, TypeScript, and Vite on port 5173, communicating seamlessly with the existing Spring Boot backend on port 8080.  
**Author:** DeepMind Advanced Agentic Coding Team  
**Date:** November 2026  
**Status:** READY FOR EXECUTION (Phase 1 Complete)

---

## 1. Executive Overview & Goals

The SachetSaarthi system currently serves vanilla static HTML, CSS, and JavaScript from Spring Boot at `http://localhost:8080/`. While functionally verified, a modern, production-grade emergency response application requires a decoupled, modular, type-safe, component-driven frontend architecture.

### Primary Objectives:
1. **Independent Execution:** The frontend must run independently via Vite on `http://localhost:5173` with fast hot-module replacement (HMR), while the backend runs independently on `http://localhost:8080`.
2. **Dual-Application Support:** Deliver both the citizen-facing conversational PWA and the administrative emergency operations dashboard within a unified, modern React Single Page Application (SPA).
3. **Preserve All Backend Contracts:** Zero alterations to existing working backend endpoints, DTO contracts, or security tokens. The frontend consumes real backend REST endpoints.
4. **Voice-First & Multilingual Excellence:** Full support for `MediaRecorder` audio capture (WebM/Opus, OGG, WAV), 30-second recording timeout, binary PCM WAV speech playback, browser Web Speech API fallback, and multilingual intelligence (Hindi, English, Maithili).
5. **Universal Accessibility (WCAG 2.1 AA):** High contrast toggle, font scaling, keyboard-first navigation, live ARIA announcements, and screen reader optimizations.
6. **Robust Offline & Low-Network Resilience:** PWA service worker caching with static NDMA SOP emergency guidelines and 24/7 statutory helplines.

---

## 2. Technology Stack & Tools

| Component | Selected Technology | Purpose & Rationale |
|---|---|---|
| **Framework** | React 18+ | Declarative, component-based UI with rich ecosystem and reactive state management. |
| **Language** | TypeScript 5+ | Strict compile-time type safety across all emergency DTOs, API contracts, and voice streams. |
| **Build Tool & Server** | Vite 5+ | Sub-second dev server startup, optimized Rollup production bundling, and built-in reverse proxy. |
| **Routing** | React Router v6 | Declarative client-side routing for `/` (Citizen App), `/admin` (Operations Console), and `/offline` (Safety Baseline). |
| **Styling** | Modern CSS Modules / PostCSS with Design Tokens | Clean, zero-runtime overhead, responsive dark/high-contrast emergency theme with standard color tokens. |
| **Icons** | Lucide React | Lightweight, accessible SVG icons for microphones, speakers, warning triangles, shields, and dials. |
| **HTTP Client** | Native `fetch` with Type-Safe API Clients | Zero external bundle bloat, handles binary `Blob` streams, multipart forms, and custom security headers cleanly. |
| **Testing** | Vitest + React Testing Library | Blazing fast unit and component integration testing mirroring Vite's configuration. |

---

## 3. Directory Structure Specification

```
frontend/
├── index.html                           # Root HTML template with viewport & accessibility landmarks
├── package.json                         # Dependencies & scripts (dev, build, test, lint)
├── tsconfig.json                        # Strict TypeScript configuration
├── tsconfig.node.json                   # Vite Node configuration
├── vite.config.ts                       # Vite server (port 5173), proxy to port 8080, build options
├── public/
│   ├── manifest.json                    # PWA Web App Manifest
│   ├── sw.js                            # PWA Service worker with static offline caching
│   ├── favicon.ico
│   └── icons/                           # 192x192 and 512x512 app icons
└── src/
    ├── main.tsx                         # React application entrypoint
    ├── App.tsx                          # Root application component with Router and Accessibility Provider
    ├── index.css                        # Global CSS variables, reset, high-contrast, and focus-visible styles
    ├── types/                           # Strict TypeScript types
    │   ├── alert.ts                     # AlertResponse, Severity, Urgency, Area, Coordinates
    │   ├── conversation.ts              # ConversationSession, Message, Citation, Intent
    │   ├── voice.ts                     # VoiceTurnResponse, TranscriptionResult, AudioFormat
    │   ├── admin.ts                     # AdminSession, Metrics, PendingDoc, SafetyLog
    │   └── notification.ts              # PushSubscription, CitizenNotification
    ├── services/                        # Backend REST API clients
    │   ├── api.ts                       # Base fetch wrapper, error handling, base URL resolution
    │   ├── alertService.ts              # getActiveAlerts(), getAlertById()
    │   ├── conversationService.ts       # startSession(), sendMessage(), getHistory()
    │   ├── voiceService.ts              # sendVoiceMessage(), speakText(), transcribe()
    │   ├── adminService.ts              # login(), logout(), getMetrics(), reviewDocument()
    │   └── notificationService.ts       # subscribe(), unsubscribe(), getActive()
    ├── contexts/                        # React Context state providers
    │   ├── AccessibilityContext.tsx     # High contrast, font scale, screen reader mode
    │   ├── ConversationContext.tsx      # Multi-turn state, history, active alert binding
    │   └── AdminAuthContext.tsx         # Admin token, role, login/logout, session expiry
    ├── hooks/                           # Custom React hooks
    │   ├── useVoiceRecorder.ts          # MediaRecorder lifecycle, format detection, 30s timer
    │   ├── useAudioPlayer.ts            # Binary WAV Blob playback, cancel, Web Speech fallback
    │   ├── useActiveAlerts.ts           # Alert polling, tab selection, auto-refresh
    │   └── useOnlineStatus.ts           # Navigator.onLine reactive listener
    ├── components/
    │   ├── common/                      # Shared reusable UI atoms
    │   │   ├── Header.tsx               # Brand logo, online badge, language switcher
    │   │   ├── HelplineFooter.tsx       # 112, 1070, 1078, 108, 101 statutory numbers
    │   │   ├── AccessibilityBar.tsx     # Font scale, contrast toggle, push notification button
    │   │   └── Modal.tsx                # Accessible dialog overlay
    │   ├── citizen/                     # Citizen PWA components
    │   │   ├── AlertBanner.tsx          # Emergency alert cards with severity badges & tabs
    │   │   ├── ChatHistory.tsx          # Scrollable message list with citation accordions
    │   │   ├── MessageBubble.tsx        # Citizen vs Assistant message with TTS audio button
    │   │   ├── TypingIndicator.tsx      # Animated pulsing dots with Devanagari loading text
    │   │   └── VoiceInputPanel.tsx      # Large microphone button, pulsing recording state, text input
    │   └── admin/                       # Admin Operations Console components
    │       ├── AdminLoginModal.tsx      # Credential modal for admin key / password
    │       ├── MetricsOverview.tsx      # Operational KPI cards (alerts, docs, violations)
    │       ├── PendingReviewTable.tsx   # Knowledge document review & approval actions
    │       ├── SafetyAuditLogTable.tsx  # Intercepted safety violations and actions
    │       └── LiveAlertsTable.tsx      # Real-time alert feed monitor
    └── pages/
        ├── CitizenPage.tsx              # Main citizen emergency assistance screen (`/`)
        ├── AdminPage.tsx                # Administrative review and safety console (`/admin`)
        ├── OfflinePage.tsx              # Pre-cached NDMA SOP baseline emergency protocols (`/offline`)
        └── NotFoundPage.tsx             # 404 fallback page
```

---

## 4. API Integration & Contract Mapping

All frontend services will target `/api/v1/*`. In development, Vite will proxy `/api` requests to `http://localhost:8080`.

| Frontend Service Call | Backend REST Endpoint | Request Data | Response Format | Security / Headers |
|---|---|---|---|---|
| `alertService.getActiveAlerts()` | `GET /api/v1/alerts/active` | None | `AlertResponse[]` | Public |
| `conversationService.startSession()` | `POST /api/v1/conversations/start` | `{ alertId, preferredLanguage }` | `{ conversationId, ownershipToken, status }` | Public |
| `conversationService.sendMessage()` | `POST /api/v1/conversations/{id}/messages` | `{ message, preferredLanguage }` | `ConversationTurnResponse` | `X-Conversation-Token: <token>` |
| `voiceService.sendVoiceTurn()` | `POST /api/v1/voice/conversations/{id}/messages` | Multipart: `file`, `language`, `speed` | `VoiceMessageResponse` | `X-Conversation-Token: <token>` |
| `voiceService.speakText()` | `POST /api/v1/voice/speak` | `{ text, language, speed }` | Binary `byte[]` (`audio/wav`) | Public |
| `notificationService.subscribe()` | `POST /api/v1/notifications/subscribe` | `{ endpoint, p256dhKey, authSecret, preferredLanguage }` | `{ status: "SUBSCRIBED", totalSubscribers }` | Public |
| `adminService.login()` | `POST /api/v1/admin/auth/login` | `{ username, password }` | `{ authenticated: true, token, role, expiresAt }` | Public |
| `adminService.checkStatus()` | `GET /api/v1/admin/auth/status` | None | `{ authenticated: true, username, role }` | `X-Admin-Session-Token` & `X-Admin-Api-Key` |
| `adminService.logout()` | `POST /api/v1/admin/auth/logout` | None | `{ authenticated: false, status: "LOGGED_OUT" }` | `X-Admin-Session-Token` & `X-Admin-Api-Key` |
| `adminService.getMetrics()` | `GET /api/v1/admin/dashboard/metrics` | None | `AdminDashboardMetrics` | `X-Admin-Session-Token` (`ROLE_ADMIN`) |
| `adminService.getPendingKnowledge()` | `GET /api/v1/admin/knowledge/pending` | None | `KnowledgeDocument[]` | `X-Admin-Session-Token` (`ROLE_ADMIN`) |
| `adminService.approveDocument()` | `POST /api/v1/admin/knowledge/{id}/approve` | `{ reason, versionId }` | `{ documentId, status: "APPROVED", reviewer }` | `X-Admin-Session-Token` (`ROLE_ADMIN`) |
| `adminService.rejectDocument()` | `POST /api/v1/admin/knowledge/{id}/reject` | `{ reason, versionId }` | `{ documentId, status: "REJECTED", reviewer }` | `X-Admin-Session-Token` (`ROLE_ADMIN`) |
| `adminService.getSafetyLogs()` | `GET /api/v1/admin/safety/logs` | None | `SafetyAuditLog[]` | `X-Admin-Session-Token` (`ROLE_ADMIN`) |

---

## 5. Phased Implementation Roadmap

### Phase 1: Inspection & Plan Approval (Current Step)
- [x] Inspect existing static PWA assets, admin console, and backend REST APIs.
- [x] Author comprehensive `FRONTEND_REBUILD_PLAN.md`.
- [x] Await user approval before starting filesystem edits or scaffolding.

### Phase 2: Project Scaffolding & Configuration
- Initialize `frontend/` directory with `package.json`, `vite.config.ts`, `tsconfig.json`, `index.html`.
- Configure Vite development server: port 5173, CORS proxy forwarding `/api` to `http://localhost:8080`.
- Install dependencies: `react`, `react-dom`, `react-router-dom`, `lucide-react`, and dev dependencies (`vite`, `typescript`, `@types/react`, `vitest`).
- Define core styling tokens: dark emergency theme, accessible contrast values, Devanagari typography.

### Phase 3: Core Domain Types & API Services
- Build type-safe interfaces in `frontend/src/types/`.
- Implement robust HTTP service modules in `frontend/src/services/` with error interception (401 session expiry, 403 access denial, 503 offline fallback).
- Build `AccessibilityContext`, `ConversationContext`, and `AdminAuthContext`.

### Phase 4: Citizen PWA Application
- Build `Header`, `AccessibilityBar`, `HelplineFooter`.
- Build `AlertBanner` with dynamic severity coloration and active alert tab switching.
- Build `ChatHistory` and `MessageBubble` with source citation accordions and limitations notices.
- Build `VoiceInputPanel` and `useVoiceRecorder` with cross-browser WebM/OGG/WAV recording and 30s auto-stop.
- Build `useAudioPlayer` with binary WAV blob playback and browser Web Speech API fallbacks.
- Build `OfflinePage` with pre-compiled NDMA SOP guidance and offline cache worker.

### Phase 5: Admin Operations Console
- Build `AdminLoginModal` with secure credential handling and session persistence in `sessionStorage`.
- Build `MetricsOverview` rendering real-time KPI statistics.
- Build `PendingReviewTable` with document preview, approval, and rejection workflows.
- Build `SafetyAuditLogTable` and `LiveAlertsTable`.
- Enforce role-based UI restrictions (disabling destructive review actions for `AUDITOR` accounts).

### Phase 6: Testing & Verification
- Unit and component tests with Vitest for API services, voice hooks, and UI components.
- Run frontend build (`npm run build`) ensuring zero TypeScript compilation or lint errors.
- Run concurrent end-to-end integration test proving Vite on port 5173 communicates with Spring Boot on port 8080.
- Verify full backend regression test suite passes with zero failures.

### Phase 7: Documentation & Deliverables
- Author `FRONTEND_ARCHITECTURE.md`, `FRONTEND_RUN_GUIDE.md`, `FRONTEND_BACKEND_API_MAPPING.md`, `FRONTEND_TEST_REPORT.md`.
- Update repository `README.md` and `IMPLEMENTATION_STATUS.md`.

---

## 6. Dual-Process Execution Model

```
+------------------------------------+        HTTP /api/v1/*        +-----------------------------------+
|          React + Vite              |  -------------------------->  |        Spring Boot 4.1.2          |
|      (Frontend on Port 5173)       |  <--------------------------  |      (Backend on Port 8080)       |
|                                    |         (CORS / Proxy)        |                                   |
|  - Citizen Emergency PWA           |                               |  - Alert Ingestion & Geo Matching |
|  - Voice Recording & TTS Playback  |                               |  - AI RAG Engine (Qwen 2.5 3B)    |
|  - Admin Operations Dashboard      |                               |  - Multi-Turn Conversation Memory |
|  - WCAG 2.1 AA Accessibility       |                               |  - Admin Auth & Safety Auditing   |
+------------------------------------+                               +-----------------------------------+
```

### Development Startup:
- **Terminal 1 (Backend):**
  ```bash
  cd backend
  mvn spring-boot:run -Dmaven.compiler.release=22
  ```
- **Terminal 2 (Frontend):**
  ```bash
  cd frontend
  npm install
  npm run dev
  ```
- **URLs:**
  - Citizen App: `http://localhost:5173/`
  - Admin Dashboard: `http://localhost:5173/admin`
  - Backend API: `http://localhost:8080/api/v1/*`
