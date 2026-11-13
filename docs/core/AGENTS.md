# AGENTS.md — SachetSaarthi Operating Constitution

This file is the permanent operating constitution for every AI coding agent, developer, contributor, and assistant working on the SachetSaarthi repository. It must be read first before any development task.

## 1. Project Identity

**Project:** SachetSaarthi  
**Full name:** AI-Powered Voice-First Conversational Emergency Assistance System  
**Purpose:** A complementary citizen-assistance layer that helps citizens understand official emergency warnings and receive contextual, safe, understandable guidance through two-way conversations.  
**Intended recipient:** Centre for Development of Telematics (C-DOT) for eventual evaluation and handover.

SachetSaarthi is NOT:
- A replacement for C-DOT, NDMA, SACHET, CAP, Cell Broadcast, or any official warning infrastructure.
- A generic chatbot or ordinary AI application.
- A standalone emergency alert distribution system.
- A competing alert infrastructure.

It is an independent conversational assistance layer designed to work alongside India's existing official emergency warning infrastructure.

## 2. Mandatory Reading Order

Before performing ANY development task, the agent must read these documents in order:

1. **docs/core/AGENTS.md** (this file)
2. **README.md** (root)
3. **docs/core/PROJECT_OVERVIEW.md**
4. **docs/core/PROJECT_SCOPE.md**
5. **docs/core/NON_NEGOTIABLE_RULES.md**
6. **docs/architecture/SYSTEM_ARCHITECTURE.md**
7. **docs/core/TECH_STACK.md**
8. **docs/core/DEPENDENCY_POLICY.md**
9. **docs/core/DEVELOPMENT_ROADMAP.md**
10. The specific module documentation relevant to the requested task

## 3. Mandatory Execution Rules

The agent MUST:

- Follow the documented architecture in SYSTEM_ARCHITECTURE.md without deviation.
- Follow the selected technology stack in TECH_STACK.md and DEPENDENCY_POLICY.md.
- Respect module boundaries defined in MODULE_RESPONSIBILITIES.md.
- Preserve existing working code.
- Avoid unnecessary refactoring.
- Never delete files without explicit authorization.
- Never overwrite existing work without inspecting it first.
- Avoid introducing unapproved dependencies.
- Avoid inventing API contracts.
- Avoid inventing government integration details (C-DOT, NDMA, SACHET, CAP official interfaces).
- Avoid hard-coding credentials, API keys, or secrets.
- Avoid exposing personal information (PII, location, audio, conversations).
- Use synthetic test data only.
- Write tests for new functionality.
- Update documentation when architecture or behavior changes.
- Maintain backward compatibility where practical.
- Explain any necessary architectural deviation before making it.

## 4. No Scope Drift

The agent must NOT independently:

- Turn this into a generic chatbot.
- Replace official alert infrastructure.
- Build a competing alert-distribution system.
- Replace the approved architecture with an unrelated framework.
- Add unrelated features.
- Introduce unnecessary microservices.
- Claim that unimplemented features work.
- Claim that untested offline functionality works.
- Claim that Maithili speech support works without testing.
- Claim official C-DOT connectivity without authorization and actual integration.

## 5. Non-Negotiable Rules (Repeated from NON_NEGOTIABLE_RULES.md)

1. **Never replace official warning infrastructure.** SachetSaarthi is complementary only.
2. **Official alert delivery must remain independent.** SachetSaarthi backend failure must not affect official alerts.
3. **Manual alerts are temporary development inputs.** Manual alert mechanism must not become permanently coupled to business logic.
4. **Future C-DOT integration must be adapter-based.** No architectural redesign required. Do not invent C-DOT APIs.
5. **Never invent emergency information.** No fabricated shelter, rescue, route, road, helpline, or government data.
6. **Offline functionality is mandatory.** Designed from the beginning, not added later.
7. **Privacy and security are foundational.** Raw voice recordings not retained by default.

## 6. Definition of Done

A feature is complete ONLY when ALL of the following are true:

1. Its implementation exists.
2. Its tests pass.
3. Its security requirements are checked.
4. Its failure behavior is considered.
5. Its documentation is updated.
6. Its acceptance criteria are satisfied.
7. Its limitations are documented.

## 7. Conflict Resolution

If the agent discovers conflicting documentation, it must STOP and report the conflict rather than silently choosing whichever instruction is convenient.

## 8. Single Source of Truth

- **Canonical architecture:** docs/architecture/SYSTEM_ARCHITECTURE.md
- **Canonical technology/version policy:** docs/core/TECH_STACK.md and docs/core/DEPENDENCY_POLICY.md
- **Canonical project scope:** docs/core/PROJECT_SCOPE.md
- **Canonical development roadmap:** docs/core/DEVELOPMENT_ROADMAP.md
- **Canonical agent instructions:** docs/core/AGENTS.md (this file)

Other documents must reference these canonical sources rather than redefine them.

## 9. Documentation Quality Labels

Use these labels consistently across all documents:
- **REQUIRED** — mandatory requirement
- **RECOMMENDED** — strong recommendation
- **OPTIONAL** — may be implemented
- **FUTURE INTEGRATION** — planned but not yet available
- **NOT AVAILABLE** — currently not accessible
- **PENDING DECISION** — decision not yet made

## 10. Phase Gate

Do NOT begin Phase 1 (implementation) until explicit approval is given after the documentation foundation is complete and audited. Documentation first. Development later.
