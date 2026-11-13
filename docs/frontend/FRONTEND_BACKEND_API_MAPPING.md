# SachetSaarthi — Frontend to Backend API Mapping Specification

This document maps all frontend services and components to their corresponding Spring Boot REST API endpoints, detailing HTTP methods, headers, payload schemas, and response types.

---

## 1. Alert APIs (`alertService.ts` ↔ `AlertQueryController.java` & `AlertIngestionController.java`)

| Operation | HTTP | Frontend Endpoint | Backend Controller | Request Headers / Body | Response Payload |
|-----------|------|-------------------|--------------------|------------------------|------------------|
| **Fetch Active Alerts** | `GET` | `/api/v1/alerts/active` | `AlertQueryController.getActiveAlerts()` | None | `AlertResponse[]` (ID, identifier, sender, status, msgType, info list, areas) |
| **Fetch Alert by ID** | `GET` | `/api/v1/alerts/{id}` | `AlertQueryController.getAlertById()` | None | `AlertResponse` |
| **Spatial Alert Query** | `GET` | `/api/v1/alerts/spatial?lat={lat}&lon={lon}` | `AlertQueryController.getAlertsByLocation()` | None | `AlertResponse[]` |
| **Manual Alert Ingestion (Dev/Admin)** | `POST` | `/api/v1/alerts/manual` | `AlertIngestionController.ingestManual()` | `X-Admin-Session-Token` or `X-Admin-Api-Key`, `ManualAlertRequest` | `AlertResponse` |

---

## 2. Conversation Engine APIs (`conversationService.ts` ↔ `ConversationController.java`)

| Operation | HTTP | Frontend Endpoint | Backend Controller | Request Headers / Body | Response Payload |
|-----------|------|-------------------|--------------------|------------------------|------------------|
| **Start Conversation** | `POST` | `/api/v1/conversations` | `ConversationController.createConversation()` | Body: `{ preferredLanguage, alertId, metadata }` | `CreateConversationResponse` (`conversationId`, `sessionToken`, `status`, `createdAt`, `expiresAt`) |
| **Send User Message** | `POST` | `/api/v1/conversations/{id}/messages` | `ConversationController.sendMessage()` | Header: `X-Conversation-Token`, Body: `{ message, preferredLanguage }` | `ConversationMessageResponse` (`answer`, `sequenceNumber`, `language`, `intent`, `sources`, `limitations`) |
| **Get Message History** | `GET` | `/api/v1/conversations/{id}/messages` | `ConversationController.getMessages()` | Header: `X-Conversation-Token` | `Page<MessageHistoryResponse>` (`content`: list of turns) |
| **Close Conversation** | `POST` | `/api/v1/conversations/{id}/close` | `ConversationController.closeConversation()` | Header: `X-Conversation-Token` | `ConversationDetailsResponse` (`status: CLOSED`) |
| **Delete Conversation** | `DELETE` | `/api/v1/conversations/{id}` | `ConversationController.deleteConversation()` | Header: `X-Conversation-Token` | `204 No Content` |

---

## 3. Voice Engine APIs (`voiceService.ts` ↔ `VoiceController.java`)

| Operation | HTTP | Frontend Endpoint | Backend Controller | Request Headers / Body | Response Payload |
|-----------|------|-------------------|--------------------|------------------------|------------------|
| **Voice Turn Session** | `POST` | `/api/v1/voice/conversations/{id}/messages` | `VoiceController.processVoiceMessage()` | Header: `X-Conversation-Token`, Multipart: `file`, `language`, `languageHint`, `speed` | `VoiceMessageResponse` (`transcription`, `textResponse`, `audioBase64`, `sources`, `limitations`) |
| **Text-to-Speech (TTS)** | `POST` | `/api/v1/voice/speak` | `VoiceController.speak()` | Body: `{ text, language, speed }` | Raw audio bytes (`audio/wav`) |
| **Speech-to-Text (ASR)** | `POST` | `/api/v1/voice/transcribe` | `VoiceController.transcribe()` | Multipart: `file`, `language` | `TranscriptionResponse` (`text`, `language`, `confidence`, `latencyMs`) |

---

## 4. Admin & Safety Audit APIs (`adminService.ts` ↔ `AdminDashboardController.java` & `AdminAuthController.java`)

| Operation | HTTP | Frontend Endpoint | Backend Controller | Request Headers / Body | Response Payload |
|-----------|------|-------------------|--------------------|------------------------|------------------|
| **Admin Login** | `POST` | `/api/v1/admin/auth/login` | `AdminAuthController.login()` | Body: `{ username, password }` | `AdminLoginResponse` (`token`, `username`, `roles`, `expiresAt`) |
| **Admin Logout** | `POST` | `/api/v1/admin/auth/logout` | `AdminAuthController.logout()` | Header: `X-Admin-Session-Token` or `Authorization: Bearer` | `200 OK` |
| **System Metrics** | `GET` | `/api/v1/admin/dashboard/metrics` | `AdminDashboardController.getMetrics()` | Header: `X-Admin-Session-Token` | `DashboardMetricsResponse` (`activeAlertsCount`, `activeSessionsCount`, `pendingDocumentsCount`, etc.) |
| **Pending Reviews** | `GET` | `/api/v1/admin/dashboard/pending-reviews` | `AdminDashboardController.getPendingReviews()` | Header: `X-Admin-Session-Token` | `PendingDocumentResponse[]` (`id`, `title`, `uploadedBy`, `uploadedAt`, `category`) |
| **Approve Document** | `POST` | `/api/v1/knowledge/documents/{id}/approve` | `DocumentLifecycleController.approve()` | Header: `X-Admin-Session-Token` | `DocumentResponse` (`status: APPROVED`) |
| **Reject Document** | `POST` | `/api/v1/knowledge/documents/{id}/reject` | `DocumentLifecycleController.reject()` | Header: `X-Admin-Session-Token`, Body: `{ reason }` | `DocumentResponse` (`status: REJECTED`) |
| **Safety Audit Logs** | `GET` | `/api/v1/admin/dashboard/safety-audit` | `AdminDashboardController.getSafetyAuditLogs()` | Header: `X-Admin-Session-Token` | `SafetyAuditLogResponse[]` (`id`, `timestamp`, `action`, `actor`, `details`) |

---

## 5. Notification Feeds (`notificationService.ts` ↔ `NotificationController.java`)

| Operation | HTTP | Frontend Endpoint | Backend Controller | Request Headers / Body | Response Payload |
|-----------|------|-------------------|--------------------|------------------------|------------------|
| **Fetch Citizen Notifications** | `GET` | `/api/v1/notifications?channel={channel}` | `NotificationController.getNotifications()` | None | `NotificationFeedResponse` (items, unreadCount) |
| **Mark Notification Read** | `POST` | `/api/v1/notifications/{id}/read` | `NotificationController.markRead()` | None | `200 OK` |

---

## 6. Authentication & Session Header Security Contract

All frontend requests respect the documented security headers:
- **Conversation Engine**: `X-Conversation-Token: <token>`
- **Dynamic Admin Console**: `X-Admin-Session-Token: <token>` (or `Authorization: Bearer <token>`)
- **Static Admin API**: `X-Admin-Api-Key: <key>`
- **Content-Type**: `application/json` for REST APIs; `multipart/form-data` for audio and file uploads.
