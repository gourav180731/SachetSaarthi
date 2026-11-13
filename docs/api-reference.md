# SACHETSAARTHI Complete REST API Reference

## Base URL
`/api/v1`

---

## 1. Incidents & IRS Administration (`/api/v1/incidents`, `/api/v1/irs`)

| Method | Endpoint | Description |
|---|---|---|
| `GET` | `/api/v1/incidents/active` | List all active disaster incidents |
| `GET` | `/api/v1/incidents` | List all incidents (including archived) |
| `POST` | `/api/v1/incidents` | Create a new disaster incident |
| `POST` | `/api/v1/incidents/{id}/activate-irt` | Activate Incident Response Team (IRT) & assign Incident Commander |
| `GET` | `/api/v1/irs/admin-units` | List State/District/Tehsil administrative units |
| `GET` | `/api/v1/irs/roles` | List all 20 IRS standard role definitions |
| `GET` | `/api/v1/irs/personnel` | List registered frontline officers and personnel |
| `GET` | `/api/v1/irs/assignments?incidentId={id}` | List active IRS role assignments for an incident |
| `POST` | `/api/v1/irs/assignments` | Assign officer to IRS role (Official Designation vs. Proposed Mapping) |

---

## 2. Citizen Distress & Rescue Cases (`/api/v1/cases`)

| Method | Endpoint | Description |
|---|---|---|
| `GET` | `/api/v1/cases` | List rescue cases (filters: `incidentId`, `status`, `priority`) |
| `GET` | `/api/v1/cases/{id}` | Get case by UUID |
| `GET` | `/api/v1/cases/number/{caseNumber}` | Get case by public tracking number (e.g. `CASE-100001`) |
| `POST` | `/api/v1/cases/distress` | Submit new citizen distress report |
| `PUT` | `/api/v1/cases/{id}/status` | Transition case lifecycle state with actor audit |
| `POST` | `/api/v1/cases/{id}/assign` | Assign field rescue team to case |
| `POST` | `/api/v1/cases/{id}/dispatch` | Authorize team deployment and record equipment deployed |
| `POST` | `/api/v1/cases/{id}/arrival` | Record field team arrival at citizen coordinates |
| `POST` | `/api/v1/cases/{id}/resolve` | Resolve case with recorded outcome details |
| `GET` | `/api/v1/cases/{id}/history` | Audit trail of case status transitions |
| `GET` | `/api/v1/cases/{id}/dispatches` | Team dispatch accountability records |

---

## 3. Human Support Tickets (`/api/v1/tickets`)

| Method | Endpoint | Description |
|---|---|---|
| `GET` | `/api/v1/tickets` | List tickets (filters: `incidentId`, `status`, `urgency`) |
| `GET` | `/api/v1/tickets/{id}` | Get ticket details |
| `POST` | `/api/v1/tickets` | Create human-support ticket |
| `POST` | `/api/v1/tickets/{id}/assign` | Assign operator to ticket |
| `POST` | `/api/v1/tickets/{id}/notes` | Add investigation note |
| `POST` | `/api/v1/tickets/{id}/draft-response` | Draft response with official verification source |
| `POST` | `/api/v1/tickets/{id}/verify` | Approve drafted response |
| `POST` | `/api/v1/tickets/{id}/send` | Deliver verified answer to citizen conversation |
| `POST` | `/api/v1/tickets/{id}/promote` | Promote to unexpired reusable Incident Intelligence |

---

## 4. Emergency Shelters & GIS Corridors (`/api/v1/shelters`, `/api/v1/gis`)

| Method | Endpoint | Description |
|---|---|---|
| `GET` | `/api/v1/shelters` | List emergency shelters |
| `GET` | `/api/v1/shelters/nearby` | Spatial query for nearest shelters (`lat`, `lon`, `maxDistanceKm`) |
| `POST` | `/api/v1/shelters/{id}/occupancy` | Atomic occupancy adjustment with capacity check |
| `GET` | `/api/v1/gis/routes` | List evacuation route segments and safety status |
| `GET` | `/api/v1/gis/hazards` | List active hazard and waterlogging zones |
| `PUT` | `/api/v1/gis/routes/{id}/status` | Update route status (`OPEN`, `CAUTION`, `BLOCKED`) |

---

## 5. Emergency Resources & Logistics (`/api/v1/resources`)

| Method | Endpoint | Description |
|---|---|---|
| `GET` | `/api/v1/resources/categories` | List resource categories |
| `GET` | `/api/v1/resources` | List resource inventory and availability |
| `POST` | `/api/v1/resources/{id}/reserve` | Transactional allocation lock |
| `POST` | `/api/v1/resources/allocations/{id}/dispatch` | Mark allocation as dispatched |
| `GET` | `/api/v1/resources/estimates` | List projected resource requirement estimates |

---

## 6. Offline Synchronization & Outcomes (`/api/v1/sync`, `/api/v1/outcomes`)

| Method | Endpoint | Description |
|---|---|---|
| `POST` | `/api/v1/sync/distress` | Idempotent distress sync with client deduplication key |
| `POST` | `/api/v1/outcomes` | Record citizen assistance confirmation & star rating |
| `GET` | `/api/v1/outcomes/metrics` | Live operational KPI metrics calculation from database |
