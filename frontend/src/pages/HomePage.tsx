import React from 'react';
import { useNavigate } from 'react-router-dom';
import { BootstrapIcon, BootstrapIconName } from '../components/common/BootstrapIcon';
import { useAccessibility } from '../contexts/AccessibilityContext';
import { useActiveAlerts } from '../hooks/useActiveAlerts';

export const HomePage: React.FC = () => {
  const navigate = useNavigate();
  const { language } = useAccessibility();
  const { alerts } = useActiveAlerts();

  const activeAlertsCount = alerts.length;

  const features: {
    id: string;
    path: string;
    icon: BootstrapIconName;
    color: string;
    title: string;
    subtitle: string;
    badge: string;
    badgeType: string;
    desc: string;
  }[] = [
    {
      id: 'alerts',
      path: '/alerts',
      icon: 'exclamation-triangle-fill',
      color: 'feature-red',
      title: language === 'hi' ? 'आपदा अलर्ट' : language === 'mai' ? 'आपदा चेतावनी' : 'Emergency Alerts',
      subtitle: language === 'hi' ? 'सक्रिय आधिकारिक CAP चेतावनियां' : 'Active Official CAP Warnings',
      badge: activeAlertsCount > 0 ? `${activeAlertsCount} Active` : '0 Active',
      badgeType: activeAlertsCount > 0 ? 'badge-danger' : 'badge-neutral',
      desc:
        language === 'hi'
          ? 'बाढ़, चक्रवात, आंधी या भारी वर्षा के वास्तविक समय के आधिकारिक अलर्ट देखें व पढ़ें।'
          : 'Inspect verified CAP 1.2 emergency warnings for your region.',
    },
    {
      id: 'assistant',
      path: '/assistant',
      icon: 'robot',
      color: 'feature-blue',
      title: language === 'hi' ? 'AI आपातकालीन सहायक' : language === 'mai' ? 'AI सुरक्षा सहायक' : 'AI Emergency Assistant',
      subtitle: language === 'hi' ? 'दोतरफा संवाद व मार्गदर्शन' : 'Interactive 2-Way Assistance',
      badge: 'RAG Powered',
      badgeType: 'badge-info',
      desc:
        language === 'hi'
          ? 'सुरक्षा, निकासी और प्राथमिक उपचार पर सवाल पूछें। आधिकारिक एसओपी से सत्यापित उत्तर।'
          : 'Ask emergency questions and receive contextual, verified safety guidance.',
    },
    {
      id: 'voice',
      path: '/voice',
      icon: 'mic-fill',
      color: 'feature-purple',
      title: language === 'hi' ? 'वॉइस सहायता (Voice)' : language === 'mai' ? 'ध्वनि सहायता' : 'Voice Assistance',
      subtitle: language === 'hi' ? 'हाथ-मुक्त बोलकर पूछें' : 'Hands-Free Voice Studio',
      badge: 'Hindi • Maithili • English',
      badgeType: 'badge-accent',
      desc:
        language === 'hi'
          ? 'माइक दबाकर अपनी भाषा में पूछें और आधिकारिक सलाह को सीधे ऑडियो में सुनें।'
          : 'Speak naturally in your mother tongue and listen to clear spoken advice.',
    },
    {
      id: 'areas',
      path: '/areas',
      icon: 'geo-alt-fill',
      color: 'feature-amber',
      title: language === 'hi' ? 'प्रभावित क्षेत्र व मानचित्र' : language === 'mai' ? 'प्रभावित क्षेत्र व नक्शा' : 'Affected Areas & Map',
      subtitle: language === 'hi' ? 'सत्यापित भौगोलिक सीमाएं' : 'Verified Geographic Zones',
      badge: 'CAP Geospatial',
      badgeType: 'badge-warning',
      desc:
        language === 'hi'
          ? 'आधिकारिक अलर्ट के अक्षांश, देशांतर और प्रभावित जिलों की वास्तविक भौगोलिक सीमाएं देखें।'
          : 'Explore real CAP alert coordinates, polygons, and vulnerable administrative circles.',
    },
    {
      id: 'guidelines',
      path: '/guidelines',
      icon: 'book-fill',
      color: 'feature-teal',
      title: language === 'hi' ? 'सुरक्षा निर्देश (SOP)' : language === 'mai' ? 'सुरक्षा निर्देश' : 'Safety Guidelines',
      subtitle: language === 'hi' ? 'पूर्व, दौरान व बाद के कदम' : 'Before, During & After',
      badge: 'NDMA Protocols',
      badgeType: 'badge-success',
      desc:
        language === 'hi'
          ? 'बाढ़, चक्रवात, भूकंप, बिजली गिरने और लू से बचाव के आधिकारिक सरकारी सुरक्षा नियम।'
          : 'Official disaster management protocols for personal and family safety.',
    },
    {
      id: 'notifications',
      path: '/notifications',
      icon: 'bell-fill',
      color: 'feature-orange',
      title: language === 'hi' ? 'सूचना केंद्र' : language === 'mai' ? 'सूचना केंद्र' : 'Notification Centre',
      subtitle: language === 'hi' ? 'तत्काल ब्रॉडकास्ट संदेश' : 'Broadcast Feeds & Updates',
      badge: 'Live Feeds',
      badgeType: 'badge-neutral',
      desc:
        language === 'hi'
          ? 'आपदा प्रबंधन अधिकारियों द्वारा जारी किए गए नवीनतम बुलेटिन व सुरक्षा अपडेट।'
          : 'Review real-time broadcast dispatches and emergency updates.',
    },
    {
      id: 'settings',
      path: '/settings',
      icon: 'gear-fill',
      color: 'feature-cyan',
      title: language === 'hi' ? 'भाषा एवं सुगमता' : language === 'mai' ? 'भाषा व सुगमता' : 'Language & Accessibility',
      subtitle: language === 'hi' ? 'फॉन्ट, कंट्रास्ट व भाषा' : 'Font, Contrast & Voice',
      badge: 'WCAG 2.1 AA',
      badgeType: 'badge-info',
      desc:
        language === 'hi'
          ? 'हिंदी, मैथिली या अंग्रेजी का चयन करें; उच्च कंट्रास्ट व फॉन्ट आकार समायोजित करें।'
          : 'Personalize language, high contrast theme, and text-to-speech audio speed.',
    },
    {
      id: 'admin',
      path: '/admin',
      icon: 'shield-shaded',
      color: 'feature-indigo',
      title: language === 'hi' ? 'प्रशासनिक नियंत्रण' : language === 'mai' ? 'प्रशासनिक नियंत्रण' : 'Admin & Operations',
      subtitle: language === 'hi' ? 'दस्तावेज़ समीक्षा व सुरक्षा ऑडिट' : 'Review & Safety Audit',
      badge: 'Authorized Only',
      badgeType: 'badge-danger',
      desc:
        language === 'hi'
          ? 'दस्तावेज़ अनुमोदन, आपातकालीन मीट्रिक्स व सुरक्षा ऑडिट लॉग्स का प्रशासनिक निरीक्षण।'
          : 'Knowledge document approval, safety audit logs, and operational controls.',
    },
  ];

  return (
    <div className="home-page-container">
      {/* Hero Banner Section */}
      <section className="home-hero-card" aria-labelledby="home-hero-title">
        <div className="hero-content">
          <div className="hero-status-pill">
            <BootstrapIcon name="broadcast-pin" size={16} className="pulse-icon text-warning" />
            <span>
              {language === 'hi'
                ? 'आधिकारिक नागरिक आपातकालीन सहायता परत (C-DOT / NDMA पूरक)'
                : 'Official Citizen Assistance Layer (Complementing C-DOT & NDMA)'}
            </span>
          </div>

          <h1 id="home-hero-title" className="hero-title">
            {language === 'hi'
              ? 'सचेतसारथी आपातकालीन सहायता केंद्र'
              : 'SachetSaarthi Emergency Assistance Center'}
          </h1>

          <p className="hero-description">
            {language === 'hi'
              ? 'आधिकारिक आपदा चेतावनियों को समझें, सुरक्षित कदम उठाएं, और अपनी भाषा (हिंदी, मैथिली, अंग्रेजी) में दोतरफा संवाद व बोलकर त्वरित सहायता पाएं।'
              : 'Understand official disaster warnings, access verified safety protocols, and receive contextual assistance via voice or text.'}
          </p>

          {/* Quick Active Alerts Ribbon */}
          {activeAlertsCount > 0 ? (
            <div className="hero-alert-ribbon">
              <BootstrapIcon name="shield-exclamation" size={20} className="text-danger" />
              <div className="alert-ribbon-text">
                <strong>
                  {activeAlertsCount}{' '}
                  {language === 'hi' ? 'सक्रिय आपातकालीन चेतावनी जारी' : 'Active Emergency Alerts Active'}
                </strong>
                <span>
                  {alerts[0]?.headline || alerts[0]?.identifier}
                </span>
              </div>
              <button
                className="btn-ribbon-action"
                onClick={() => navigate('/alerts')}
                aria-label="View active alert details"
              >
                <span>{language === 'hi' ? 'देखें' : 'View'}</span>
                <BootstrapIcon name="arrow-right" size={16} />
              </button>
            </div>
          ) : (
            <div className="hero-alert-ribbon calm">
              <BootstrapIcon name="check-circle-fill" size={20} className="text-success" />
              <div className="alert-ribbon-text">
                <strong>{language === 'hi' ? 'वर्तमान में कोई चरम चेतावनी नहीं' : 'No Critical Alerts Active'}</strong>
                <span>{language === 'hi' ? 'क्षेत्रीय निगरानी निरंतर जारी है।' : 'Regional monitoring active.'}</span>
              </div>
              <button
                className="btn-ribbon-action secondary"
                onClick={() => navigate('/alerts')}
              >
                <span>{language === 'hi' ? 'अलर्ट कक्ष' : 'Alerts Room'}</span>
                <BootstrapIcon name="arrow-right" size={16} />
              </button>
            </div>
          )}
        </div>
      </section>

      {/* Main 8 Interactive Feature Modules */}
      <section className="home-modules-section" aria-label="Application Modules">
        <div className="section-header">
          <h2 className="section-title">
            {language === 'hi' ? 'मुख्य सहायता मॉड्यूल' : 'Core Assistance Modules'}
          </h2>
          <span className="section-subtitle">
            {language === 'hi' ? 'सीधे संबंधित मॉड्यूल पर जाने के लिए बटन दबाएं' : 'Select a module to proceed'}
          </span>
        </div>

        <div className="home-feature-grid">
          {features.map((feat) => {
            return (
              <button
                key={feat.id}
                className={`feature-card ${feat.color}`}
                onClick={() => navigate(feat.path)}
                aria-label={`${feat.title}: ${feat.subtitle}`}
              >
                <div className="card-top-row">
                  <div className="feature-icon-wrapper">
                    <BootstrapIcon name={feat.icon} size={26} />
                  </div>
                  <span className={`feature-badge ${feat.badgeType}`}>{feat.badge}</span>
                </div>

                <div className="card-body">
                  <h3 className="card-title">{feat.title}</h3>
                  <h4 className="card-subtitle">{feat.subtitle}</h4>
                  <p className="card-desc">{feat.desc}</p>
                </div>

                <div className="card-bottom-action">
                  <span>{language === 'hi' ? 'खोलें' : 'Open Module'}</span>
                  <BootstrapIcon name="arrow-right" size={15} className="action-arrow" />
                </div>
              </button>
            );
          })}
        </div>
      </section>

      {/* Emergency Helpline Direct Dial Section */}
      <section className="home-helplines-section" aria-label="Emergency Helplines">
        <div className="helpline-banner-inner">
          <div className="helpline-header">
            <BootstrapIcon name="telephone-fill" size={22} className="text-danger" />
            <div>
              <h3>{language === 'hi' ? 'राष्ट्रीय आपातकालीन हेल्पलाइन नंबर' : 'National Emergency Helplines'}</h3>
              <p>{language === 'hi' ? 'गंभीर स्थिति में किसी भी नेटवर्क से तुरंत संपर्क करें (टोल-फ्री)' : 'Direct dial without delay in life-threatening emergencies'}</p>
            </div>
          </div>

          <div className="helpline-btn-group">
            <a href="tel:112" className="helpline-direct-btn primary">
              <span className="hl-number">112</span>
              <span className="hl-desc">{language === 'hi' ? 'राष्ट्रीय आपातकाल' : 'National Helpline'}</span>
            </a>
            <a href="tel:1070" className="helpline-direct-btn">
              <span className="hl-number">1070</span>
              <span className="hl-desc">{language === 'hi' ? 'राज्य आपदा राहत' : 'State Disaster Relief'}</span>
            </a>
            <a href="tel:1078" className="helpline-direct-btn">
              <span className="hl-number">1078</span>
              <span className="hl-desc">{language === 'hi' ? 'NDMA नियंत्रण कक्ष' : 'NDMA Control'}</span>
            </a>
            <a href="tel:108" className="helpline-direct-btn">
              <span className="hl-number">108</span>
              <span className="hl-desc">{language === 'hi' ? 'एम्बुलेंस सेवा' : 'Ambulance'}</span>
            </a>
          </div>
        </div>
      </section>
    </div>
  );
};
