import { request } from './api';

export interface RouteSegment {
  id: string;
  incidentId?: string;
  routeName: string;
  startPointName: string;
  endPointName: string;
  startLat: number;
  startLon: number;
  endLat: number;
  endLon: number;
  status: 'OPEN' | 'CAUTION' | 'RESTRICTED' | 'BLOCKED' | 'UNDER_REPAIR';
  roadCondition?: string;
  hazardType?: string;
  waterDepthCm?: number;
  alternativeRouteNotes?: string;
  lastVerifiedAt?: string;
  verifiedBy?: string;
  isDemonstration: boolean;
}

export interface HazardZone {
  id: string;
  incidentId: string;
  zoneName: string;
  hazardType: string;
  severity: 'LOW' | 'MODERATE' | 'SEVERE' | 'EXTREME';
  centerLat: number;
  centerLon: number;
  radiusMeters: number;
  waterDepthCm?: number;
  evacuationOrdered: boolean;
  active: boolean;
  reportedAt: string;
  verifiedBy?: string;
  isDemonstration: boolean;
}

export const gisService = {
  async listRoutes(incidentId?: string): Promise<RouteSegment[]> {
    const url = incidentId ? `/api/v1/gis/routes?incidentId=${incidentId}` : '/api/v1/gis/routes';
    return request<RouteSegment[]>(url);
  },

  async listHazards(incidentId?: string): Promise<HazardZone[]> {
    const url = incidentId ? `/api/v1/gis/hazards?incidentId=${incidentId}` : '/api/v1/gis/hazards';
    return request<HazardZone[]>(url);
  },

  async updateRouteStatus(
    routeId: string,
    status: RouteSegment['status'],
    reason: string,
    waterDepthCm?: number,
    alternativeNotes?: string,
    verifiedBy = 'SITUATION_UNIT'
  ): Promise<RouteSegment> {
    return request<RouteSegment>(`/api/v1/gis/routes/${routeId}/status`, {
      method: 'PUT',
      body: JSON.stringify({
        status,
        reason,
        waterDepthCm,
        alternativeNotes,
        verifiedBy,
      }),
    });
  },
};
