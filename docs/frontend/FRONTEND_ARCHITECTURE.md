# SachetSaarthi — Frontend Architecture

## 1. System Overview

SachetSaarthi's frontend is a modern, responsive, voice-first Single Page Application (SPA) and Progressive Web Application (PWA) built with **React 18**, **TypeScript**, and **Vite**.

It operates completely decoupled from the Spring Boot backend, running on port `5173` during development, while communicating with the Spring Boot backend on port `8080` via a dedicated Vite development proxy.

```
┌────────────────────────────────────────────────────────────┐
│                    Browser Client                          │
│                                                            │
│   ┌──────────────────────────┐  ┌───────────────────────┐  │
│   │   Citizen Interface      │  │    Admin Console      │  │
│   │  (Accessible Voice PWA)  │  │  (Review & Monitoring)│  │
│   └─────────────┬────────────┘  └───────────┬───────────┘  │
│                 │                           │              │
│                 ▼                           ▼              │
│   ┌─────────────────────────────────────────────────────┐  │
│   │               React Context & Custom Hooks          │  │
│   │  • AccessibilityContext     • ConversationContext   │  │
│   │  • AdminAuthContext         • useVoiceRecorder      │  │
│   │  • useAudioPlayer           • useActiveAlerts       │  │
│   └──────────────────────────┬──────────────────────────┘  │
│                              │                             │
│                              ▼                             │
│   ┌─────────────────────────────────────────────────────┐  │
│   │                Frontend Service Layer               │  │
│   │  • alertService             • conversationService   │  │
│   │  • voiceService             • adminService          │  │
│   │  • notificationService      • api (fetch wrapper)   │  │
│   └──────────────────────────┬──────────────────────────┘  │
└──────────────────────────────┼─────────────────────────────┘
                               │
                HTTP / HTTPS   ▼ (Port 5173 -> Port 8080 proxy)
┌────────────────────────────────────────────────────────────┐
│                Spring Boot Backend (Port 8080)             │
│   ┌─────────────────┐ ┌─────────────────┐ ┌──────────────┐ │
│   │ AlertController │ │  VoiceEngine    │ │ Conversation │ │
│   └─────────────────┘ └─────────────────┘ └──────────────┘ │
│   ┌─────────────────┐ ┌─────────────────┐ ┌──────────────┐ │
│   │ AdminController │ │ KnowledgeBase   │ │ Notification │ │
│   └─────────────────┘ └─────────────────┘ └──────────────┘ │
└────────────────────────────────────────────────────────────┘
```

---

## 2. Directory Structure

The frontend application resides cleanly within the `frontend/` directory:

