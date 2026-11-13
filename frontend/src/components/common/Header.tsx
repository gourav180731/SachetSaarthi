import React from 'react';
import { Link, useLocation } from 'react-router-dom';
import { useAccessibility, Language } from '../../contexts/AccessibilityContext';
import { useOnlineStatus } from '../../hooks/useOnlineStatus';
import { BootstrapIcon } from './BootstrapIcon';

export const Header: React.FC = () => {
  const { language, setLanguage } = useAccessibility();
  const isOnline = useOnlineStatus();
  const location = useLocation();
  const isAdmin = location.pathname.startsWith('/admin');

  return (
    <header role="banner" className="site-header">
      <div className="brand-container">
        <Link to="/" className="brand-logo" aria-label="sachetSaarthi Home">
          <div className="brand-avatar" aria-hidden="true">
            <img
              src="/sachetsaarthi-icon.png"
              alt="sachetSaarthi Logo"
              className="brand-avatar-img"
            />
          </div>
          <div className="brand-titles">
            <h1 className="brand-name">
              <span className="brand-sachet">sachet</span>
              <span className="brand-saarthi">Saarthi</span>
            </h1>
            <span className="brand-subtitle">
              {isAdmin
                ? 'सचेतसारथी • Operations & Knowledge Console'
                : 'सचेतसारथी • Emergency Assistance Layer'}
            </span>
          </div>
        </Link>
      </div>

      <div className="header-actions">
        <span
          className={`badge ${isOnline ? 'badge-online' : 'badge-offline'}`}
          role="status"
          aria-live="polite"
        >
          <span className="status-dot"></span>
          {isOnline ? 'ऑनलाइन (Online)' : 'ऑफलाइन (Offline)'}
        </span>

        {!isAdmin ? (
          <Link to="/admin" className="btn-nav" title="प्रशासनिक कंसोल (Admin Console)">
            <BootstrapIcon name="shield-check" size={16} />
            <span>Admin</span>
          </Link>
        ) : (
          <Link to="/" className="btn-nav" title="नागरिक सहायता (Citizen PWA)">
            <BootstrapIcon name="broadcast-pin" size={16} />
            <span>Citizen App</span>
          </Link>
        )}

        <div className="language-selector">
          <label htmlFor="language-select" className="sr-only">
            भाषा चुनें (Select Language)
          </label>
          <select
            id="language-select"
            value={language}
            onChange={(e) => setLanguage(e.target.value as Language)}
            className="select-lang"
            aria-label="भाषा चुनें (Select Language)"
          >
            <option value="hi">हिंदी (Hindi)</option>
            <option value="en">English</option>
            <option value="mai">मैथिली (Maithili - Experimental)</option>
          </select>
        </div>
      </div>
    </header>
  );
};
