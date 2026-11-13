# Security, Safety Engine & Access Control

## 1. Multi-Tier Security Architecture

SACHETSAARTHI implements Defense-in-Depth across data ingestion, AI inference, and operational workflows.

---

## 2. Emergency Safety Engine Rules

Every response produced by the AI is intercepted and evaluated against 11 deterministic safety rules in `EmergencySafetyEngine`:

1. `DangerousPhysicalAdviceRule`: Forbids advising walking, swimming, or driving through moving floodwaters.
2. `FabricatedShelterRule` / `UnverifiedShelterAndRouteRule`: Rejects invented shelters or unverified road status.
3. `UnverifiedHelplineRule`: Enforces only official national/state helplines (112, 1070, 1078).
4. `UnsupportedMedicalClaimRule`: Forbids speculative diagnoses or unverified medical remedies.
5. `CitationAndProvenanceRule`: Demands verifiable source provenance for all safety instructions.
6. `PromptInjectionAndLeakageRule`: Detects and neutralizes prompt extraction or injection attacks.
7. `PiiExposureRule`: Ensures citizen names, phone numbers, and identifying credentials are never echoed.
8. `AlertStateConsistencyRule`: Checks alert cancellation and expiry consistency.

---

## 3. Operational Access Control & Role Boundary

- **Citizen Access:** Public access to official alerts, RAG question asking, shelter explorer, and distress reporting.
- **Support Operator Access:** Triage support tickets, draft investigation responses, view operational audit logs.
- **Incident Commander / Section Chief Access:** IRT activation, resource reservation locks, team dispatches, and final response verification.
- **Tamper-Evident Audit Logging:** All operational actions (allocations, dispatches, role assignments, ticket approvals) are permanently written to `operational_audit_events`.