```
frontend/
├── index.html                     # HTML entry point with meta tags & PWA manifest link
├── package.json                   # Dependencies (React 18, React Router 6, Lucide, Vitest)
├── tsconfig.json                  # TypeScript compiler settings & Vite client types
├── vite.config.ts                 # Vite bundler configuration & /api reverse proxy
├── public/
│   ├── manifest.json              # Web App Manifest for mobile PWA installation
│   └── favicon.ico                # Emergency beacon favicon
└── src/
    ├── main.tsx                   # React root entry point
    ├── App.tsx                    # React Router configuration & Context Providers
    ├── index.css                  # Design tokens, high contrast, focus styles, responsive media
    ├── types/                     # Strict TypeScript interfaces matching backend DTOs
    │   ├── alert.ts               # CAP Alert, Area, Info, GeoJSON interfaces
    │   ├── conversation.ts        # Turn responses, message roles, sources, tokens
    │   ├── voice.ts               # ASR Transcription, TTS Speak, Voice Turns
    │   ├── admin.ts               # Admin Metrics, Review, Audit, Auth DTOs
    │   └── notification.ts        # Broadcast notifications, channels, delivery logs
    ├── services/                  # Clean API client services using fetch
    │   ├── api.ts                 # Resilient HTTP request helper with error handling
    │   ├── alertService.ts        # Fetch active alerts, spatial queries, alert details
    │   ├── conversationService.ts # Session creation, multi-turn messages, session close
    │   ├── voiceService.ts        # Audio transcription (ASR), synthesis (TTS), voice turns
    │   ├── adminService.ts        # Admin login/logout, metrics, pending reviews, audit logs
    │   └── notificationService.ts # Notification feeds and read statuses
    ├── contexts/                  # Centralized state management
    │   ├── AccessibilityContext.tsx # Font sizing, High Contrast, Language (hi/mai/en), Screen Reader
    │   ├── ConversationContext.tsx  # Multi-turn chat session, token ownership, active alert link
    │   └── AdminAuthContext.tsx     # Dynamic admin session token, role permissions, login modal
    ├── hooks/                     # Reusable behavioral custom hooks
    │   ├── useVoiceRecorder.ts    # WebM/Opus, OGG, WAV recording with 30s auto-stop
    │   ├── useAudioPlayer.ts      # Binary WAV audio player with Web Speech API fallback
    │   ├── useActiveAlerts.ts     # Real-time alert polling & filtering
    │   └── useOnlineStatus.ts     # Navigator online/offline detection & offline banner
    ├── components/
    │   ├── common/                # Shared layout components
    │   │   ├── Header.tsx         # Responsive header, live network badge, admin link
    │   │   ├── AccessibilityBar.tsx # Font scaling (+/-), contrast toggle, language switch
    │   │   └── HelplineFooter.tsx # Emergency numbers (112, 1070, 1078), official disclaimers
    │   ├── citizen/               # Citizen-facing emergency UI
    │   │   ├── AlertBanner.tsx    # Priority alert banner with severity badges & expandable details
    │   │   ├── ChatHistory.tsx    # Message turn history with auto-scroll
    │   │   ├── MessageBubble.tsx  # Accessible chat bubble, citations, voice replay button
    │   │   ├── TypingIndicator.tsx# Visual indicator during LLM retrieval/generation
    │   │   └── VoiceInputPanel.tsx# Push-to-talk mic button, audio waveforms, text fallback
    │   └── admin/                 # Authorized administrator console
    │       ├── AdminLoginModal.tsx    # Dynamic session authentication dialog
    │       ├── MetricsOverview.tsx    # High-level statistics: alerts, sessions, reviews
    │       ├── PendingReviewTable.tsx # Document review, approval, and rejection
    │       ├── SafetyAuditLogTable.tsx# Audit trail for safety violations and actions
    │       └── LiveAlertsTable.tsx    # Currently active CAP emergency alerts
    ├── pages/                     # Routed views
    │   ├── CitizenPage.tsx        # Citizen emergency assistance interface
    │   ├── AdminPage.tsx          # Administrator control center & review dashboard
    │   ├── OfflinePage.tsx        # Offline emergency protocols & emergency contacts
    │   └── NotFoundPage.tsx       # 404 fallback page
    └── __tests__/                 # Automated test suite using Vitest
        ├── AlertBanner.test.tsx
        ├── alertService.test.ts
        ├── conversationService.test.ts
        └── adminService.test.ts
```

---

## 3. Key Design Principles & Requirements

### 3.1 Strict Security & Token Handling
- **No Hardcoded Secrets:** All requests use dynamic sessions or configurable environment properties (`VITE_API_BASE_URL`).
- **Dynamic Admin Authentication:** The admin console uses dynamic session tokens generated via `POST /api/v1/admin/auth/login` and sent as `X-Admin-Session-Token` or `Authorization: Bearer`. Static developer keys (`X-Admin-Api-Key`) are supported via optional configuration.
- **Conversation Session Ownership:** Every citizen conversation creates a cryptographic session token sent via the `X-Conversation-Token` header, ensuring zero message snooping or session tampering.

### 3.2 Voice-First & Multilingual Support
- **MediaStream Recording:** High-fidelity microphone capture via `MediaRecorder` supporting standard audio formats (`audio/webm`, `audio/ogg`, `audio/wav`).
- **Dual Playback Engine:** First attempts playing high-fidelity WAV speech synthesized by backend TTS; automatically falls back to browser `window.speechSynthesis` if offline or under network constraint.
- **Languages:** Primary focus on Hindi (`hi`), Maithili (`mai`), and English (`en`), with immediate UI localization and language metadata passed to conversational endpoints.

### 3.3 WCAG 2.1 AA Accessibility
- **High Contrast Mode:** Dedicated high-contrast styling tokens (`body.high-contrast`) ensuring contrast ratios >= 7:1.
- **Keyboard Operability:** Visible `:focus-visible` outline rings (3px cyan/blue) on all interactive controls.
- **Font Rescaling:** Interactive font size modifier adjusting root `font-size` without breaking layout geometry.
- **Reduced Motion:** Automatic suppression of animations for users with `prefers-reduced-motion: reduce`.
- **Screen Reader Announcements:** Dynamic `aria-live="polite"` regions for typing indicators and incoming messages.

### 3.4 Resilient Offline Capabilities
- **Network Awareness:** `useOnlineStatus` hook immediately alerts citizens when connectivity drops.
- **Offline Emergency Guide:** Dedicated offline emergency protocol (`/offline`) providing essential offline first-aid, evacuation rules, and helpline directories without requiring server round-trips.
- **PWA Manifest:** Full Web App Manifest enables home-screen installation on Android and iOS devices.
