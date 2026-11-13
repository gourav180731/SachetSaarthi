# Data Dictionary — SachetSaarthi

## 1. Document Title

Data Dictionary — SachetSaarthi

## 2. Purpose

This document defines field-level data definitions for proposed database entities. It supports consistent data modeling across backend, Android, and API design.

## 3. Entity Definitions

### 3.1 alerts

| Field | Type | Required | Description |
|-------|------|----------|-------------|
| id | UUID | Yes | Primary key |
| identifier | String | Yes | Alert identifier (CAP) |
| sender | String | Yes | Alert sender |
| sent_at | Timestamp | Yes | Sent timestamp |
| status | Enum | Yes | Draft/Validated/Active/Updated/Cancelled/Expired |
| message_type | Enum | Yes | Alert/Update/Cancel/Ack |
| scope | Enum | Yes | Public/Restricted/etc. |
| event | String | Yes | Event type (flood, earthquake, etc.) |
| category | Enum | Yes | CAP category |
| urgency | Enum | Yes | Immediate/Expected/Future/Past |
| severity | Enum | Yes | Extreme/Severe/Moderate/Minor/Unknown |
| certainty | Enum | Yes | Observed/Likely/Possible/Unlikely |
| effective_time | Timestamp | Yes | Effective time |
| onset_time | Timestamp | No | Onset time |
| expiry_time | Timestamp | Yes | Expiry time |
| headline | String | Yes | Short headline |
| description | Text | Yes | Detailed description |
| instruction | Text | Yes | Citizen instructions |
| language | String | Yes | Language code (hin/eng/mai) |
| source_identity | String | Yes | Source adapter identity |
| original_payload | JSONB | Yes | Original CAP/manual payload |
| validation_status | Enum | Yes | Valid/Invalid |
| created_at | Timestamp | Yes | Creation timestamp |
| updated_at | Timestamp | Yes | Last update timestamp |

### 3.2 alert_areas

| Field | Type | Required | Description |
|-------|------|----------|-------------|
| id | UUID | Yes | Primary key |
| alert_id | UUID | Yes | FK to alerts |
| area_desc | String | No | Human-readable area description |
| polygon | Geometry | No | PostGIS polygon |
| circle | Geometry | No | PostGIS circle (point + radius) |

### 3.3 alert_history

| Field | Type | Required | Description |
|-------|------|----------|-------------|
| id | UUID | Yes | Primary key |
| alert_id | UUID | Yes | FK to alerts |
| previous_state | Enum | Yes | Previous lifecycle state |
| new_state | Enum | Yes | New lifecycle state |
| actor | String | Yes | Who made the change |
| changed_at | Timestamp | Yes | Change timestamp |
| reason | String | No | Reason for change |

### 3.4 conversations

| Field | Type | Required | Description |
|-------|------|----------|-------------|
| id | UUID | Yes | Primary key |
| user_id | UUID | Yes | FK to users (citizen) |
| alert_id | UUID | No | Related alert (optional) |
| language | String | Yes | Conversation language |
| state | String | Yes | Conversation state |
| created_at | Timestamp | Yes | Session start |
| updated_at | Timestamp | Yes | Last activity |

### 3.5 conversation_messages

| Field | Type | Required | Description |
|-------|------|----------|-------------|
| id | UUID | Yes | Primary key |
| conversation_id | UUID | Yes | FK to conversations |
| sender | Enum | Yes | Citizen/System |
| content | Text | Yes | Message content |
| language | String | Yes | Message language |
| sent_at | Timestamp | Yes | Message timestamp |
| status | Enum | Yes | Pending/Sent/Failed/Answered |
| is_voice | Boolean | Yes | Whether input was voice |

### 3.6 knowledge_documents

| Field | Type | Required | Description |
|-------|------|----------|-------------|
| id | UUID | Yes | Primary key |
| title | String | Yes | Document title |
| source_identity | String | Yes | Document source |
| approval_status | Enum | Yes | Pending/Approved/Rejected |
| approved_by | UUID | No | FK to users (admin) |
| approved_at | Timestamp | No | Approval timestamp |
| publication_date | Timestamp | Yes | Publication date |
| review_date | Timestamp | Yes | Next review date |
| version | String | Yes | Document version |
| expiry_date | Timestamp | No | Expiry date |
| hazard_category | String | Yes | Hazard type |
| language | String | Yes | Language code |
| doc_type | Enum | Yes | Official instruction / General explanatory |
| content | Text | Yes | Document content |

### 3.7 knowledge_chunks

