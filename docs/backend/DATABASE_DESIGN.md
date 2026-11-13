# Database Design — SachetSaarthi

## 1. Document Title

Database Design — SachetSaarthi

## 2. Purpose

This document defines the database design for SachetSaarthi, including proposed entities, relationships, indexes, and retention policies.

## 3. Database Stack

| Component | Technology | Purpose |
|-----------|------------|---------|
| Primary DB | PostgreSQL | Primary relational database |
| Geographic | PostGIS | Geographic operations (polygons, point-in-polygon) |
| Vector search | pgvector | Vector similarity search for RAG |
| Migrations | Flyway | Versioned schema migrations |

## 4. Proposed Entities

These are proposed logical entities. Not every table must be created without evaluating necessity.

| Entity | Purpose |
|--------|---------|
| alerts | Alert records with lifecycle state |
| alert_sources | Alert source identities |
| alert_areas | Geographic areas (polygon, circle) for alerts |
| alert_instructions | Instructions within alerts |
| alert_references | References between alerts |
| alert_history | Lifecycle state transition history |
| conversations | Conversation sessions |
| conversation_messages | Messages within conversations |
| knowledge_documents | Approved emergency knowledge documents |
| knowledge_chunks | Vector chunks of knowledge documents |
| approved_shelters | Verified shelters (only from authorized sources) |
| official_contacts | Verified emergency contacts |
| safety_rules | Safety validation rules |
| escalation_records | Escalation decisions |
| offline_sync_records | Offline sync state |
| audit_events | Audit log entries |
| users | System users |
| roles | User roles |
| permissions | Role permissions |
| provider_configurations | AI/speech/SMS provider configuration |

## 5. Key Relationships

- alerts 1:N alert_areas (an alert has multiple geographic areas).
- alerts 1:N alert_instructions (an alert has instructions).
- alerts 1:N alert_references (an alert references other alerts).
- alerts 1:N alert_history (lifecycle transitions).
- alerts 1:N conversations (conversations reference an alert).
- conversations 1:N conversation_messages.
- knowledge_documents 1:N knowledge_chunks.
- users 1:N conversations (citizen user).
- users 1:N alert_history (admin actions).
- safety_rules 1:N escalation_rules (escalation based on safety).
- offline_sync_records 1:N (pending messages per user/device).

## 6. Indexes

| Index Type | Columns/Tables | Purpose |
|------------|----------------|---------|
| Primary Key | id on all tables | Unique identification |
| Foreign Key | All FK columns | Referential integrity |
| B-Tree | alerts.status, alerts.event | Query by status/event |
| B-Tree | conversations.user_id | User conversations |
| B-Tree | conversation_messages.conversation_id | Messages per conversation |
| GiST (PostGIS) | alert_areas.geom | Geographic queries |
| GIN (pgvector) | knowledge_chunks.embedding | Vector similarity search |
| B-Tree | knowledge_documents.approval_status | Approved document queries |
| B-Tree | audit_events.created_at | Audit time queries |
| B-Tree | offline_sync_records.status | Sync status queries |

## 7. Retention

| Data | Retention Policy | Notes |
|------|-----------------|-------|
| Conversations | Configurable (PENDING DECISION) | Not retained indefinitely |
| Conversation messages | Configurable (PENDING DECISION) | Data minimization |
| Audit events | Configurable (PENDING DECISION) | Tamper-resistant |
| Raw voice recordings | NOT retained by default | Rule 7 |
| Location data | Minimal retention | Data minimization |
| Pending messages | Until delivered or expired | TTL applies |
| Cached alerts | Until superseded/expired | Version checks |

## 8. Data Ownership

- Citizens own their conversation data; deletion on request.
- Alerts owned by the issuing source/admin.
- Knowledge documents owned by the administering organization.
- Audit events owned by the system (immutable).

## 9. Migration Strategy

- Flyway versioned migrations.
- Baseline migration for initial schema.
- Incremental migrations for schema changes.
- No destructive migrations without review.
- Test migrations on staging before production.

## 10. Geographic Indexes

- PostGIS GiST index on alert_areas geometry column.
- Enables efficient point-in-polygon and polygon intersection queries.

### Spatial schema (implemented, Milestone 2)

`alert_areas` carries BOTH the original text representation and native PostGIS geometry:

| Column | Type | Purpose |
|--------|------|---------|
| polygon_geojson | text | Original GeoJSON (preserved, never dropped) |
| circle_geojson | text | Original circle representation (preserved) |
| polygon | geometry(Geometry,4326) | PostGIS polygon boundary (Polygon/MultiPolygon) |
| circle_center | geometry(Point,4326) | PostGIS centre of a CAP circle |
| circle_radius_m | double precision | Circle radius in metres |

Spatial indexes:
- `idx_alert_areas_polygon_gist` — GiST on `polygon`
- `idx_alert_areas_circle_center_gist` — GiST on `circle_center`

Constraints:
- `chk_alert_areas_polygon_srid` — polygon SRID must be 4326 when present
- `chk_alert_areas_circle_center_srid` — circle centre SRID must be 4326 when present
- `chk_alert_areas_circle_radius_positive` — radius must be positive when present

**Circle semantics:** a CAP circle is a centre point + radius, NOT a polygon. Matching uses
`ST_DWithin` on `geography`, which computes geodesic distance in metres. Boundary behaviour:
`ST_Covers` includes points exactly on a polygon boundary; `ST_DWithin` includes points exactly
at the radius.

Migration: `V2__postgis_spatial.sql` (applied after `V1__initial_schema.sql`).

## 11. Vector Indexes

- pgvector index on knowledge_chunks embedding column.
- Enables efficient similarity search for RAG retrieval.

## 12. Related Documents

- [../SYSTEM_ARCHITECTURE.md](#../../SYSTEM_ARCHITECTURE.md) — Database layer.
- [../architecture/MODULE_RESPONSIBILITIES.md](../architecture/MODULE_RESPONSIBILITIES.md) — alert, knowledge modules.
- [./DATA_DICTIONARY.md](./DATA_DICTIONARY.md) — Field-level definitions.
- [./API_DESIGN.md](./API_DESIGN.md) — API exposing database data.
- [TECH_STACK.md](../../TECH_STACK.md) — Database technology.
- [DEPENDENCY_POLICY.md](../../DEPENDENCY_POLICY.md) — Version policy.
- [PRIVACY_AND_DATA_PROTECTION.md](../security/PRIVACY_AND_DATA_PROTECTION.md) — Data retention, privacy.
- [OFFLINE_FIRST_ARCHITECTURE.md](../offline/OFFLINE_FIRST_ARCHITECTURE.md) — Local database (Room) mapping.
