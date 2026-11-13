import React, { useEffect, useState } from 'react';
import { useParams, useNavigate } from 'react-router-dom';
import {
  BootstrapIcon,
  getHazardIconName,
  getSeverityIconName,
} from '../components/common/BootstrapIcon';
import { alertService } from '../services/alertService';
import { AlertResponse, AlertArea } from '../types/alert';
import { useAccessibility } from '../contexts/AccessibilityContext';

export const AlertDetailPage: React.FC = () => {
  const { id } = useParams<{ id: string }>();
  const navigate = useNavigate();
  const { language } = useAccessibility();
  const [alert, setAlert] = useState<AlertResponse | null>(null);
  const [loading, setLoading] = useState<boolean>(true);
  const [error, setError] = useState<string | null>(null);

  useEffect(() => {
    if (!id) return;
    const fetchDetail = async () => {
      try {
        setLoading(true);
        const data = await alertService.getAlertById(id);
        setAlert(data);
      } catch (err: any) {
        setError(
          language === 'hi'
            ? 'अलर्ट विवरण लोड करने में असमर्थ। कृपया बाद में प्रयास करें।'
            : 'Unable to load alert details. Please try again.'
        );
      } finally {
        setLoading(false);
      }
    };
    fetchDetail();
  }, [id, language]);

  if (loading) {
    return (
      <div className="page-container alert-detail-page">
        <div className="loading-card">
          <BootstrapIcon name="arrow-repeat" size={32} className="spin-icon text-warning" />
          <p>{language === 'hi' ? 'अलर्ट विवरण प्राप्त किया जा रहा है...' : 'Loading alert specifications...'}</p>
        </div>
      </div>
    );
  }

  if (error || !alert) {
    return (
      <div className="page-container alert-detail-page">
        <div className="error-card">
          <BootstrapIcon name="exclamation-triangle-fill" size={32} className="text-danger" />
          <h2>{language === 'hi' ? 'अलर्ट नहीं मिला' : 'Alert Not Found'}</h2>
          <p>{error || 'Requested alert identifier does not exist or has expired.'}</p>
          <button className="btn-secondary" onClick={() => navigate('/alerts')}>
            <BootstrapIcon name="arrow-left" size={16} />
            <span>{language === 'hi' ? 'सभी अलर्ट पर लौटें' : 'Back to Alerts'}</span>
          </button>
        </div>
      </div>
    );
  }

  const severity = (alert.severity || 'UNKNOWN').toUpperCase();
  const urgency = (alert.urgency || 'UNKNOWN').toUpperCase();
  const certainty = (alert.certainty || 'UNKNOWN').toUpperCase();
  const headline = alert.headline || alert.event || 'Emergency Warning';
  const hazardIcon = getHazardIconName(alert.event || alert.category);
  const severityIcon = getSeverityIconName(severity);

  const getSeverityBadgeClass = (sev: string) => {
    switch (sev) {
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
    <div className="page-container alert-detail-page">
      {/* Top Action Bar */}
      <div className="detail-top-nav">
        <button
          className="btn-back-clean"
          onClick={() => navigate('/alerts')}
          aria-label="Back to active alerts"
        >
          <BootstrapIcon name="arrow-left" size={18} />
          <span>{language === 'hi' ? 'अलर्ट सूची पर लौटें' : 'Back to Active Alerts'}</span>
        </button>

        <div className="detail-top-actions">
          <button
            className="btn-detail-action"
            onClick={() => navigate(`/assistant?alertId=${alert.id}`)}
          >
            <BootstrapIcon name="robot" size={18} />
            <span>{language === 'hi' ? 'AI से सवाल पूछें' : 'Ask AI About This'}</span>
          </button>
        </div>
      </div>

      {/* Main Alert Card */}
      <article className="alert-detail-card" aria-labelledby="alert-detail-title">
        {/* Header Ribbon */}
        <header className="detail-card-header">
          <div className="detail-badges-row">
            <span className={`badge ${getSeverityBadgeClass(severity)} flex items-center gap-1`}>
              <BootstrapIcon name={severityIcon} size={12} />
              {severity} SEVERITY
            </span>
            <span className="badge badge-neutral flex items-center gap-1">
              <BootstrapIcon name={hazardIcon} size={12} />
              {urgency} URGENCY
            </span>
            <span className="badge badge-info">
              {certainty} CERTAINTY
            </span>
            <span className="detail-sender">
              {alert.sender || 'Official Authority'}
            </span>
          </div>

          <h1 id="alert-detail-title" className="detail-title">
            {headline}
          </h1>

          <div className="detail-time-grid">
            <div className="time-item">
              <BootstrapIcon name="clock-history" size={15} />
              <span>
                <strong>{language === 'hi' ? 'जारी करने का समय: ' : 'Sent: '}</strong>
                {alert.sentTime ? new Date(alert.sentTime).toLocaleString() : 'Active'}
              </span>
            </div>
            {alert.expiryTime && (
              <div className="time-item">
                <BootstrapIcon name="clock-history" size={15} />
                <span>
                  <strong>{language === 'hi' ? 'समाप्ति समय: ' : 'Expires: '}</strong>
                  {new Date(alert.expiryTime).toLocaleString()}
                </span>
              </div>
            )}
          </div>
        </header>

        {/* Official Safety Instructions Box (Life-Safety Priority) */}
        <section className="safety-instruction-box" aria-labelledby="instruction-title">
          <div className="instruction-box-header">
            <BootstrapIcon name="shield-exclamation" size={22} className="text-danger" />
            <h2 id="instruction-title">
              {language === 'hi'
                ? 'आधिकारिक जीवन-सुरक्षा निर्देश (Official Instructions)'
                : 'Official Life-Safety Instructions'}
            </h2>
          </div>

          <div className="instruction-box-content">
            {alert.instruction ? (
              <p className="instruction-text">{alert.instruction}</p>
            ) : (
              <div className="instruction-fallback">
                <p>
                  {language === 'hi'
                    ? 'कृपया स्थानीय प्रशासन एवं आपदा प्रबंधन टीम के निर्देशों का पालन करें। जलमग्न रास्तों, बिजली के तारों और कमजोर संरचनाओं से दूर रहें। किसी भी आपात स्थिति में तुरंत 112 डायल करें।'
                    : 'Adhere strictly to civil defense guidelines. Avoid low-lying flooded areas and unstable structures. Dial 112 for immediate assistance.'}
                </p>
              </div>
            )}
          </div>
        </section>

        {/* Detailed Description */}
        <section className="detail-section" aria-labelledby="desc-title">
          <h2 id="desc-title" className="section-heading">
            <BootstrapIcon name="file-earmark-text-fill" size={17} />
            <span>{language === 'hi' ? 'विस्तृत विवरण (Description)' : 'Detailed Advisory'}</span>
          </h2>
          <p className="description-text">
            {alert.description || (language === 'hi' ? 'विवरण उपलब्ध नहीं है।' : 'No description provided.')}
          </p>
        </section>

        {/* Geographic Affected Areas */}
        <section className="detail-section" aria-labelledby="areas-title">
          <h2 id="areas-title" className="section-heading">
            <BootstrapIcon name="geo-alt-fill" size={17} />
            <span>{language === 'hi' ? 'प्रभावित भौगोलिक क्षेत्र (Affected Areas)' : 'Affected Geographic Zones'}</span>
          </h2>

          {alert.areas && alert.areas.length > 0 ? (
            <div className="affected-areas-grid">
              {alert.areas.map((area: AlertArea, idx: number) => (
                <div key={idx} className="area-box">
                  <div className="area-name">
                    <BootstrapIcon name="compass" size={15} className="text-warning" />
                    <strong>{area.description || 'Designated Warning Zone'}</strong>
                  </div>
                  {area.circleGeoJson && (
                    <div className="area-meta">
                      <span>Circle: {area.circleGeoJson}</span>
                    </div>
                  )}
                  {area.polygonGeoJson && (
                    <div className="area-meta">
                      <span>Polygon: {area.polygonGeoJson.substring(0, 50)}...</span>
                    </div>
                  )}
                </div>
              ))}
            </div>
          ) : (
            <p className="text-muted">
              {language === 'hi' ? 'विशिष्ट भौगोलिक सीमाएं विवरण में संलग्न हैं।' : 'Geographic boundaries included in official broadcast.'}
            </p>
          )}

          <div className="detail-map-link">
            <button
              className="btn-secondary"
              onClick={() => navigate('/areas')}
            >
              <BootstrapIcon name="pin-map-fill" size={15} />
              <span>{language === 'hi' ? 'प्रभावित क्षेत्र मानचित्र पर देखें' : 'View on Affected Areas Map'}</span>
            </button>
          </div>
        </section>

        {/* Specifications & CAP Technical Parameters */}
        <section className="detail-section" aria-labelledby="specs-title">
          <h2 id="specs-title" className="section-heading">
            <BootstrapIcon name="broadcast-pin" size={17} />
            <span>{language === 'hi' ? 'तकनीकी CAP 1.2 विनिर्देश' : 'CAP 1.2 Specifications'}</span>
          </h2>

          <div className="specs-table-grid">
            <div className="spec-item">
              <span className="spec-label">CAP Identifier</span>
              <span className="spec-value mono">{alert.identifier}</span>
            </div>
            <div className="spec-item">
              <span className="spec-label">Sender Authority</span>
              <span className="spec-value">{alert.sender}</span>
            </div>
            <div className="spec-item">
              <span className="spec-label">Status</span>
              <span className="spec-value">{alert.status}</span>
            </div>
            <div className="spec-item">
              <span className="spec-label">Scope</span>
              <span className="spec-value">{alert.scope}</span>
            </div>
            <div className="spec-item">
              <span className="spec-label">Category</span>
              <span className="spec-value">{alert.category || 'Geo'}</span>
            </div>
            <div className="spec-item">
              <span className="spec-label">Event Code</span>
              <span className="spec-value">{alert.event || 'Weather/Emergency'}</span>
            </div>
          </div>
        </section>

        {/* Bottom Action Footer */}
        <footer className="detail-footer-actions">
          <button
            className="btn-primary-large"
            onClick={() => navigate(`/assistant?alertId=${alert.id}`)}
          >
            <BootstrapIcon name="robot" size={19} />
            <span>{language === 'hi' ? 'इस अलर्ट के लिए AI सहायक से बात करें' : 'Talk with AI Assistant for this Alert'}</span>
          </button>

          <a href="tel:112" className="btn-call-112">
            <BootstrapIcon name="telephone-fill" size={16} />
            <span>{language === 'hi' ? 'तत्काल 112 डायल करें' : 'Emergency Call 112'}</span>
          </a>
        </footer>
      </article>
    </div>
  );
};
