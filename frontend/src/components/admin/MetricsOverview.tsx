import React from 'react';
import { AdminDashboardMetrics } from '../../types/admin';
import { BootstrapIcon } from '../common/BootstrapIcon';

interface MetricsOverviewProps {
  metrics: AdminDashboardMetrics | null;
  loading: boolean;
}

export const MetricsOverview: React.FC<MetricsOverviewProps> = ({ metrics, loading }) => {
  if (loading) {
    return <div className="metrics-loading">लोड हो रहा है... (Loading operational metrics...)</div>;
  }

  return (
    <section className="metrics-section" aria-label="परिचालन स्थिति अवलोकन">
      <div className="section-header-row">
        <h2>Operational Status Overview (परिचालन स्थिति)</h2>
        <span className="health-status-badge">
          <BootstrapIcon name="activity" size={14} />
          <span>सिस्टम स्थिति: {metrics?.systemHealthStatus || 'ONLINE'}</span>
        </span>
      </div>

      <div className="metrics-grid">
        <div className="metric-card card-alerts">
          <div className="metric-icon-box">
            <BootstrapIcon name="exclamation-triangle-fill" size={20} className="text-rose-500" />
          </div>
          <div className="metric-details">
            <span className="metric-label">Active Alerts (सक्रिय चेतावनियाँ)</span>
            <span className="metric-number text-danger">{metrics?.activeAlerts ?? 0}</span>
          </div>
        </div>

        <div className="metric-card card-approved">
          <div className="metric-icon-box">
            <BootstrapIcon name="journal-check" size={20} className="text-emerald-500" />
          </div>
          <div className="metric-details">
            <span className="metric-label">Approved Knowledge Docs (स्वीकृत ज्ञान)</span>
            <span className="metric-number text-success">{metrics?.approvedKnowledgeDocuments ?? 0}</span>
          </div>
        </div>

        <div className="metric-card card-pending">
          <div className="metric-icon-box">
            <BootstrapIcon name="clock-history" size={20} className="text-amber-500" />
          </div>
          <div className="metric-details">
            <span className="metric-label">Pending Review Queue (समीक्षा लंबित)</span>
            <span className="metric-number text-warning">{metrics?.pendingKnowledgeReview ?? 0}</span>
          </div>
        </div>

        <div className="metric-card card-safety">
          <div className="metric-icon-box">
            <BootstrapIcon name="shield-exclamation" size={20} className="text-rose-500" />
          </div>
          <div className="metric-details">
            <span className="metric-label">Safety Violations Intercepted (रोके गए उल्लंघन)</span>
            <span className="metric-number text-danger">{metrics?.safetyViolationsIntercepted ?? 0}</span>
          </div>
        </div>

        <div className="metric-card card-subscribers">
          <div className="metric-icon-box">
            <BootstrapIcon name="people-fill" size={20} className="text-sky-400" />
          </div>
          <div className="metric-details">
            <span className="metric-label">Web Push Subscribers (सक्रिय ग्राहक)</span>
            <span className="metric-number text-info">{metrics?.activePushSubscribers ?? 0}</span>
          </div>
        </div>
      </div>
    </section>
  );
};
