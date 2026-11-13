import React, { useState } from 'react';
import { NavLink, Outlet, useLocation, useNavigate } from 'react-router-dom';
import { BootstrapIcon, BootstrapIconName } from '../common/BootstrapIcon';
import { useOnlineStatus } from '../../hooks/useOnlineStatus';
import { useAccessibility } from '../../contexts/AccessibilityContext';
import { useTheme } from '../../contexts/ThemeContext';
import { useActiveAlerts } from '../../hooks/useActiveAlerts';
import { AccessibilityBar } from '../common/AccessibilityBar';
import { HelplineFooter } from '../common/HelplineFooter';

export const AppLayout: React.FC = () => {
  const location = useLocation();
  const navigate = useNavigate();
  const isOnline = useOnlineStatus();
  const { language } = useAccessibility();
  const { alerts } = useActiveAlerts();
  const { toggleTheme, activeTheme } = useTheme();

  const [mobileMenuOpen, setMobileMenuOpen] = useState(false);
  const [sidebarSearch, setSidebarSearch] = useState('');
  const [sidebarTab, setSidebarTab] = useState<'all' | 'alerts' | 'assist'>('all');

  const activeAlertsCount = alerts.length;

  const navItems: {
    path: string;
    label: string;
    icon: BootstrapIconName;
    exact?: boolean;
    badge?: number | null;
    badgeClass?: string;
    category: 'all' | 'alerts' | 'assist';
  }[] = [
    {
      path: '/',
      label: language === 'hi' ? 'मुख्य पृष्ठ' : language === 'mai' ? 'मुख्य पृष्ठ' : 'Home',
      icon: 'house-door-fill',
      exact: true,
      category: 'all',
    },
    {
      path: '/alerts',
      label: language === 'hi' ? 'आपदा अलर्ट' : language === 'mai' ? 'आपदा चेतावनी' : 'Alerts',
      icon: 'exclamation-triangle-fill',
      badge: activeAlertsCount > 0 ? activeAlertsCount : null,
      badgeClass: 'badge-danger',
      category: 'alerts',
    },
    {
      path: '/assistant',
      label: language === 'hi' ? 'AI सहायक' : language === 'mai' ? 'AI सहायक' : 'AI Assistant',
      icon: 'robot',
      category: 'assist',
    },
    {
      path: '/voice',
      label: language === 'hi' ? 'वॉइस सहायता' : language === 'mai' ? 'ध्वनि सहायता' : 'Voice Assistant',
      icon: 'mic-fill',
      category: 'assist',
    },
    {
      path: '/areas',
      label: language === 'hi' ? 'प्रभावित क्षेत्र' : language === 'mai' ? 'प्रभावित क्षेत्र' : 'Affected Areas',
      icon: 'geo-alt-fill',
      category: 'alerts',
    },
    {
      path: '/shelters',
      label: language === 'hi' ? 'आश्रय स्थल एवं मार्ग' : language === 'mai' ? 'आश्रय स्थल एवं मार्ग' : 'Shelters & Routes',
      icon: 'building',
      category: 'all',
    },
    {
      path: '/track-case',
      label: language === 'hi' ? 'केस ट्रैकर' : language === 'mai' ? 'केस ट्रैकर' : 'Track Case',
      icon: 'search',
      category: 'assist',
    },
    {
      path: '/guidelines',
      label: language === 'hi' ? 'सुरक्षा निर्देश' : language === 'mai' ? 'सुरक्षा निर्देश' : 'Safety Guidelines',
      icon: 'book-fill',
      category: 'all',
    },
    {
      path: '/notifications',
      label: language === 'hi' ? 'सूचना केंद्र' : language === 'mai' ? 'सूचना केंद्र' : 'Notifications',
      icon: 'bell-fill',
      category: 'alerts',
    },
    {
      path: '/settings',
      label: language === 'hi' ? 'सेटिंग्स' : language === 'mai' ? 'सेटिंग्स' : 'Settings',
      icon: 'gear-fill',
      category: 'all',
    },
    {
      path: '/admin',
      label: language === 'hi' ? 'प्रशासन' : language === 'mai' ? 'प्रशासन' : 'Admin & Ops',
      icon: 'shield-shaded',
      category: 'all',
    },
  ];

  const filteredNavItems = navItems.filter((item) => {
    if (sidebarTab === 'alerts' && item.category !== 'alerts') return false;
    if (sidebarTab === 'assist' && item.category !== 'assist') return false;
    if (!sidebarSearch.trim()) return true;
    return item.label.toLowerCase().includes(sidebarSearch.toLowerCase());
  });

  // Breadcrumb helper
  const getBreadcrumbs = () => {
    const path = location.pathname;
    if (path === '/') return null;

    let title = '';
    if (path.startsWith('/alerts/')) {
      title = language === 'hi' ? 'अलर्ट विवरण (Alert Details)' : 'Alert Details';
    } else {
      const match = navItems.find((n) => n.path === path);
      title = match ? match.label : path.substring(1);
    }

    return (
      <div className="breadcrumb-bar" role="navigation" aria-label="Breadcrumb">
        <button
          onClick={() => navigate(-1)}
          className="btn-back"
          aria-label="Go back to previous page"
        >
          <BootstrapIcon name="arrow-left" size={15} />
          <span>{language === 'hi' ? 'वापस' : 'Back'}</span>
        </button>
        <span className="breadcrumb-separator">/</span>
        <button
          onClick={() => navigate('/')}
          className="breadcrumb-link"
          aria-label="Go to Home"
        >
          <BootstrapIcon name="house-door" size={14} />
          <span>{language === 'hi' ? 'होम' : 'Home'}</span>
        </button>
        <span className="breadcrumb-separator">/</span>
        <span className="breadcrumb-current" aria-current="page">
          {title}
        </span>
      </div>
    );
  };

  return (
    <div className="app-shell min-h-screen relative overflow-hidden">
      {/* ChitChat Ambient Lighting & Subtle Grid Mesh */}
      <div className="ambient-blob ambient-blob-1 pointer-events-none" aria-hidden="true" />
      <div className="ambient-blob ambient-blob-2 pointer-events-none" aria-hidden="true" />
      <div className="ambient-grid pointer-events-none" aria-hidden="true" />

      {/* Accessibility Toolbar */}
      <AccessibilityBar />

      {/* ChitChat Signature Floating Rounded Glass Navbar */}
      <header className="site-header chitchat-navbar" role="banner">
        <div className="brand-container">
          <button
            className="mobile-menu-toggle"
            onClick={() => setMobileMenuOpen(!mobileMenuOpen)}
            aria-label={mobileMenuOpen ? 'Close Menu' : 'Open Menu'}
            aria-expanded={mobileMenuOpen}
          >
            <BootstrapIcon name={mobileMenuOpen ? 'x-lg' : 'list'} size={19} />
          </button>

          <NavLink to="/" className="brand-logo" aria-label="sachetSaarthi Home">
            <div className="brand-avatar">
              <img
                src="/sachetsaarthi-icon.png"
                alt="sachetSaarthi Logo"
                className="brand-avatar-img"
              />
            </div>
            <div className="brand-titles">
              <span className="brand-name chitchat-title-glow">
                <span className="brand-sachet">sachet</span>
                <span className="brand-saarthi">Saarthi</span>
              </span>
              <span className="brand-subtitle">
                <span>सचेतसारथी</span>
              </span>
            </div>
          </NavLink>
        </div>

        {/* Desktop Navigation Links */}
        <nav className="desktop-navbar-nav" aria-label="Main Navigation">
          <NavLink
            to="/"
            end
            className={({ isActive }) => `chitchat-nav-tab ${isActive ? 'active' : ''}`}
          >
            <span>{language === 'hi' ? 'होम' : 'Home'}</span>
          </NavLink>
          <NavLink
            to="/alerts"
            className={({ isActive }) => `chitchat-nav-tab ${isActive ? 'active' : ''}`}
          >
            <span>{language === 'hi' ? 'अलर्ट' : 'Alerts'}</span>
            {activeAlertsCount > 0 && <span className="chitchat-nav-dot" />}
          </NavLink>
          <NavLink
            to="/assistant"
            className={({ isActive }) => `chitchat-nav-tab ${isActive ? 'active' : ''}`}
          >
            <span>{language === 'hi' ? 'AI सहायक' : 'AI Assistant'}</span>
          </NavLink>
          <NavLink
            to="/voice"
            className={({ isActive }) => `chitchat-nav-tab ${isActive ? 'active' : ''}`}
          >
            <span>{language === 'hi' ? 'वॉइस' : 'Voice Studio'}</span>
          </NavLink>
          <NavLink
            to="/guidelines"
            className={({ isActive }) => `chitchat-nav-tab ${isActive ? 'active' : ''}`}
          >
            <span>{language === 'hi' ? 'सुरक्षा निर्देश' : 'Guidelines'}</span>
          </NavLink>
        </nav>

        <div className="header-actions">
          {/* Live Connectivity Badge */}
          <div
            className={`badge ${isOnline ? 'badge-online' : 'badge-offline'}`}
            role="status"
            aria-live="polite"
          >
            {isOnline ? (
              <>
                <BootstrapIcon name="wifi" size={13} />
                <span>{language === 'hi' ? 'लाइव' : 'Online'}</span>
              </>
            ) : (
              <>
                <BootstrapIcon name="wifi-off" size={13} />
                <span>{language === 'hi' ? 'ऑफ़लाइन' : 'Offline'}</span>
              </>
            )}
          </div>

          {/* ChitChat Theme Switcher */}
          <button
            type="button"
            onClick={toggleTheme}
            className="btn-theme-toggle"
            title={`Active Theme: ${activeTheme}. Click to cycle themes.`}
            aria-label={`Toggle theme (current: ${activeTheme})`}
          >
            {activeTheme === 'dark' ? (
              <>
                <BootstrapIcon name="moon-stars-fill" size={14} />
                <span className="theme-name">Dark</span>
              </>
            ) : activeTheme === 'light' ? (
              <>
                <BootstrapIcon name="sun-fill" size={14} />
                <span className="theme-name">Light</span>
              </>
            ) : (
              <>
                <BootstrapIcon name="lightning-fill" size={14} />
                <span className="theme-name">Cyber</span>
              </>
            )}
          </button>

          {/* Quick 112 Emergency Call Pill */}
          <a
            href="tel:112"
            className="btn-emergency-pill"
            aria-label="Call National Emergency 112 directly"
          >
            <BootstrapIcon name="telephone-fill" size={13} />
            <span className="emergency-num">112</span>
            <span className="emergency-label">{language === 'hi' ? 'आपातकाल' : 'Emergency'}</span>
          </a>
        </div>
      </header>

      {/* Controlled Demonstration Watermark Banner */}
      <div
        className="demo-environment-banner"
        role="alert"
        style={{
          backgroundColor: '#fff3cd',
          borderBottom: '1px solid #ffeeba',
          color: '#856404',
          padding: '6px 16px',
          textAlign: 'center',
          fontSize: '0.82rem',
          fontWeight: '600',
          letterSpacing: '0.02em',
          display: 'flex',
          alignItems: 'center',
          justifyContent: 'center',
          gap: '8px',
          zIndex: 40,
          position: 'relative'
        }}
      >
        <span style={{ backgroundColor: '#856404', color: '#fff', padding: '1px 6px', borderRadius: '4px', fontSize: '0.72rem', fontWeight: 'bold' }}>DEMO</span>
        <span>DEMONSTRATION DATA — NOT LIVE GOVERNMENT OR FIELD INFORMATION</span>
        <span style={{ opacity: 0.8, fontSize: '0.75rem', fontWeight: 'normal' }}>• C-DOT Technical Review Environment</span>
      </div>

      {/* ChitChat Signature Framed Dashboard Glass Frame */}
      <div className="chitchat-frame-wrapper">
        <div className="chitchat-dashboard-frame">
          {/* ChitChat Sidebar */}
          <aside
            className={`app-sidebar ${mobileMenuOpen ? 'mobile-open' : ''}`}
            role="navigation"
            aria-label="Main Navigation"
          >
            {/* Sidebar Search Bar */}
            <div className="sidebar-search-container">
              <div className="sidebar-search-box">
                <BootstrapIcon name="search" size={14} className="sidebar-search-icon" />
                <input
                  type="text"
                  placeholder={language === 'hi' ? 'सुविधाएं खोजें...' : 'Search features...'}
                  value={sidebarSearch}
                  onChange={(e) => setSidebarSearch(e.target.value)}
                  className="sidebar-search-input"
                  aria-label="Search navigation items"
                />
              </div>

              {/* Mode Filter Pills */}
              <div className="sidebar-pill-tabs" role="tablist" aria-label="Sidebar Category">
                <button
                  type="button"
                  className={`sidebar-tab-btn ${sidebarTab === 'all' ? 'active' : ''}`}
                  onClick={() => setSidebarTab('all')}
                  role="tab"
                  aria-selected={sidebarTab === 'all'}
                >
                  {language === 'hi' ? 'सभी' : 'All'}
                </button>
                <button
                  type="button"
                  className={`sidebar-tab-btn ${sidebarTab === 'alerts' ? 'active' : ''}`}
                  onClick={() => setSidebarTab('alerts')}
                  role="tab"
                  aria-selected={sidebarTab === 'alerts'}
                >
                  {language === 'hi' ? 'अलर्ट' : 'Alerts'}
                </button>
                <button
                  type="button"
                  className={`sidebar-tab-btn ${sidebarTab === 'assist' ? 'active' : ''}`}
                  onClick={() => setSidebarTab('assist')}
                  role="tab"
                  aria-selected={sidebarTab === 'assist'}
                >
                  {language === 'hi' ? 'सहायक' : 'AI & Voice'}
                </button>
              </div>
            </div>

            {/* Nav list */}
            <nav className="sidebar-nav-list">
              {filteredNavItems.map((item) => {
                return (
                  <NavLink
                    key={item.path}
                    to={item.path}
                    end={item.exact}
                    className={({ isActive }) =>
                      `sidebar-nav-item ${isActive ? 'active' : ''}`
                    }
                    onClick={() => setMobileMenuOpen(false)}
                  >
                    <BootstrapIcon name={item.icon} size={17} className="nav-icon" />
                    <span className="nav-label">{item.label}</span>
                    {item.badge !== null && item.badge !== undefined && (
                      <span className={`nav-badge ${item.badgeClass || ''}`}>
                        {item.badge}
                      </span>
                    )}
                  </NavLink>
                );
              })}
            </nav>

            <div className="sidebar-footer-box">
              <div className="sidebar-badge-info">
                <BootstrapIcon name="shield-check" size={13} className="text-indigo-400 mr-1" />
                <span className="text-muted">C-DOT / NDMA Verified</span>
              </div>
              <p className="sidebar-disclaimer">
                {language === 'hi'
                  ? 'आधिकारिक आपदा चेतावनी सहायक'
                  : 'Official Emergency Assistance'}
              </p>
            </div>
          </aside>

          {/* Backdrop for mobile drawer */}
          {mobileMenuOpen && (
            <div
              className="sidebar-backdrop"
              onClick={() => setMobileMenuOpen(false)}
              aria-hidden="true"
            />
          )}

          {/* Main Content Area */}
          <main className="app-content-area" id="main-content" role="main">
            {getBreadcrumbs()}
            <div className="content-container">
              <Outlet />
            </div>
          </main>
        </div>
      </div>

      {/* ChitChat Mobile Bottom Nav with Glowing FAB */}
      <nav className="mobile-bottom-nav" role="navigation" aria-label="Mobile Quick Nav">
        <NavLink
          to="/"
          end
          className={({ isActive }) => `mobile-nav-item ${isActive ? 'active' : ''}`}
        >
          <BootstrapIcon name="house-door-fill" size={19} />
          <span>{language === 'hi' ? 'होम' : 'Home'}</span>
        </NavLink>

        <NavLink
          to="/alerts"
          className={({ isActive }) => `mobile-nav-item ${isActive ? 'active' : ''}`}
        >
          <div className="mobile-icon-wrapper">
            <BootstrapIcon name="exclamation-triangle-fill" size={19} />
            {activeAlertsCount > 0 && (
              <span className="mobile-nav-dot" aria-label={`${activeAlertsCount} active alerts`} />
            )}
          </div>
          <span>{language === 'hi' ? 'अलर्ट' : 'Alerts'}</span>
        </NavLink>

        {/* Center Glowing Action FAB */}
        <NavLink
          to="/voice"
          className="mobile-center-fab"
          aria-label="Open Emergency Voice Studio"
        >
          <BootstrapIcon name="mic-fill" size={22} className="text-white" />
        </NavLink>

        <NavLink
          to="/assistant"
          className={({ isActive }) => `mobile-nav-item ${isActive ? 'active' : ''}`}
        >
          <BootstrapIcon name="robot" size={19} />
          <span>{language === 'hi' ? 'AI सहायक' : 'Assistant'}</span>
        </NavLink>

        <NavLink
          to="/settings"
          className={({ isActive }) => `mobile-nav-item ${isActive ? 'active' : ''}`}
        >
          <BootstrapIcon name="gear-fill" size={19} />
          <span>{language === 'hi' ? 'सेटिंग्स' : 'Settings'}</span>
        </NavLink>
      </nav>

      <HelplineFooter />
    </div>
  );
};
