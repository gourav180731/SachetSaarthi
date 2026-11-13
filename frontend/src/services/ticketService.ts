import { request } from './api';

export interface SupportTicket {
  id: string;
  ticketNumber: string;
  conversationId?: string;
  incidentId?: string;
  questionText: string;
  language: string;
  queryCategory: string;
  urgency: 'CRITICAL' | 'HIGH' | 'MEDIUM' | 'LOW';
  aiAttemptedAnswer?: string;
  escalationReason: 'UNVERIFIED_LOCAL_CONDITION' | 'SAFETY_RULE_VIOLATION' | 'LOW_CONFIDENCE' | 'RESCUE_REQUEST' | 'UNKNOWN_ROAD_STATUS' | 'CITIZEN_ESCALATION_REQUEST';
  status: 'OPEN' | 'ACKNOWLEDGED' | 'ASSIGNED' | 'INVESTIGATING' | 'RESPONSE_DRAFTED' | 'VERIFIED' | 'SENT_TO_CITIZEN' | 'CLOSED' | 'REJECTED' | 'NEEDS_MORE_INFORMATION' | 'REOPENED';
  assignedOperatorName?: string;
  operatorResponseText?: string;
  verificationSource?: string;
  validUntil?: string;
  approvedBy?: string;
  promotedToIncidentKnowledge: boolean;
  sentToCitizenAt?: string;
  closedAt?: string;
  createdAt: string;
  updatedAt: string;
}

export interface TicketNote {
  id: string;
  ticketId: string;
  operatorName: string;
  noteText: string;
  createdAt: string;
}

export const ticketService = {
  async listTickets(incidentId?: string, status?: string, urgency?: string): Promise<SupportTicket[]> {
    const params = new URLSearchParams();
    if (incidentId) params.append('incidentId', incidentId);
    if (status) params.append('status', status);
    if (urgency) params.append('urgency', urgency);
    const qs = params.toString() ? `?${params.toString()}` : '';
    return request<SupportTicket[]>(`/api/v1/tickets${qs}`);
  },

  async getTicket(id: string): Promise<SupportTicket> {
    return request<SupportTicket>(`/api/v1/tickets/${id}`);
  },

  async assignOperator(id: string, operatorName: string): Promise<SupportTicket> {
    return request<SupportTicket>(`/api/v1/tickets/${id}/assign`, {
      method: 'POST',
      body: JSON.stringify({ operatorName }),
    });
  },

  async addNote(id: string, operatorName: string, noteText: string): Promise<TicketNote> {
    return request<TicketNote>(`/api/v1/tickets/${id}/notes`, {
      method: 'POST',
      body: JSON.stringify({ operatorName, noteText }),
    });
  },

  async getNotes(id: string): Promise<TicketNote[]> {
    return request<TicketNote[]>(`/api/v1/tickets/${id}/notes`);
  },

  async draftResponse(
    id: string,
    operatorName: string,
    responseText: string,
    verificationSource: string,
    validUntil?: string
  ): Promise<SupportTicket> {
    return request<SupportTicket>(`/api/v1/tickets/${id}/draft-response`, {
      method: 'POST',
      body: JSON.stringify({ operatorName, responseText, verificationSource, validUntil }),
    });
  },

  async verifyResponse(id: string, approverName: string): Promise<SupportTicket> {
    return request<SupportTicket>(`/api/v1/tickets/${id}/verify`, {
      method: 'POST',
      body: JSON.stringify({ approverName }),
    });
  },

  async sendToCitizen(id: string, actorName = 'OPERATOR'): Promise<SupportTicket> {
    return request<SupportTicket>(`/api/v1/tickets/${id}/send`, {
      method: 'POST',
      body: JSON.stringify({ actorName }),
    });
  },

  async closeTicket(id: string, actorName = 'OPERATOR'): Promise<SupportTicket> {
    return request<SupportTicket>(`/api/v1/tickets/${id}/close`, {
      method: 'POST',
      body: JSON.stringify({ actorName }),
    });
  },

  async promoteToKnowledge(id: string, actorName = 'OPERATOR'): Promise<SupportTicket> {
    return request<SupportTicket>(`/api/v1/tickets/${id}/promote`, {
      method: 'POST',
      body: JSON.stringify({ actorName }),
    });
  },
};
