import React, { useState } from 'react';
import { useNavigate } from 'react-router-dom';
import {
  BootstrapIcon,
  getHazardIconName,
  getSeverityIconName,
} from '../components/common/BootstrapIcon';
import { useActiveAlerts } from '../hooks/useActiveAlerts';
import { useAccessibility } from '../contexts/AccessibilityContext';
import { AlertResponse } from '../types/alert';

export const AlertsPage: React.FC = () => {
  const navigate = useNavigate();
  const { language } = useAccessibility();
  const { alerts, loading, error, refresh } = useActiveAlerts();
  const [filterSeverity, setFilterSeverity] = useState<string>('ALL');
  const [searchQuery, setSearchQuery] = useState<string>('');

  const filteredAlerts = alerts.filter((alert: AlertResponse) => {
    const severity = (alert.severity || 'UNKNOWN').toUpperCase();
    if (filterSeverity !== 'ALL' && severity !== filterSeverity) {
      return false;
    }
    if (searchQuery.trim()) {
      const q = searchQuery.toLowerCase();
      const matchHeadline = alert.headline?.toLowerCase().includes(q);
      const matchEvent = alert.event?.toLowerCase().includes(q);
      const matchDesc = alert.description?.toLowerCase().includes(q);
      const matchArea = alert.areas?.some((a) =>
        a.description?.toLowerCase().includes(q)
      );
      return matchHeadline || matchEvent || matchDesc || matchArea;
    }
    return true;
  });

  const getSeverityBadgeClass = (severity?: string) => {
    switch ((severity || '').toUpperCase()) {
      case 'EXTREME':
        return 'badge-danger';
      case 'SEVERE':
        return 'badge-warning';
      case 'MODERATE':
        return 'badge-accent';
      default:
        return 'badge-info';
    }
  };

  return (
    <div className="page-container alerts-page">
      {/* Header and Controls */}
      <div className="page-header-row">
        <div>
          <h1 className="page-title">
            {language === 'hi'
              ? 'आधिकारिक आपातकालीन अलर्ट'
              : language === 'mai'
              ? 'आधिकारिक आपातकालीन चेतावनी'
              : 'Official Emergency Alerts'}
          </h1>
          <p className="page-subtitle">
            {language === 'hi'
              ? 'सत्यापित C-DOT, NDMA व राज्य आपदा प्रबंधन प्राधिकरण द्वारा जारी चेतावनियां'
              : 'Real-time verified CAP 1.2 warnings from official emergency authorities'}
          </p>
        </div>

        <button
          onClick={refresh}
          className="btn-refresh"
          disabled={loading}
          aria-label="Refresh active alerts"
        >
          <BootstrapIcon name="arrow-repeat" size={15} className={loading ? 'spin-icon' : ''} />
          <span>{language === 'hi' ? 'ताज़ा करें' : 'Refresh'}</span>
        </button>
      </div>

      {/* Filter and Search Bar */}
      <div className="alerts-control-bar">
        <div className="search-box">
          <BootstrapIcon name="search" size={16} className="search-icon" />
          <input
            type="search"
            placeholder={
              language === 'hi'
                ? 'आपदा का नाम या प्रभावित जिला खोजें...'
                : 'Search event, district or area...'
            }
            value={searchQuery}
            onChange={(e) => setSearchQuery(e.target.value)}
            className="search-input"
            aria-label="Filter alerts by text"
          />
        </div>

        <div className="severity-filter-group" role="radiogroup" aria-label="Filter by Severity">
          {['ALL', 'EXTREME', 'SEVERE', 'MODERATE'].map((sev) => (
            <button
              key={sev}
              className={`btn-filter-pill ${filterSeverity === sev ? 'active' : ''}`}
              onClick={() => setFilterSeverity(sev)}
            >
              {sev === 'ALL'
                ? language === 'hi'
                  ? 'सभी अलर्ट'
                  : 'All'
                : sev}
            </button>
          ))}
        </div>
      </div>

      {/* Alert Feed Content */}
      {loading ? (
        <div className="loading-card" role="status">
          <BootstrapIcon name="arrow-repeat" size={28} className="spin-icon text-warning" />
          <p>{language === 'hi' ? 'नवीनतम अलर्ट प्राप्त किए जा रहे हैं...' : 'Retrieving active alerts...'}</p>
        </div>
      ) : error ? (
        <div className="error-card" role="alert">
          <BootstrapIcon name="exclamation-triangle-fill" size={28} className="text-danger" />
          <p>{error}</p>
          <button onClick={refresh} className="btn-retry">
            {language === 'hi' ? 'पुनः प्रयास करें' : 'Retry'}
          </button>
        </div>
      ) : filteredAlerts.length === 0 ? (
        <div className="empty-alerts-card">
          <BootstrapIcon name="shield-check" size={48} className="text-success" />
          <h3>{language === 'hi' ? 'कोई सक्रिय अलर्ट नहीं' : 'No Active Alerts Found'}</h3>
          <p>
            {searchQuery || filterSeverity !== 'ALL'
              ? language === 'hi'
                ? 'चयनित फ़िल्टर के अनुसार कोई चेतावनी नहीं मिली।'
                : 'No alerts match your search or severity filter.'
              : language === 'hi'
              ? 'वर्तमान में आपके क्षेत्र में कोई आधिकारिक आपातकालीन अलर्ट सक्रिय नहीं है। सतर्क रहें।'
              : 'There are currently no active official CAP alerts in your monitored zone.'}
          </p>
        </div>
      ) : (
        <div className="alerts-card-list">
          {filteredAlerts.map((alert: AlertResponse) => {
            const severity = alert.severity || 'UNKNOWN';
            const headline = alert.headline || `${alert.event || 'आपदा चेतावनी'}`;
            const areas = alert.areas?.map((a) => a.description).filter(Boolean) || [];
            const hazardIcon = getHazardIconName(alert.event || alert.category);
            const severityIcon = getSeverityIconName(severity);

            return (
              <article
                key={alert.id}
                className="alert-list-card"
                aria-labelledby={`alert-heading-${alert.id}`}
              >
                <div className="alert-card-header">
                  <div className="header-badges">
                    <span className={`badge ${getSeverityBadgeClass(severity)} flex items-center gap-1`}>
                      <BootstrapIcon name={severityIcon} size={12} />
                      {severity}
                    </span>
                    <span className="badge badge-neutral flex items-center gap-1">
                      <BootstrapIcon name={hazardIcon} size={12} />
                      {alert.status || 'ACTIVE'}
                    </span>
                    <span className="sender-tag">
                      {alert.sender || 'Official Warning Authority'}
                    </span>
                  </div>

                  <div className="alert-time-meta">
                    <BootstrapIcon name="clock-history" size={13} />
                    <span>
                      {alert.sentTime
                        ? new Date(alert.sentTime).toLocaleTimeString([], {
                            hour: '2-digit',
                            minute: '2-digit',
                          })
                        : 'Active Now'}
                    </span>
                  </div>
                </div>

                <div className="alert-card-body">
                  <h2 id={`alert-heading-${alert.id}`} className="alert-card-headline">
                    {headline}
                  </h2>

                  <p className="alert-card-desc">
                    {alert.description ||
                      (language === 'hi'
                        ? 'आधिकारिक स्रोत से विस्तृत जानकारी उपलब्ध।'
                        : 'Official advisory available.')}
                  </p>

                  {areas.length > 0 && (
                    <div className="alert-areas-list">
                      <BootstrapIcon name="geo-alt-fill" size={15} className="text-warning" />
                      <span>
                        <strong>{language === 'hi' ? 'प्रभावित क्षेत्र: ' : 'Affected: '}</strong>
                        {areas.slice(0, 3).join(', ')}
                        {areas.length > 3 ? ` +${areas.length - 3} more` : ''}
                      </span>
                    </div>
                  )}
                </div>

                <div className="alert-card-actions">
                  <button
                    className="btn-card-primary"
                    onClick={() => navigate(`/alerts/${alert.id}`)}
                    aria-label={`View details and safety instructions for ${headline}`}
                  >
                    <span>{language === 'hi' ? 'विवरण व सुरक्षा निर्देश देखें' : 'View Details & Safety'}</span>
                    <BootstrapIcon name="arrow-right" size={15} />
                  </button>

                  <button
                    className="btn-card-secondary"
                    onClick={() => navigate(`/assistant?alertId=${alert.id}`)}
                    aria-label={`Ask AI Assistant about ${headline}`}
                  >
                    <BootstrapIcon name="robot" size={15} />
                    <span>{language === 'hi' ? 'AI से पूछें' : 'Ask AI'}</span>
                  </button>
                </div>
              </article>
            );
          })}
        </div>
      )}
    </div>
  );
};
