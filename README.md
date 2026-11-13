# SachetSaarthi

## AI-Powered Voice-First Conversational Emergency Assistance System

SachetSaarthi is an AI-powered, voice-first, multilingual, and accessibility-focused conversational emergency assistance system.

It is designed as a complementary citizen-assistance layer that works alongside India's existing official emergency warning infrastructure (C-DOT, NDMA, SACHET, CAP-based alert sources). It helps citizens understand official emergency warnings and receive contextual, safe, and understandable guidance through two-way conversations.

### What it does

- Helps citizens understand official emergency alerts.
- Supports voice-first interaction (speak instead of type).
- Supports Hindi, English, and Maithili (language priorities 1, 2, 3).
- Provides contextual, follow-up conversation capability.
- Delivers short, safe, understandable instructions.
- Operates in normal, weak-connectivity, and no-network modes.
- Provides accessibility features: audio, text, vibration, visual assistance.
- Never invents emergency instructions, rescue availability, shelter locations, evacuation routes, road conditions, helpline numbers, or government announcements.

### What it does NOT do

- Does not replace C-DOT, NDMA, SACHET, CAP, or Cell Broadcast infrastructure.
- Does not distribute official alerts independently.
- Does not fabricate emergency information.
- Does not claim delivery when no communication medium is available.

### Documentation-first project

This project follows a **documentation-first, development-later** principle. All Markdown documentation in this repository is the permanent source of truth for future development.

See [**docs/core/AGENTS.md**](./docs/core/AGENTS.md) for the operating constitution that every contributor and AI agent must follow.

### Repository structure

```
SachetSaarthi/
├── README.md                          # Root project README & quickstart
├── backend/                           # Spring Boot 3.4.3 / Java 22 modular backend
├── frontend/                          # Independent React 18 + TypeScript + Vite application
└── docs/                              # Comprehensive technical documentation & specifications
    ├── core/                          # Operating constitution, scope, requirements & rules
    │   ├── AGENTS.md                  # Operating constitution for all contributors & agents
    │   ├── PROJECT_OVERVIEW.md        # Project vision and architecture philosophy
    │   ├── PROJECT_SCOPE.md           # Scope boundaries & out-of-scope declarations
    │   ├── NON_NEGOTIABLE_RULES.md    # Hard project safety & architectural boundaries
    │   ├── REQUIREMENTS.md            # Functional & non-functional requirements
    │   ├── DEVELOPMENT_ROADMAP.md     # Phase-gated milestone roadmap
    │   ├── TECH_STACK.md              # Canonical technology stack & runtime specifications
    │   ├── DEPENDENCY_POLICY.md       # Approved dependency governance & zero-drift policy
    │   ├── CONTRIBUTING.md            # Contribution guidelines & code conventions
    │   ├── CHANGELOG.md               # Version history and milestone change logs
    │   ├── KNOWN_LIMITATIONS.md       # Honest boundary declarations & constraints
    │   └── IMPLEMENTATION_STATUS.md   # Overall implementation status matrix
    ├── architecture/                  # Canonical architecture diagrams & system specifications
    ├── frontend/                      # Modern React UI architecture, routing & API mappings
    ├── conversation/                  # Multi-turn dialogue, session & context management
    ├── ai/                            # RAG pipeline, LLM abstraction & prompt defense
    ├── alerts/                        # CAP 1.2 ingestion, validation & lifecycle management
    ├── voice/                         # Voice engine (ASR/TTS) & multilingual processing
    ├── backend/                       # API design, database schemas & setup guides
    ├── offline/                       # Offline hazard packs & two-way emergency sync
    ├── mobile/                        # PWA specs, mobile UX & accessibility protocols
    ├── security/                      # Threat models, privacy protection & deployment hardening
    ├── testing/                       # Verification strategies & test data policies
    ├── operations/                    # Monitoring, metrics & admin dashboard specs
    ├── governance/                    # Assumptions, glossary & risk mitigation plans
    ├── handover/                      # C-DOT evaluation & demonstration plans
    └── reports/                       # Milestone completion reports, audits & verification logs
```

### Status

