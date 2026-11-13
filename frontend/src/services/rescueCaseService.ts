import { request } from './api';

export interface RescueCase {
  id: string;
  caseNumber: string;
  incidentId?: string;
  conversationId?: string;
  channel: 'TEXT_ASSISTANT' | 'VOICE_ASSISTANT' | 'OPERATOR' | 'FIELD_REPORT' | 'OFFLINE_SYNC';
  category: 'TRAPPED_PERSON' | 'FLOOD_RESCUE' | 'MEDICAL_EMERGENCY' | 'EVACUATION_REQUEST' | 'MISSING_PERSON' | 'FOOD_WATER_RELIEF' | 'VULNERABLE_ASSISTANCE' | 'OTHER';
  priority: 'CRITICAL' | 'HIGH' | 'MEDIUM' | 'LOW';
  status: 'RECEIVED' | 'ACKNOWLEDGED' | 'VERIFIED' | 'PRIORITIZED' | 'ASSIGNED' | 'APPROVED' | 'DISPATCHED' | 'ARRIVED' | 'ASSISTANCE_PROVIDED' | 'RESOLVED' | 'CANCELLED' | 'REOPENED' | 'UNABLE_TO_LOCATE';
  citizenNameRedacted?: string;
  citizenPhoneMasked?: string;
  description: string;
  affectedPeopleCount: number;
  vulnerablePeopleDetails?: string;
  latitude?: number;
  longitude?: number;
  locationAddress: string;
  locationSource?: string;
  assignedTeamName?: string;
  assignedLeadOfficer?: string;
  assignedContactPhone?: string;
  reportedAt: string;
  acknowledgedAt?: string;
  verifiedAt?: string;
  dispatchedAt?: string;
  arrivedAt?: string;
  assistanceProvidedAt?: string;
  resolvedAt?: string;
  finalOutcome?: string;
  failureReason?: string;
  isDemonstration: boolean;
}

export interface CaseStatusHistory {
  id: string;
  caseId: string;
  fromStatus?: string;
  toStatus: string;
  actorName: string;
  actorRole: string;
  comments?: string;
  recordedAt: string;
}

export interface CaseDispatchRecord {
  id: string;
  caseId: string;
  incidentId: string;
  teamName: string;
  leadOfficerName: string;
  contactPhone: string;
  equipmentDeployed?: string;
  authorizedBy: string;
  dispatchedAt: string;
  teamArrivedAt?: string;
  missionCompletedAt?: string;
  notes?: string;
}

export interface DistressReportPayload {
  incidentId?: string;
  category: RescueCase['category'];
  priority?: RescueCase['priority'];
  citizenName?: string;
  citizenPhone?: string;
  latitude?: number;
  longitude?: number;
  locationDescription?: string;
  landmark?: string;
  adminArea?: string;
  affectedPeopleCount?: number;
  vulnerablePeopleDetails?: string;
  situationDescription: string;
  channel?: RescueCase['channel'];
}

export const rescueCaseService = {
  async reportDistress(payload: DistressReportPayload): Promise<RescueCase> {
    return request<RescueCase>('/api/v1/cases/distress', {
      method: 'POST',
      body: JSON.stringify(payload),
    });
  },

  async listCases(incidentId?: string, status?: string, priority?: string): Promise<RescueCase[]> {
    const params = new URLSearchParams();
    if (incidentId) params.append('incidentId', incidentId);
    if (status) params.append('status', status);
    if (priority) params.append('priority', priority);
    const qs = params.toString() ? `?${params.toString()}` : '';
    return request<RescueCase[]>(`/api/v1/cases${qs}`);
  },

  async getCaseById(id: string): Promise<RescueCase> {
    return request<RescueCase>(`/api/v1/cases/${id}`);
  },

  async getCaseByNumber(caseNumber: string): Promise<RescueCase> {
    return request<RescueCase>(`/api/v1/cases/number/${encodeURIComponent(caseNumber)}`);
  },

  async updateStatus(
    id: string,
    status: RescueCase['status'],
    actorName: string,
    actorRole: string,
    comments?: string
  ): Promise<RescueCase> {
    return request<RescueCase>(`/api/v1/cases/${id}/status`, {
      method: 'PUT',
      body: JSON.stringify({ status, actorName, actorRole, comments }),
    });
  },

  async assignTeam(
    id: string,
    teamName: string,
    leadOfficer: string,
    contactPhone: string,
    actorName = 'OPERATIONS_SECTION'
  ): Promise<RescueCase> {
    return request<RescueCase>(`/api/v1/cases/${id}/assign`, {
      method: 'POST',
      body: JSON.stringify({ teamName, leadOfficer, contactPhone, actorName }),
    });
  },

  async recordDispatch(
    id: string,
    data: {
      incidentId?: string;
      teamName: string;
      leadOfficerName: string;
      contactPhone: string;
      equipmentDeployed: string;
      authorizedBy: string;
      notes?: string;
    }
  ): Promise<CaseDispatchRecord> {
    return request<CaseDispatchRecord>(`/api/v1/cases/${id}/dispatch`, {
      method: 'POST',
      body: JSON.stringify(data),
    });
  },

  async recordArrival(id: string, actorName = 'FIELD_LEAD', notes?: string): Promise<RescueCase> {
    return request<RescueCase>(`/api/v1/cases/${id}/arrival`, {
      method: 'POST',
      body: JSON.stringify({ actorName, notes }),
    });
  },

  async resolveCase(id: string, outcome: string, actorName = 'OPERATIONS_CHIEF'): Promise<RescueCase> {
    return request<RescueCase>(`/api/v1/cases/${id}/resolve`, {
      method: 'POST',
      body: JSON.stringify({ outcome, actorName }),
    });
  },

  async getHistory(id: string): Promise<CaseStatusHistory[]> {
    return request<CaseStatusHistory[]>(`/api/v1/cases/${id}/history`);
  },

  async getDispatches(id: string): Promise<CaseDispatchRecord[]> {
    return request<CaseDispatchRecord[]>(`/api/v1/cases/${id}/dispatches`);
  },
};