| Field | Type | Required | Description |
|-------|------|----------|-------------|
| id | UUID | Yes | Primary key |
| document_id | UUID | Yes | FK to knowledge_documents |
| chunk_text | Text | Yes | Chunk text content |
| chunk_index | Integer | Yes | Chunk order |
| embedding | Vector | Yes | pgvector embedding |
| source_attribution | JSONB | Yes | Source attribution metadata |

### 3.8 users

| Field | Type | Required | Description |
|-------|------|----------|-------------|
| id | UUID | Yes | Primary key |
| username | String | Yes | Unique username |
| password_hash | String | Yes | Hashed password |
| role | Enum | Yes | Citizen/Admin |
| language_pref | String | Yes | Preferred language |
| created_at | Timestamp | Yes | Creation timestamp |
| updated_at | Timestamp | Yes | Last update |

### 3.9 roles

| Field | Type | Required | Description |
|-------|------|----------|-------------|
| id | UUID | Yes | Primary key |
| name | String | Yes | Role name |
| description | String | No | Role description |

### 3.10 permissions

| Field | Type | Required | Description |
|-------|------|----------|-------------|
| id | UUID | Yes | Primary key |
| name | String | Yes | Permission name |
| resource | String | Yes | Resource |
| action | String | Yes | Action (read/write/delete) |

### 3.11 provider_configurations

| Field | Type | Required | Description |
|-------|------|----------|-------------|
| id | UUID | Yes | Primary key |
| provider_type | Enum | Yes | LLM/Embedding/ASR/TTS/SMS/IVR |
| provider_name | String | Yes | Provider name |
| config | JSONB | Yes | Provider configuration (secrets excluded) |
| is_active | Boolean | Yes | Whether provider is active |
| created_at | Timestamp | Yes | Creation timestamp |

### 3.12 safety_rules

| Field | Type | Required | Description |
|-------|------|----------|-------------|
| id | UUID | Yes | Primary key |
| rule_name | String | Yes | Rule name |
| rule_type | Enum | Yes | Safety rule type |
| condition | JSONB | Yes | Rule condition |
| action | Enum | Yes | Pass/Block/Escalate |
| is_active | Boolean | Yes | Rule active |

### 3.13 escalation_records

| Field | Type | Required | Description |
|-------|------|----------|-------------|
| id | UUID | Yes | Primary key |
| conversation_id | UUID | Yes | FK to conversations |
| reason | String | Yes | Escalation reason |
| contact_provided | String | No | Official contact (if any) |
| created_at | Timestamp | Yes | Escalation timestamp |

### 3.14 offline_sync_records

| Field | Type | Required | Description |
|-------|------|----------|-------------|
| id | UUID | Yes | Primary key |
| user_id | UUID | Yes | FK to users |
| message_id | UUID | Yes | Related message |
| status | Enum | Yes | Pending/Sent/Failed |
| created_at | Timestamp | Yes | Record creation |
| synced_at | Timestamp | No | Sync timestamp |
| retry_count | Integer | Yes | Number of retries |

### 3.15 audit_events

| Field | Type | Required | Description |
|-------|------|----------|-------------|
| id | UUID | Yes | Primary key |
| event_type | String | Yes | Type of audit event |
| actor | String | Yes | Who performed the action |
| target | String | No | Target of action |
| details | JSONB | No | Event details |
| created_at | Timestamp | Yes | Event timestamp |

## 4. Data Types

- UUID: Primary keys and foreign keys.
- Timestamp: With timezone.
- Enum: Defined as Java enum / PostgreSQL enum or check constraint.
- JSONB: For flexible structured data (original_payload, config, details).
- Geometry: PostGIS geometry type for geographic data.
- Vector: pgvector type for embeddings.
- Boolean: true/false.
- Integer: Whole numbers.
- String/Text: Variable-length character data.

## 5. Naming Conventions

- Tables: snake_case, plural (e.g., `alerts`, `conversation_messages`).
- Columns: snake_case.
- Primary keys: `id` (UUID).
- Foreign keys: `{table}_id` (e.g., `alert_id`).
- Indexes: `idx_{table}_{column}`.
- Foreign key constraints: `fk_{table}_{referenced_table}`.

## 6. Related Documents

- [./DATABASE_DESIGN.md](./DATABASE_DESIGN.md) — Database design.
- [./API_DESIGN.md](./API_DESIGN.md) — API exposing these entities.
- [../architecture/MODULE_RESPONSIBILITIES.md](../architecture/MODULE_RESPONSIBILITIES.md) — Module data ownership.
- [PRIVACY_AND_DATA_PROTECTION.md](../security/PRIVACY_AND_DATA_PROTECTION.md) — Data minimization, retention.
- [OFFLINE_FIRST_ARCHITECTURE.md](../offline/OFFLINE_FIRST_ARCHITECTURE.md) — Local database mapping (Room).
