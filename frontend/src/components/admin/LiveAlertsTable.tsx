import React from 'react';
import { AlertResponse } from '../../types/alert';
import { BootstrapIcon } from '../common/BootstrapIcon';

interface LiveAlertsTableProps {
  alerts: AlertResponse[];
  loading: boolean;
}

export const LiveAlertsTable: React.FC<LiveAlertsTableProps> = ({ alerts, loading }) => {
  if (loading) {
    return <div className="table-loading">चेतावनियाँ लोड हो रही हैं... (Loading alerts feed...)</div>;
  }

  return (
    <section className="admin-table-section" aria-label="सक्रिय चेतावनी निगरानी">
      <div className="section-header-row">
        <h3>Live Emergency Alerts Feed (सक्रिय चेतावनी निगरानी)</h3>
      </div>

      <div className="table-responsive">
        <table className="admin-data-table">
          <thead>
            <tr>
              <th scope="col">घटना (Event)</th>
              <th scope="col">शीर्षक (Headline)</th>
              <th scope="col">गंभीरता (Severity)</th>
              <th scope="col">तात्कालिकता (Urgency)</th>
              <th scope="col">स्थिति (Status)</th>
              <th scope="col">समाप्ति (Expires)</th>
            </tr>
          </thead>
          <tbody>
            {alerts.length === 0 ? (
              <tr>
                <td colSpan={6} className="empty-row">
                  वर्तमान में कोई सक्रिय चेतावनी नहीं है (No active alerts currently stored).
                </td>
              </tr>
            ) : (
              alerts.map((alert) => (
                <tr key={alert.id}>
                  <td>
                    <div className="event-title-cell">
                      <BootstrapIcon name="exclamation-triangle-fill" size={14} className="text-amber-500" />
                      <strong>{alert.event}</strong>
                    </div>
                  </td>
                  <td>{alert.headline}</td>
                  <td>
                    <span className={`badge-severity-pill ${alert.severity.toLowerCase()}`}>
                      {alert.severity}
                    </span>
                  </td>
                  <td>{alert.urgency}</td>
                  <td>
                    <span className={`badge-status-pill ${alert.status.toLowerCase()}`}>
                      {alert.status}
                    </span>
                  </td>
                  <td>
                    <div className="expiry-cell">
                      <BootstrapIcon name="clock-history" size={12} />
                      <span>{new Date(alert.expiryTime).toLocaleString()}</span>
                    </div>
                  </td>
                </tr>
              ))
            )}
          </tbody>
        </table>
      </div>
    </section>
  );
};
