import { request } from './api';

export interface AdministrativeUnit {
  id: string;
  name: string;
  unitLevel: 'STATE' | 'DISTRICT' | 'SUB_DISTRICT_TEHSIL' | 'BLOCK' | 'PANCHAYAT';
  parentUnitId?: string;
  stateName: string;
  districtName?: string;
  nodalOfficerName?: string;
  emergencyControlPhone?: string;
}

export interface Incident {
  id: string;
  incidentNumber: string;
  title: string;
  disasterType: 'FLOOD' | 'CYCLONE' | 'EARTHQUAKE' | 'LANDSLIDE' | 'DROUGHT' | 'URBAN_FLOOD' | 'OTHER';
  severity: 'MINOR' | 'MODERATE' | 'SEVERE' | 'CATASTROPHIC';
  status: 'ACTIVE' | 'MONITORING' | 'DEMOBILIZING' | 'CLOSED';
  administrativeUnitId: string;
  incidentCommanderName?: string;
  irtActivated: boolean;
  irtActivationTime?: string;
  description?: string;
  latitude?: number;
  longitude?: number;
  radiusKm?: number;
  isDemonstration: boolean;
  createdAt: string;
}

export interface IrsRoleDefinition {
  id: string;
  roleCode: string;
  roleTitle: string;
  section: 'COMMAND_STAFF' | 'OPERATIONS' | 'PLANNING' | 'LOGISTICS' | 'FINANCE_ADMINISTRATION';
  standardResponsibilities: string;
  displayOrder: number;
  active: boolean;
}

export interface IrsPersonnel {
  id: string;
  fullName: string;
  designation: string;
  agencyOrDepartment: string;
  contactPhone: string;
  email?: string;
  homeAdministrativeUnitId?: string;
  isAvailable: boolean;
}

export interface IncidentIrsAssignment {
  id: string;
  incidentId: string;
  roleDefinitionId: string;
  personnelId: string;
  assignmentType: 'OFFICIAL_DESIGNATION' | 'PROPOSED_MAPPING' | 'APPLICATION_USER';
  appointedBy: string;
  appointedAt: string;
  validUntil?: string;
  active: boolean;
  notes?: string;
}

export const irsService = {
  async getActiveIncidents(): Promise<Incident[]> {
    return request<Incident[]>('/api/v1/incidents/active');
  },

  async listAllIncidents(): Promise<Incident[]> {
    return request<Incident[]>('/api/v1/incidents');
  },

  async createIncident(data: Partial<Incident>, actorName = 'INCIDENT_COMMANDER'): Promise<Incident> {
    return request<Incident>('/api/v1/incidents', {
      method: 'POST',
      body: JSON.stringify({ ...data, actorName }),
    });
  },

  async activateIrt(incidentId: string, commanderName: string, actor = 'ADMIN'): Promise<Incident> {
    return request<Incident>(`/api/v1/incidents/${incidentId}/activate-irt`, {
      method: 'POST',
      body: JSON.stringify({ commanderName, actor }),
    });
  },

  async listAdminUnits(): Promise<AdministrativeUnit[]> {
    return request<AdministrativeUnit[]>('/api/v1/irs/admin-units');
  },

  async listPersonnel(): Promise<IrsPersonnel[]> {
    return request<IrsPersonnel[]>('/api/v1/irs/personnel');
  },

  async listRoles(): Promise<IrsRoleDefinition[]> {
    return request<IrsRoleDefinition[]>('/api/v1/irs/roles');
  },

  async listAssignments(incidentId: string): Promise<IncidentIrsAssignment[]> {
    return request<IncidentIrsAssignment[]>(`/api/v1/irs/assignments?incidentId=${incidentId}`);
  },

  async assignRole(
    incidentId: string,
    roleId: string,
    personnelId: string,
    assignmentType: 'OFFICIAL_DESIGNATION' | 'PROPOSED_MAPPING' | 'APPLICATION_USER',
    appointedBy: string,
    notes?: string,
    actor = 'ADMIN'
  ): Promise<IncidentIrsAssignment> {
    return request<IncidentIrsAssignment>('/api/v1/irs/assignments', {
      method: 'POST',
      body: JSON.stringify({
        incidentId,
        roleId,
        personnelId,
        assignmentType,
        appointedBy,
        notes,
        actor,
      }),
    });
  },
};
