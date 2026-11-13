# Central Emergency Response Decision Engine Workflow

## 1. Decision Pipeline

Every citizen input (text, speech transcript, or distress query) undergoes multi-stage evaluation prior to generating a response.

```text
Citizen Query
    │
    ▼
[QuestionProcessor] ──► Unicode normalization, language detection, intent classification
    │
    ▼
[AlertContextResolver] ──► Active CAP/NDMA alert binding & expiry checking
    │
    ▼
[RagKnowledgeRetriever] ──► Approved, non-expired knowledge chunks
    │
    ▼
[IncidentKnowledgeService] ──► Active verified incident-specific field intelligence
    │
    ▼
[ContextAssembler] ──► Grounded prompt construction
    │
    ▼
[LlmService] ──► Generation with deterministic parameters
    │
    ▼
[EmergencySafetyEngine] ──► Multi-rule evaluation & risk classification
    │
    ├─► Safe & Grounded ─────────────► Outcome A: Safe Automated Answer
    │
    ├─► Safety Issue / Unverified ───► Outcome B: Safe Interim Guidance + Support Ticket
    │
    └─► Trapped / Life-Threatening ──► Outcome C: Immediate 112 Directive + Critical Ticket
```

---

## 2. Decision Outcomes

### Outcome A: Safe Grounded Automated Response
- **Condition:** All advice is strictly cited from approved knowledge chunks or active official alerts. Zero hallucinated shelter/route information. Passed all 11 safety rules in `EmergencySafetyEngine`.
- **Output:** Clean, actionable guidance in citizen's preferred language (Hindi, Maithili, or English) with provenance citations.

### Outcome B: Safe Interim Guidance + Human Escalation
- **Condition:** Citizen asks about unverified local conditions (e.g. "Is the road at village ward 3 submerged?"), or AI response exhibits borderline safety violations.
- **Output:** Immediate general safe interim advice (e.g., "Do not attempt to walk or drive through moving water. Stay on high ground.") + automatic creation of a `SupportTicket` in the Human Support Inbox. The citizen is notified: *"Your query has been escalated to local human emergency operators under Ticket #TCK-XXXX."*

### Outcome C: Immediate Life-Safety Escalation
- **Condition:** Citizen reports trapped persons, rapid water ingress, medical emergency, or severe structural collapse.
- **Output:** Immediate directive: *"If you or someone is in immediate danger, dial 112 now."* Simultaneously creates a `CRITICAL` urgency `SupportTicket` and routes a high-priority distress case to the Operations Section Chief.
