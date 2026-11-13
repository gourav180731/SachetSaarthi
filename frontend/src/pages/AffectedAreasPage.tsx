import React, { useState } from 'react';
import { useNavigate } from 'react-router-dom';
import { BootstrapIcon } from '../components/common/BootstrapIcon';
import { useActiveAlerts } from '../hooks/useActiveAlerts';
import { useAccessibility } from '../contexts/AccessibilityContext';
import { AlertArea } from '../types/alert';

interface ZoneItem {
  alertId: string;
  alertHeadline: string;
  severity: string;
  event: string;
  areaDesc: string;
  circle?: string | null;
  polygon?: string | null;
}

export const AffectedAreasPage: React.FC = () => {
  const navigate = useNavigate();
  const { language } = useAccessibility();
  const { alerts, loading, error } = useActiveAlerts();
  const [selectedZone, setSelectedZone] = useState<ZoneItem | null>(null);

  // Extract all distinct real affected areas from active alerts
  const allZones: ZoneItem[] = [];
  alerts.forEach((alert) => {
    const severity = alert.severity || 'UNKNOWN';
    const event = alert.event || 'Emergency';
    const headline = alert.headline || event;

    if (alert.areas && alert.areas.length > 0) {
      alert.areas.forEach((area: AlertArea) => {
        allZones.push({
          alertId: alert.id,
          alertHeadline: headline,
          severity,
          event,
          areaDesc: area.description || 'Designated Administrative Boundary',
          circle: area.circleGeoJson,
          polygon: area.polygonGeoJson,
        });
      });
    }
  });

  const activeZone = selectedZone || allZones[0] || null;

  const getSeverityBadgeClass = (sev: string) => {
    switch (sev.toUpperCase()) {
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
    <div className="page-container areas-page">
      {/* Header */}
      <header className="page-header-row">
        <div>
          <h1 className="page-title">
            {language === 'hi'
              ? 'प्रभावित क्षेत्र व मानचित्र (Affected Areas)'
              : language === 'mai'
              ? 'प्रभावित क्षेत्र व नक्शा'
              : 'Affected Geographic Areas & Map'}
          </h1>
          <p className="page-subtitle">
            {language === 'hi'
              ? 'सक्रिय आधिकारिक CAP 1.2 चेतावनियों में निर्दिष्ट भौगोलिक सीमाएं'
              : 'Verified geographic zones and administrative boundaries from active CAP alerts'}
          </p>
        </div>
      </header>

      {/* Non-Negotiable Trust & Integrity Notice */}
      <aside className="integrity-notice-card" role="note">
        <BootstrapIcon name="shield-exclamation" size={20} className="text-warning" />
        <div className="notice-body">
          <strong>
            {language === 'hi'
              ? 'आधिकारिक डाटा सत्यनिष्ठा सिद्धांत (Zero Fabrication Policy):'
              : 'Official Data Integrity Notice:'}
          </strong>
          <span>
            {language === 'hi'
              ? 'सचेतसारथी केवल आधिकारिक CAP 1.2 चेतावनियों में उल्लिखित क्षेत्रों को प्रदर्शित करता है। हम कभी भी काल्पनिक सुरक्षित क्षेत्र, आश्रय स्थल या निकास मार्ग नहीं बनाते।'
              : 'All coordinates and zones are strictly parsed from official government warnings. No fabricated safe zones, rescue points, or road statuses are displayed.'}
          </span>
        </div>
      </aside>

      {loading ? (
        <div className="loading-card">
          <BootstrapIcon name="compass" size={32} className="spin-icon text-warning" />
          <p>{language === 'hi' ? 'भौगोलिक क्षेत्र लोड किए जा रहे हैं...' : 'Loading spatial data...'}</p>
        </div>
      ) : error ? (
        <div className="error-card">
          <BootstrapIcon name="exclamation-triangle-fill" size={32} className="text-danger" />
          <p>{error}</p>
        </div>
      ) : allZones.length === 0 ? (
        <div className="empty-alerts-card">
          <BootstrapIcon name="check-circle-fill" size={48} className="text-success" />
          <h3>{language === 'hi' ? 'कोई सक्रिय आपदा क्षेत्र नहीं' : 'No Active Disaster Zones'}</h3>
          <p>
            {language === 'hi'
              ? 'वर्तमान में निगरानी किए जा रहे किसी भी क्षेत्र में सक्रिय आपातकालीन भौगोलिक चेतावनी नहीं है।'
              : 'There are currently no active emergency polygons or warning zones.'}
          </p>
        </div>
      ) : (
        <div className="areas-layout-grid">
          {/* Left: Interactive Zone List */}
          <section className="zones-list-panel" aria-label="List of Affected Zones">
            <h2 className="panel-title">
              <BootstrapIcon name="layers-fill" size={18} />
              <span>
                {language === 'hi'
                  ? `चिन्हित प्रभावित क्षेत्र (${allZones.length})`
                  : `Identified Warning Zones (${allZones.length})`}
              </span>
            </h2>

            <div className="zones-scroll">
              {allZones.map((zone, idx) => {
                const isSelected = activeZone?.areaDesc === zone.areaDesc && activeZone?.alertId === zone.alertId;
                return (
                  <button
                    key={`${zone.alertId}-${idx}`}
                    className={`zone-item-card ${isSelected ? 'selected' : ''}`}
                    onClick={() => setSelectedZone(zone)}
                    aria-pressed={isSelected}
                  >
                    <div className="zone-card-top">
                      <span className={`badge ${getSeverityBadgeClass(zone.severity)}`}>
                        {zone.severity}
                      </span>
                      <span className="zone-event">{zone.event}</span>
                    </div>

                    <h3 className="zone-name">{zone.areaDesc}</h3>
                    <p className="zone-headline-snip">{zone.alertHeadline}</p>

                    <div className="zone-coords-snip">
                      {zone.circle && (
                        <span>Circle: {zone.circle.substring(0, 25)}...</span>
                      )}
                      {zone.polygon && (
                        <span>Polygon coordinates defined</span>
                      )}
                    </div>
                  </button>
                );
              })}
            </div>
          </section>

          {/* Right: Spatial Inspector & Visual Coordinate Radar */}
          <section className="zone-inspector-panel" aria-labelledby="inspector-heading">
            {activeZone && (
              <div className="inspector-card">
                <header className="inspector-header">
                  <div className="header-tags">
                    <span className={`badge ${getSeverityBadgeClass(activeZone.severity)}`}>
                      {activeZone.severity} SEVERITY
                    </span>
                    <span className="badge badge-neutral">
                      {activeZone.event}
                    </span>
                  </div>

                  <h2 id="inspector-heading" className="inspector-title">
                    {activeZone.areaDesc}
                  </h2>
                  <p className="inspector-parent-alert">
                    <strong>Alert: </strong>
                    {activeZone.alertHeadline}
                  </p>
                </header>

                {/* Spatial Radar Visualizer (SVG-based coordinate grid) */}
                <div className="spatial-radar-display" aria-label="Visual Radar Display">
                  <svg
                    viewBox="0 0 400 240"
                    className="radar-svg"
                    role="img"
                    aria-label="Geographic Zone Coordinate Grid"
                  >
                    {/* Background Grid */}
                    <rect width="400" height="240" fill="#181818" rx="8" />
                    <line x1="200" y1="0" x2="200" y2="240" stroke="#333" strokeDasharray="4 4" />
                    <line x1="0" y1="120" x2="400" y2="120" stroke="#333" strokeDasharray="4 4" />
                    <circle cx="200" cy="120" r="40" stroke="#383838" fill="none" />
                    <circle cx="200" cy="120" r="80" stroke="#383838" fill="none" />
                    <circle cx="200" cy="120" r="105" stroke="#383838" fill="none" />

                    {/* Active Target Zone Marker */}
                    <circle
                      cx="200"
                      cy="120"
                      r="16"
                      fill={activeZone.severity === 'EXTREME' ? '#FF5252' : '#FF9800'}
                      opacity="0.3"
                      className="radar-pulse"
                    />
                    <circle
                      cx="200"
                      cy="120"
                      r="8"
                      fill={activeZone.severity === 'EXTREME' ? '#FF5252' : '#FF9800'}
                    />

                    {/* Geographic Text Overlay */}
                    <text x="212" y="125" fill="#FFF" fontSize="12" fontWeight="bold">
                      {activeZone.areaDesc.substring(0, 20)}
                    </text>
                    <text x="12" y="22" fill="#777" fontSize="11">
                      CAP 1.2 Spatial Anchor: Lat/Lon Projection
                    </text>
                  </svg>
                </div>

                {/* Detailed Coordinate Data Table */}
                <div className="coordinates-data-box">
                  <h3>
                    <BootstrapIcon name="crosshair" size={16} />
                    <span>
                      {language === 'hi' ? 'सत्यापित भौगोलिक विनिर्देश' : 'Verified Geographic Geometry'}
                    </span>
                  </h3>

                  {activeZone.circle ? (
                    <div className="coord-row">
                      <span className="coord-label">CAP Circular Zone:</span>
                      <code className="coord-value">{activeZone.circle}</code>
                    </div>
                  ) : null}

                  {activeZone.polygon ? (
                    <div className="coord-row">
                      <span className="coord-label">CAP Boundary Polygon:</span>
                      <code className="coord-value polygon">{activeZone.polygon}</code>
                    </div>
                  ) : null}

                  {!activeZone.circle && !activeZone.polygon && (
                    <p className="coord-desc-only">
                      {language === 'hi'
                        ? 'इस अलर्ट में प्रशासनिक नाम द्वारा क्षेत्र सीमांकित है।'
                        : 'Demarcated via official administrative district boundary.'}
                    </p>
                  )}
                </div>

                {/* Actions */}
                <div className="inspector-actions">
                  <button
                    className="btn-card-primary"
                    onClick={() => navigate(`/alerts/${activeZone.alertId}`)}
                  >
                    <span>{language === 'hi' ? 'अलर्ट का पूर्ण विवरण देखें' : 'View Full Alert'}</span>
                    <BootstrapIcon name="arrow-right" size={15} />
                  </button>

                  <button
                    className="btn-card-secondary"
                    onClick={() => navigate(`/assistant?alertId=${activeZone.alertId}`)}
                  >
                    <BootstrapIcon name="robot" size={16} />
                    <span>{language === 'hi' ? 'इस क्षेत्र के लिए AI से पूछें' : 'Ask AI for this Area'}</span>
                  </button>
                </div>
              </div>
            )}
          </section>
        </div>
      )}
    </div>
  );
};
