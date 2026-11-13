# SachetSaarthi — Administrative Dashboard & Knowledge Management Architecture (Milestone 13)

## 1. Executive Purpose & Scope

The SachetSaarthi Administrative Dashboard is the operational control center for disaster management authorities (NDMA, SDMA, SEOC), knowledge reviewers, and system auditors.

It provides real-time oversight of:
1. Active official emergency alerts and geographic distribution.
2. Emergency knowledge document lifecycle (review, approval, rejection, withdrawal).
3. AI Safety & Decision Validation Engine interceptions (rules violated, risk classifications).
4. Citizen Web Push subscriber metrics and system operational health.

In strict adherence to **Non-Negotiable Rule 7**, the Administrative Dashboard is engineered with **Zero PII Exposure**: citizen audio recordings, private questions, phone numbers, and location tracks are neither captured nor viewable in the console.

---

## 2. Role-Based Access Control (RBAC)

| Role | Permissions |
|---|---|
| `SUPER_ADMIN` | Full configuration, user role management, system metrics. |
| `KNOWLEDGE_REVIEWER` | Inspect pending emergency guidance, verify source provenance, approve or reject documents. |
| `KNOWLEDGE_UPLOADER` | Upload new guidelines (PDF, DOCX, TXT) into draft state. |
| `OPERATOR` | Monitor active alerts, trigger emergency broadcast notifications. |
| `AUDITOR` | Read-only inspection of safety audit logs, provenance chains, and validation reports. |

---

## 3. Administrative Architecture

```mermaid
flowchart TD
    subgraph AdminUI ["Administrative Web Console (/admin/index.html)"]
        MetricsView["Operational KPI View"]
        ReviewQueue["Knowledge Approval Queue"]
        SafetyAuditView["Safety Interception Log"]
    end

    subgraph AdminAPI ["Admin REST Endpoints (/api/v1/admin/**)"]
        AdminController["AdminDashboardController"]
        AdminService["AdminDashboardService"]
    end

    subgraph CoreEngines ["Core SachetSaarthi Engines"]
        AlertRepo["AlertRepository"]
        KnowledgeWorkflow["KnowledgeApprovalService"]
        SafetyAuditRepo["SafetyAuditLogRepository"]
        NotifService["CitizenNotificationService"]
    end

    AdminUI --> AdminController
    AdminController --> AdminService
    AdminService --> AlertRepo
    AdminService --> KnowledgeWorkflow
    AdminService --> SafetyAuditRepo
    AdminService --> NotifService
```

---

## 4. Endpoints Summary

| Method | Endpoint | Description |
|---|---|---|
| `GET` | `/api/v1/admin/dashboard/metrics` | Returns active alerts, approved docs, pending docs, safety interceptions, and health status. |
| `GET` | `/api/v1/admin/safety/logs` | Returns recent safety violation audit records (without PII). |
| `GET` | `/api/v1/admin/knowledge/pending` | Lists all documents in `PENDING_REVIEW` state. |
| `POST` | `/api/v1/admin/knowledge/{id}/approve` | Approves knowledge document for verified citizen retrieval. |
| `POST` | `/api/v1/admin/knowledge/{id}/reject` | Rejects document with justification. |
