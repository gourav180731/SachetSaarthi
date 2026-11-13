export type Severity = 'EXTREME' | 'SEVERE' | 'MODERATE' | 'MINOR' | 'UNKNOWN';
export type Urgency = 'IMMEDIATE' | 'EXPECTED' | 'FUTURE' | 'PAST' | 'UNKNOWN';
export type Certainty = 'OBSERVED' | 'LIKELY' | 'POSSIBLE' | 'UNLIKELY' | 'UNKNOWN';
export type AlertStatus = 'DRAFT' | 'ACTIVE' | 'EXPIRED' | 'CANCELLED';

export interface AlertArea {
  id?: string;
  description: string;
  polygonGeoJson?: string | null;
  circleGeoJson?: string | null;
}

export interface AlertResponse {
  id: string;
  identifier: string;
  sender: string;
  sentTime: string;
  status: AlertStatus;
  scope: string;
  category: string;
  event: string;
  urgency: Urgency;
  severity: Severity;
  certainty: Certainty;
  effectiveTime?: string | null;
  onset?: string | null;
  expiryTime: string;
  headline: string;
  description: string;
  instruction: string;
  language: string;
  areas: AlertArea[];
  expired: boolean;
  version?: number;
}
