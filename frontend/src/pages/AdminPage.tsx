import React, { useState, useEffect, useCallback } from 'react';
import { useAdminAuth } from '../contexts/AdminAuthContext';
import { adminService } from '../services/adminService';
import { alertService } from '../services/alertService';
import { AdminDashboardMetrics, KnowledgeDocument, SafetyAuditLog } from '../types/admin';
import { AlertResponse } from '../types/alert';
import { AdminLoginModal } from '../components/admin/AdminLoginModal';
import { MetricsOverview } from '../components/admin/MetricsOverview';
import { PendingReviewTable } from '../components/admin/PendingReviewTable';
import { SafetyAuditLogTable } from '../components/admin/SafetyAuditLogTable';
import { LiveAlertsTable } from '../components/admin/LiveAlertsTable';
import { OperationsWorkspace } from '../components/admin/OperationsWorkspace';
import { BootstrapIcon } from '../components/common/BootstrapIcon';

export const AdminPage: React.FC = () => {
  const { isAuthenticated, token, role, logout, isAuditor, openLoginModal } = useAdminAuth();

  const [activeView, setActiveView] = useState<'IRS_WORKSPACE' | 'ADMIN_DASHBOARD'>('IRS_WORKSPACE');
  const [metrics, setMetrics] = useState<AdminDashboardMetrics | null>(null);
  const [pendingDocs, setPendingDocs] = useState<KnowledgeDocument[]>([]);
  const [safetyLogs, setSafetyLogs] = useState<SafetyAuditLog[]>([]);
  const [liveAlerts, setLiveAlerts] = useState<AlertResponse[]>([]);
  const [loading, setLoading] = useState(false);

  const loadData = useCallback(async () => {
    if (!token) return;
    setLoading(true);
    try {
      const [m, docs, logs, alerts] = await Promise.all([
        adminService.getMetrics(token).catch(() => null),
        adminService.getPendingKnowledge(token).catch(() => []),
        adminService.getSafetyLogs(token).catch(() => []),
        alertService.getActiveAlerts().catch(() => []),
      ]);

      if (m) setMetrics(m);
      setPendingDocs(docs);
      setSafetyLogs(logs);
      setLiveAlerts(alerts);
    } catch (e) {
      console.warn('Error loading admin dashboard data:', e);
    } finally {
      setLoading(false);
    }
  }, [token]);

  useEffect(() => {
    if (isAuthenticated && token) {
      loadData();
    }
  }, [isAuthenticated, token, loadData]);

  const handleApprove = async (id: string, reason: string) => {
    if (!token) return;
    try {
      await adminService.approveDocument(token, id, reason);
      await loadData();
    } catch (e) {
      alert('Could not approve document');
    }
  };

  const handleReject = async (id: string, reason: string) => {
    if (!token) return;
    try {
      await adminService.rejectDocument(token, id, reason);
      await loadData();
    } catch (e) {
      alert('Could not reject document');
    }
  };

  return (
    <main id="main-content" className="admin-page-layout" role="main">
      <AdminLoginModal />

      <div className="admin-header-toolbar">
        <div className="admin-user-info">
          {isAuthenticated ? (
            <span className="badge badge-admin-auth">
              <BootstrapIcon name="person-check-fill" size={14} />
              <span>प्रशासक (Role): {role || 'SUPER_ADMIN'}</span>
            </span>
          ) : (
            <span className="badge badge-admin-unauth">
              <BootstrapIcon name="shield-lock-fill" size={14} />
              <span>अनधिकृत (Unauthenticated)</span>
            </span>
          )}
        </div>

        <div className="admin-actions-group">
          {isAuthenticated ? (
            <>
              <button
                type="button"
                onClick={loadData}
                disabled={loading}
                className="btn-admin-action"
                title="डैशबोर्ड रीफ्रेश करें (Refresh Dashboard)"
              >
                <BootstrapIcon name="arrow-repeat" size={14} className={loading ? 'spin' : ''} />
                <span>रीफ्रेश (Refresh)</span>
              </button>
              <button
                type="button"
                onClick={logout}
                className="btn-admin-logout"
                title="लॉगआउट करें (Logout)"
              >
                <BootstrapIcon name="box-arrow-right" size={14} />
                <span>लॉगआउट (Logout)</span>
              </button>
            </>
          ) : (
            <button
              type="button"
              onClick={openLoginModal}
              className="btn-admin-login-trigger"
            >
              <BootstrapIcon name="shield-lock-fill" size={14} />
              <span>लॉग इन करें (Log In)</span>
            </button>
          )}
        </div>
      </div>

      {isAuthenticated ? (
        <div className="space-y-6">
          {/* View Switcher Tabs */}
          <div className="flex gap-3 border-b border-slate-200 dark:border-slate-800 pb-3">
            <button
              onClick={() => setActiveView('IRS_WORKSPACE')}
              className={`px-4 py-2 rounded-xl text-xs font-bold flex items-center gap-2 transition-all ${
                activeView === 'IRS_WORKSPACE'
                  ? 'bg-primary text-white shadow-sm'
                  : 'bg-slate-100 dark:bg-slate-800 text-slate-700 dark:text-slate-300'
              }`}
            >
              <BootstrapIcon name="shield-lock-fill" size={14} />
              IRS Incident Operations Workspace
            </button>
            <button
              onClick={() => setActiveView('ADMIN_DASHBOARD')}
              className={`px-4 py-2 rounded-xl text-xs font-bold flex items-center gap-2 transition-all ${
                activeView === 'ADMIN_DASHBOARD'
                  ? 'bg-primary text-white shadow-sm'
                  : 'bg-slate-100 dark:bg-slate-800 text-slate-700 dark:text-slate-300'
              }`}
            >
              <BootstrapIcon name="journal-text" size={14} />
              Alert & Knowledge Base Administration
            </button>
          </div>

          {activeView === 'IRS_WORKSPACE' ? (
            <OperationsWorkspace />
          ) : (
            <div className="admin-dashboard-content">
              <MetricsOverview metrics={metrics} loading={loading} />
              <PendingReviewTable
                documents={pendingDocs}
                onApprove={handleApprove}
                onReject={handleReject}
                isAuditor={isAuditor}
                loading={loading}
              />
              <SafetyAuditLogTable logs={safetyLogs} loading={loading} />
              <LiveAlertsTable alerts={liveAlerts} loading={loading} />
            </div>
          )}
        </div>
      ) : (
        <div className="admin-unauth-prompt">
          <BootstrapIcon name="shield-lock-fill" size={48} className="text-amber-500" />
          <h3>व्यवस्थापक प्रमाणीकरण आवश्यक है (Authentication Required)</h3>
          <p>
            परिचालन मेट्रिक्स, ज्ञान समीक्षा एवं सुरक्षा ऑडिट लॉग देखने के लिए कृपया लॉग इन करें।
          </p>
          <button type="button" onClick={openLoginModal} className="btn-primary-login">
            🔐 लॉग इन विंडो खोलें (Open Login Dialog)
          </button>
        </div>
      )}
    </main>
  );
};
