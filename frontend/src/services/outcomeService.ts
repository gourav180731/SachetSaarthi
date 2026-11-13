import { request } from './api';

export interface OperationalMetrics {
  totalCases: number;
  activeCases: number;
  dispatchedCases: number;
  resolvedCases: number;
  totalOutcomesRecorded: number;
  assistanceConfirmedCount: number;
  assistanceRatePercentage: number;
  averageRating: number;
  usefulRatePercentage: number;
  understandableRatePercentage: number;
  averageTimeToAcknowledgeMinutes: number;
  averageTimeToDispatchMinutes: number;
  averageTimeToResolveMinutes: number;
  totalSupportTickets: number;
  resolvedSupportTickets: number;
}

export interface OutcomeFeedbackPayload {
  caseId?: string;
  conversationId?: string;
  incidentId?: string;
  assistanceReceived: boolean;
  rating?: number;
  useful?: boolean;
  understandable?: boolean;
  feedback?: string;
  recordedBy?: string;
}

export const outcomeService = {
  async recordOutcome(payload: OutcomeFeedbackPayload): Promise<any> {
    return request('/api/v1/outcomes', {
      method: 'POST',
      body: JSON.stringify(payload),
    });
  },

  async getMetrics(incidentId?: string): Promise<OperationalMetrics> {
    const url = incidentId ? `/api/v1/outcomes/metrics?incidentId=${incidentId}` : '/api/v1/outcomes/metrics';
    return request<OperationalMetrics>(url);
  },
};