- **Milestone 1 (Alert Ingestion Backend):** COMPLETE & verified (CAP 1.2 XML parser, XXE defense, alert lifecycle, PostgreSQL persistence).
- **Milestone 2 (Geospatial Intelligence):** COMPLETE & verified (PostgreSQL 18.6 + PostGIS 3.6.2, point-in-polygon, circular matching, CAP Update/Cancel).
- **Milestone 3 (Emergency Knowledge Management):** COMPLETE & verified (Multi-format text extraction, sentence chunking, approval workflow, provenance).
- **Milestone 4 (AI-Powered RAG Response Engine):** COMPLETE & verified (Multilingual single-turn RAG, Ollama `qwen2.5:3b`, boundary framing, prompt leakage detection, citation verification).
- **Milestone 5 (Conversation Engine & Multi-turn Dialogue):** COMPLETE & verified (Multi-turn session lifecycle, zero-knowledge `X-Conversation-Token` authorization, context summarization, alert revalidation).
- **Milestone 6 (Emergency Safety & Decision Validation Engine):** COMPLETE & verified (Deterministic safety rules, hallucination checking, helpline verification, zero-PII audit logging).
- **Milestone 7 (Voice Engine — ASR & TTS):** COMPLETE & verified (Audio validation, WAV TTS synthesizer, Web Speech API integration, SPI provider architecture).
- **Milestone 8 (Advanced Multilingual & Regional Language Intelligence):** COMPLETE & verified (Devanagari normalization, Hindi/Maithili classification, NDMA glossary, plain language simplification).
- **Milestone 9 (Citizen Progressive Web Application):** COMPLETE & verified (Offline-first responsive PWA shell, one-touch voice interactions, active alert banner).
- **Milestone 10 (Accessibility & Inclusive Design):** COMPLETE & verified (WCAG 2.1 Level AA compliance, high contrast, text scaling, screen reader support, voice read-aloud).
- **Milestone 11 (Offline & Low-Network Emergency Assistance):** COMPLETE & verified (Versioned hazard packs, SHA-256 cryptographic verification, staleness evaluation).
- **Milestone 12 (Alert Synchronization & Push Notification):** COMPLETE & verified (Web Push SPI, mock provider, subscription registry, vibration patterns).
- **Milestone 13 (Administrative Dashboard & Knowledge Management):** COMPLETE & verified (Web console at `/admin/index.html`, KPI metrics, knowledge review queue, safety audit log).
- **Milestone 14 (Security, Performance, Monitoring & Deployment):** COMPLETE & verified (Token-bucket rate limiter 60 req/min, Spring Boot 4 health indicators, unprivileged Dockerfile, docker-compose).
- **Milestone 15 (System Master Integration & Release Readiness):** COMPLETE & verified (Cross-subsystem master integration test, final system readiness report).
- **Frontend Integration & Modern React Application:** COMPLETE & verified (Independent React 18 + TypeScript + Vite SPA/PWA on port 5173, communicating with Spring Boot on port 8080 via Vite reverse proxy; 9/9 Vitest tests passing).

### Running the System Independently

The application runs as two decoupled, independently runnable services:

#### 1. Backend Service (Port 8080)
```powershell
# Option A: Run packaged JAR with H2 profile
java -jar "backend/app/target/sachetsaarthi-app-0.1.0-SNAPSHOT.jar" --spring.profiles.active=h2

# Option B: Run via Maven
cd backend
mvn -pl app spring-boot:run "-Dmaven.compiler.release=22" -Dspring-boot.run.profiles=h2
```
Backend health check: `http://localhost:8080/api/v1/health`

#### 2. Modern Frontend Service (Port 5173)
```powershell
cd frontend
npm install
npm run dev
```
Frontend Web Application: `http://localhost:5173/`  
- Emergency Alerts: `http://localhost:5173/alerts`  
- AI Assistant: `http://localhost:5173/assistant`  
- Voice Studio: `http://localhost:5173/voice`  
- Affected Areas & Map: `http://localhost:5173/areas`  
- Safety Guidelines: `http://localhost:5173/guidelines`  
- Notification Centre: `http://localhost:5173/notifications`  
- Settings & A11y: `http://localhost:5173/settings`  
- Admin Console: `http://localhost:5173/admin`  
- Offline Protocols: `http://localhost:5173/offline`

### Verification & Automated Testing

```powershell
# Backend Test Suite (250 automated tests)
cd backend
mvn test "-Dmaven.compiler.release=22"

# Frontend Test Suite (Vitest - 13 automated tests)
cd frontend
npm test

# Frontend Production Build (Typecheck + Bundling)
cd frontend
npm run build
```

See [APPLICATION_UI_IMPLEMENTATION_REPORT.md](./docs/reports/APPLICATION_UI_IMPLEMENTATION_REPORT.md), [FRONTEND_ARCHITECTURE.md](./docs/frontend/FRONTEND_ARCHITECTURE.md), [FRONTEND_RUN_GUIDE.md](./docs/frontend/FRONTEND_RUN_GUIDE.md), [FRONTEND_BACKEND_API_MAPPING.md](./docs/frontend/FRONTEND_BACKEND_API_MAPPING.md), and [FRONTEND_TEST_REPORT.md](./docs/reports/FRONTEND_TEST_REPORT.md).

### License

To be determined. Pending institutional review.
