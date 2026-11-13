import { request } from './api';
import { AlertResponse } from '../types/alert';

export const alertService = {
  async getActiveAlerts(): Promise<AlertResponse[]> {
    try {
      // First try dedicated /active endpoint
      const res = await request<AlertResponse[]>('/api/v1/alerts/active');
      if (Array.isArray(res)) return res;
    } catch {
      // Fallback to query param endpoint
    }
    const page = await request<any>('/api/v1/alerts?status=ACTIVE');
    if (Array.isArray(page)) return page;
    return page?.content || [];
  },

  async getAlertById(id: string): Promise<AlertResponse> {
    return request<AlertResponse>(`/api/v1/alerts/${id}`);
  },
};
