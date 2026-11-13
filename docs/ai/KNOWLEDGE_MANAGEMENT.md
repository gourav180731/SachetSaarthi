# Knowledge Management — SachetSaarthi

## 1. Document Title

Knowledge Management — SachetSaarthi

## 2. Purpose

This document defines the emergency knowledge repository management: ingestion, approval, versioning, expiry, categorization, and source attribution. Only approved knowledge documents are used for emergency guidance.

## 3. Knowledge Repository Principles

- Only approved knowledge sources used for emergency guidance.
- Every document has source identity, approval status, version, dates.
- Official instructions separated from general explanatory material.
- Documents versioned and expired where applicable.
- Admin approval workflow required before documents are retrievable.

## 4. Knowledge Document Lifecycle

```
Ingested → Pending → Approved/Rejected → [Active] → [Expired/Archived]
```

| State | Description |
|-------|-------------|
| Ingested | Document added to repository. |
| Pending | Awaiting admin approval. |
| Approved | Approved for RAG retrieval. |
| Rejected | Not approved; not retrievable. |
| Active | Currently valid and retrievable. |
| Expired | Past validity date; not retrievable. |
| Archived | Retired but preserved for audit. |

## 5. Document Metadata

| Field | Required | Description |
|-------|----------|-------------|
| Document ID | Yes | Unique identifier |
| Title | Yes | Document title |
| Source identity | Yes | Where document originates |
| Approval status | Yes | Pending / Approved / Rejected |
| Approved by | Yes (if approved) | Admin who approved |
| Approval date | Yes (if approved) | When approved |
| Publication date | Yes | When published |
| Review date | Yes | Next review date |
| Version | Yes | Document version |
| Expiry date | Where applicable | When document expires |
| Hazard category | Yes | e.g., flood, earthquake, cyclone |
| Language | Yes | e.g., hin, eng, mai |
| Type | Yes | Official instruction / General explanatory |
| Content | Yes | Document text content |
| Chunks | Yes | Vector chunks for RAG |

## 6. Approval Workflow

1. Document ingested (status: Pending).
2. Admin reviews document content.
3. Admin approves or rejects.
4. If approved: status = Approved, approval date and approver recorded.
5. Only Approved documents are eligible for RAG retrieval.
6. Review date set for periodic re-review.

## 7. Separation of Official vs General

| Type | Description | Retrievable for Emergency Guidance |
|------|-------------|-----------------------------------|
| Official instruction | Verified directives from authorized sources | Yes |
| General explanatory | Background/contextual information | Yes, but clearly labeled |

Emergency guidance prioritizes official instructions. General explanatory material is clearly distinguished.

## 8. Versioning and Expiry

- Documents are versioned; version tracked in metadata.
- Expiry date set where applicable; expired documents not retrievable.
- Review date triggers periodic review.
- Superseded versions preserved for audit.

## 9. Admin Interface

Admin can:
- Ingest knowledge documents.
- Review and approve/reject documents.
- Set versions and expiry/review dates.
- Categorize by hazard and language.
- View approval history.

## 10. Security

- Admin-only document management (role-based access).
- Audit logging of all knowledge actions.
- No unapproved document leakage in retrieval.
- Source identity preserved for every document.

## 11. Testing Requirements

- Document ingestion test.
- Approval workflow test (approve/reject).
- Retrieval eligibility test (only approved documents).
- Versioning test.
- Expiry test (expired documents not retrieved).
- Source attribution test.
- Admin authorization test (non-admin cannot approve).

## 12. Related Documents

- [../SYSTEM_ARCHITECTURE.md](#../../SYSTEM_ARCHITECTURE.md) — Layer 3 (Emergency Knowledge Repository).
- [../architecture/MODULE_RESPONSIBILITIES.md](../architecture/MODULE_RESPONSIBILITIES.md) — knowledge module.
- [./RAG_ARCHITECTURE.md](./RAG_ARCHITECTURE.md) — RAG retrieval from knowledge.
- [./AI_ARCHITECTURE.md](./AI_ARCHITECTURE.md) — Overall AI architecture.
- [./AI_SAFETY_AND_GOVERNANCE.md](./AI_SAFETY_AND_GOVERNANCE.md) — Safety validation of knowledge output.
- [DATABASE_DESIGN.md](../backend/DATABASE_DESIGN.md) — knowledge_documents, knowledge_chunks tables.
- [ADMINISTRATION.md](../operations/ADMINISTRATION.md) — Admin knowledge management UI.
- [NON_NEGOTIABLE_RULES.md](../../NON_NEGOTIABLE_RULES.md) — Rule 5.
