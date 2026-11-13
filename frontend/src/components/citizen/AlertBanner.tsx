import React from 'react';
import { AlertResponse, Severity } from '../../types/alert';
import { BootstrapIcon } from '../common/BootstrapIcon';

interface AlertBannerProps {
  alerts: AlertResponse[];
  selectedAlert: AlertResponse | null;
  onSelectAlert: (alert: AlertResponse) => void;
}

function getSeverityColor(sev: Severity): string {
  switch (sev) {
    case 'EXTREME':
      return 'severity-extreme'; // Red
    case 'SEVERE':
      return 'severity-severe'; // Orange
    case 'MODERATE':
      return 'severity-moderate'; // Yellow
    case 'MINOR':
      return 'severity-minor'; // Blue
    default:
      return 'severity-unknown';
  }
}

export const AlertBanner: React.FC<AlertBannerProps> = ({
  alerts,
  selectedAlert,
  onSelectAlert,
}) => {
  if (!alerts || alerts.length === 0) {
    return (
      <section className="no-alert-banner" role="status" aria-live="polite">
        <BootstrapIcon name="check-circle-fill" size={20} className="text-emerald-500" />
        <div>
          <strong>वर्तमान में कोई गंभीर आधिकारिक चेतावनी सक्रिय नहीं है</strong>
          <span style={{ display: 'block', fontSize: '0.85rem', color: 'var(--text-secondary)' }}>
            No active emergency alerts in your region. You can ask general safety or disaster preparedness questions.
          </span>
        </div>
      </section>
    );
  }

  const alert = selectedAlert || alerts[0];
  const severityClass = getSeverityColor(alert.severity);

  return (
    <section
      className={`alert-banner-container ${severityClass}`}
      role="alert"
      aria-live="assertive"
      aria-label="आधिकारिक आपातकालीन चेतावनी"
    >
      {alerts.length > 1 && (
        <div className="alert-tabs" role="tablist" aria-label="सक्रिय चेतावनियाँ">
          {alerts.map((a, i) => (
            <button
              key={a.id}
              role="tab"
              aria-selected={a.id === alert.id}
              className={`alert-tab-btn ${a.id === alert.id ? 'active' : ''}`}
              onClick={() => onSelectAlert(a)}
            >
              <BootstrapIcon name="exclamation-triangle-fill" size={14} />
              <span>
                {a.event || `चेतावनी ${i + 1}`} ({a.severity})
              </span>
            </button>
          ))}
        </div>
      )}

      <div className="alert-content">
        <div className="alert-header-row">
          <div className="alert-badge-group">
            <span className="badge-severity">
              <BootstrapIcon name="shield-exclamation" size={14} />
              {alert.severity} ({alert.urgency || 'IMMEDIATE'})
            </span>
            <span className="badge-event">{alert.event}</span>
          </div>
          <div className="alert-time">
            <BootstrapIcon name="clock-history" size={14} />
            <span>समाप्ति (Expires): {new Date(alert.expiryTime).toLocaleTimeString([], { hour: '2-digit', minute: '2-digit' })}</span>
          </div>
        </div>

        <h2 className="alert-headline">{alert.headline}</h2>
        <p className="alert-description">{alert.description}</p>

        {alert.instruction && (
          <div className="alert-instructions">
            <strong>तत्काल सुरक्षा निर्देश (Instructions):</strong> {alert.instruction}
          </div>
        )}

        {alert.areas && alert.areas.length > 0 && (
          <div className="alert-areas">
            <BootstrapIcon name="geo-alt-fill" size={14} />
            <span>
              प्रभावित क्षेत्र (Affected Area):{' '}
              {alert.areas.map((area) => area.description).join(', ')}
            </span>
          </div>
        )}
      </div>
    </section>
  );
};
