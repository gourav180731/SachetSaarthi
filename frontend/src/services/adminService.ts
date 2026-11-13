import { request } from './api';
import {
  AdminSession,
  AdminDashboardMetrics,
  KnowledgeDocument,
  SafetyAuditLog,
} from '../types/admin';

function authHeaders(token: string) {
  return {
    'X-Admin-Session-Token': token,
    'X-Admin-Api-Key': token,
  };
}

export const adminService = {
  async login(credentials: {
    username?: string;
    password?: string;
  }): Promise<AdminSession> {
    return request<AdminSession>('/api/v1/admin/auth/login', {
      method: 'POST',
      body: JSON.stringify(credentials),
    });
  },

  async checkStatus(token: string): Promise<AdminSession> {
    return request<AdminSession>('/api/v1/admin/auth/status', {
      method: 'GET',
      headers: authHeaders(token),
    });
  },

  async logout(token: string): Promise<{ status: string }> {
    return request<{ status: string }>('/api/v1/admin/auth/logout', {
      method: 'POST',
      headers: authHeaders(token),
    });
  },

  async getMetrics(token: string): Promise<AdminDashboardMetrics> {
    return request<AdminDashboardMetrics>(
      '/api/v1/admin/dashboard/metrics',
      {
        method: 'GET',
        headers: authHeaders(token),
      }
    );
  },

  async getPendingKnowledge(token: string): Promise<KnowledgeDocument[]> {
    return request<KnowledgeDocument[]>('/api/v1/admin/knowledge/pending', {
      method: 'GET',
      headers: authHeaders(token),
    });
  },

  async approveDocument(
    token: string,
    documentId: string,
    reason: string = 'Approved by operations console',
    versionId?: string
  ): Promise<any> {
    return request<any>(`/api/v1/admin/knowledge/${documentId}/approve`, {
      method: 'POST',
      headers: authHeaders(token),
      body: JSON.stringify({ reason, versionId }),
    });
  },

  async rejectDocument(
    token: string,
    documentId: string,
    reason: string = 'Rejected due to policy compliance',
    versionId?: string
  ): Promise<any> {
    return request<any>(`/api/v1/admin/knowledge/${documentId}/reject`, {
      method: 'POST',
      headers: authHeaders(token),
      body: JSON.stringify({ reason, versionId }),
    });
  },

  async getSafetyLogs(token: string): Promise<SafetyAuditLog[]> {
    return request<SafetyAuditLog[]>('/api/v1/admin/safety/logs', {
      method: 'GET',
      headers: authHeaders(token),
    });
  },
};
