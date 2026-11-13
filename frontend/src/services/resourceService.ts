import { request } from './api';

export interface ResourceCategory {
  id: string;
  categoryCode: string;
  name: string;
  irsSection: string;
  displayOrder: number;
}

export interface EmergencyResource {
  id: string;
  incidentId: string;
  categoryId: string;
  resourceCode: string;
  resourceName: string;
  resourceType: 'EQUIPMENT' | 'VEHICLE' | 'CONSUMABLE' | 'PERSONNEL_TEAM' | 'COMMUNICATION' | 'FACILITY' | 'OTHER';
  totalQuantity: number;
  availableQuantity: number;
  reservedQuantity: number;
  dispatchedQuantity: number;
  unitOfMeasure: string;
  condition: 'OPERATIONAL' | 'NEEDS_MAINTENANCE' | 'DEPLETED' | 'UNSERVICEABLE';
  storageLocationName: string;
  custodianName: string;
  custodianPhone: string;
  isDemonstration: boolean;
  lastVerifiedAt?: string;
  verifiedBy?: string;
}

export interface ResourceAllocation {
  id: string;
  resourceId: string;
  caseId?: string;
  incidentId?: string;
  allocatedQuantity: number;
  status: 'RESERVED' | 'DISPATCHED' | 'RETURNED' | 'CONSUMED' | 'CANCELLED';
  requestedBy: string;
  approvedBy?: string;
  dispatchedAt?: string;
  notes?: string;
}

export interface ResourceRequirementEstimate {
  id: string;
  incidentId: string;
  categoryId: string;
  itemDescription: string;
  estimatedQuantityNeeded: number;
  unitOfMeasure: string;
  urgency: 'CRITICAL' | 'HIGH' | 'MEDIUM' | 'LOW';
  justificationNotes?: string;
  identifiedGapQuantity?: number;
}

export const resourceService = {
  async listCategories(): Promise<ResourceCategory[]> {
    return request<ResourceCategory[]>('/api/v1/resources/categories');
  },

  async listResources(incidentId?: string): Promise<EmergencyResource[]> {
    const url = incidentId ? `/api/v1/resources?incidentId=${incidentId}` : '/api/v1/resources';
    return request<EmergencyResource[]>(url);
  },

  async reserveResource(
    resourceId: string,
    quantity: number,
    incidentId?: string,
    caseId?: string,
    requestedBy = 'OPERATIONS_SECTION',
    notes?: string
  ): Promise<ResourceAllocation> {
    return request<ResourceAllocation>(`/api/v1/resources/${resourceId}/reserve`, {
      method: 'POST',
      body: JSON.stringify({
        quantity,
        incidentId,
        caseId,
        requestedBy,
        notes,
      }),
    });
  },

  async recordDispatch(
    allocationId: string,
    approvedBy: string,
    notes?: string
  ): Promise<ResourceAllocation> {
    return request<ResourceAllocation>(`/api/v1/resources/allocations/${allocationId}/dispatch`, {
      method: 'POST',
      body: JSON.stringify({ approvedBy, notes }),
    });
  },

  async listEstimates(incidentId: string): Promise<ResourceRequirementEstimate[]> {
    return request<ResourceRequirementEstimate[]>(`/api/v1/resources/estimates?incidentId=${incidentId}`);
  },
};
