import { request } from './api';
import {
  CitizenNotification,
  PushSubscriptionPayload,
} from '../types/notification';

export const notificationService = {
  async getActiveNotifications(
    lang?: string
  ): Promise<CitizenNotification[]> {
    const query = lang ? `?lang=${encodeURIComponent(lang)}` : '';
    return request<CitizenNotification[]>(`/api/v1/notifications/active${query}`);
  },

  async subscribe(
    payload: PushSubscriptionPayload
  ): Promise<{ status: string; totalSubscribers: number }> {
    return request<{ status: string; totalSubscribers: number }>(
      '/api/v1/notifications/subscribe',
      {
        method: 'POST',
        body: JSON.stringify(payload),
      }
    );
  },

  async unsubscribe(
    endpoint: string
  ): Promise<{ status: string; totalSubscribers: number }> {
    return request<{ status: string; totalSubscribers: number }>(
      '/api/v1/notifications/unsubscribe',
      {
        method: 'POST',
        body: JSON.stringify({ endpoint }),
      }
    );
  },
};
