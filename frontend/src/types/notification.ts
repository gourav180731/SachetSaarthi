export interface CitizenNotification {
  notificationId: string;
  type: string;
  priority: string;
  title: string;
  body: string;
  alertId?: string;
  category: string;
  publishedAt: string;
  expiresAt: string;
  language: string;
}

export interface PushSubscriptionPayload {
  endpoint: string;
  p256dhKey: string;
  authSecret: string;
  preferredLanguage: string;
}
