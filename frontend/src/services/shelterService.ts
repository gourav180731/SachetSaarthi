import { request } from './api';

export interface EmergencyShelter {
  id: string;
  shelterCode: string;
  name: string;
  administrativeUnitId?: string;
  address: string;
  latitude: number;
  longitude: number;
  designatedCapacity: number;
  currentOccupancy: number;
  status: 'PLANNED' | 'ACTIVE' | 'NEAR_CAPACITY' | 'FULL' | 'TEMPORARILY_UNAVAILABLE' | 'CLOSED' | 'UNKNOWN';
  responsibleDepartment: string;
  contactPerson: string;
  contactPhone: string;
  hasMedicalPost: boolean;
  hasFoodProvision: boolean;
  hasDrinkingWater: boolean;
  hasSanitationFacilities: boolean;
  hasPowerBackup: boolean;
  isAccessibleForDisabled: boolean;
  isDemonstration: boolean;
  lastVerifiedAt?: string;
  verifiedBy?: string;
}

export const shelterService = {
  async listShelters(incidentId?: string): Promise<EmergencyShelter[]> {
    const url = incidentId ? `/api/v1/shelters?incidentId=${incidentId}` : '/api/v1/shelters';
    return request<EmergencyShelter[]>(url);
  },

  async getShelter(id: string): Promise<EmergencyShelter> {
    return request<EmergencyShelter>(`/api/v1/shelters/${id}`);
  },

  async getNearbyShelters(lat: number, lon: number, maxDistanceKm = 25): Promise<EmergencyShelter[]> {
    return request<EmergencyShelter[]>(`/api/v1/shelters/nearby?latitude=${lat}&longitude=${lon}&maxDistanceKm=${maxDistanceKm}`);
  },

  async updateOccupancy(
    shelterId: string,
    changeAmount: number,
    reason: string,
    verifiedBy = 'FACILITIES_UNIT'
  ): Promise<EmergencyShelter> {
    return request<EmergencyShelter>(`/api/v1/shelters/${shelterId}/occupancy`, {
      method: 'POST',
      body: JSON.stringify({ changeAmount, reason, verifiedBy }),
    });
  },

  async updateStatus(
    shelterId: string,
    status: EmergencyShelter['status'],
    reason: string,
    verifiedBy = 'FACILITIES_UNIT'
  ): Promise<EmergencyShelter> {
    return request<EmergencyShelter>(`/api/v1/shelters/${shelterId}/status`, {
      method: 'PUT',
      body: JSON.stringify({ status, reason, verifiedBy }),
    });
  },
};
