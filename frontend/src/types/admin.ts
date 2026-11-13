export interface AdminSession {
  authenticated: boolean;
  token: string;
  username: string;
  role: 'SUPER_ADMIN' | 'ADMIN' | 'AUDITOR';
  expiresAt: string;
}

export interface AdminDashboardMetrics {
  activeAlerts: number;
  approvedKnowledgeDocuments: number;
  pendingKnowledgeReview: number;
  safetyViolationsIntercepted: number;
  activePushSubscribers: number;
  systemHealthStatus: string;
  totalAlerts?: number;
  totalSafetyEvaluations?: number;
}

export interface KnowledgeDocument {
  id: string;
  title: string;
  category: string;
  status: 'DRAFT' | 'PENDING_REVIEW' | 'APPROVED' | 'REJECTED';
  currentVersion: number;
  sourceOrganization?: string;
  uploadedAt: string;
}

export interface SafetyAuditLog {
  id: string;
  category: string;
  riskLevel: 'LOW_RISK' | 'HIGH_RISK' | 'CRITICAL_RISK';
  approved: boolean;
  violationsCount: number;
  actionTaken: string;
  evaluatedAt: string;
}
