# Human-In-The-Loop Support Workflow

## 1. Purpose & Guarantees

AI language models cannot observe real-time dynamic physical conditions on the ground. When a citizen asks about unverified roads, local water depths, or specific evacuation routes that lack authoritative confirmation, the system does not improvise or invent guidance. Instead, it escalates the query to trained human operators.

---

## 2. Ticket Lifecycle State Machine

A Support Ticket transitions through the following formal states:

```text
[OPEN] ──► [ASSIGNED] ──► [INVESTIGATING] ──► [RESPONSE_DRAFTED] ──► [VERIFIED] ──► [SENT_TO_CITIZEN] ──► [CLOSED]
```

1. **OPEN:** Generated automatically by `RagOrchestrator` / `EmergencySafetyEngine` (Outcome B or C) or manually requested by citizen.
2. **ASSIGNED:** Support operator accepts ownership of the ticket.
3. **INVESTIGATING:** Operator collects ground facts, contacts field engineers, or adds internal investigation notes (`ticket_investigation_notes`).
4. **RESPONSE_DRAFTED:** Operator drafts actionable citizen instructions and specifies the authoritative source (e.g., *"Executive Engineer, Water Resources Department"*).
5. **VERIFIED:** A senior supervisor or Section Chief reviews and approves the drafted response.
6. **SENT_TO_CITIZEN:** The verified answer is dispatched directly into the citizen's active conversation session.
7. **CLOSED:** Ticket is completed and archived for post-incident audit.

---

## 3. Promotion to Reusable Incident Intelligence

If an operator's verified response provides broadly useful ground knowledge (e.g. *"NH-27 Bridge at Km 42 is impassable; diversion active via State Highway 56"*), the operator or supervisor can click **"Promote to Incident Intelligence"**.

This action:
1. Creates an active `IncidentKnowledgeRecord` valid for the specified operational window (e.g. 24–48 hours).
2. Immediately makes this verified intelligence retrievable by the RAG engine for all other citizens asking about the same area.
3. Prevents duplicate operator investigations for identical regional questions.
