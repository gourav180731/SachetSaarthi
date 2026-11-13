import React from 'react';
import { BootstrapIcon } from '../components/common/BootstrapIcon';
import { useAccessibility, INDIAN_LANGUAGES } from '../contexts/AccessibilityContext';
import { useConversation } from '../contexts/ConversationContext';
import { useOnlineStatus } from '../hooks/useOnlineStatus';
import { useTheme, ThemeMode } from '../contexts/ThemeContext';

export const SettingsPage: React.FC = () => {
  const {
    language,
    setLanguage,
    isHighContrast,
    toggleHighContrast,
    fontScale,
    increaseFont,
    decreaseFont,
    resetFont,
  } = useAccessibility();
  const { resetConversation } = useConversation();
  const isOnline = useOnlineStatus();
  const { theme, setTheme } = useTheme();

  const themeOptions: { key: ThemeMode; label: string; desc: string; icon: React.ReactNode }[] = [
    {
      key: 'dark',
      label: language === 'hi' ? 'डार्क मोड (Dark Mode)' : 'Dark Mode',
      desc: language === 'hi' ? 'कम रोशनी हेतु ओब्सीडियन डार्क थीम' : 'Sleek obsidian theme for low-light environments',
      icon: <BootstrapIcon name="moon-stars-fill" size={20} className="text-indigo-400" />,
    },
    {
      key: 'light',
      label: language === 'hi' ? 'लाइट मोड (Light Mode)' : 'Light Mode',
      desc: language === 'hi' ? 'अरोरा सनराइज व होराइजन ग्लास थीम' : 'Clean aurora sunrise & horizon glass theme',
      icon: <BootstrapIcon name="sun-fill" size={20} className="text-amber-400" />,
    },
    {
      key: 'cyberpunk',
      label: language === 'hi' ? 'साइबरपंक (Cyberpunk)' : 'Cyberpunk',
      desc: language === 'hi' ? 'नियॉन मैजेंटा व सियान इलेक्ट्रिक थीम' : 'Vibrant neon cyan & magenta electric aesthetic',
      icon: <BootstrapIcon name="lightning-fill" size={20} className="text-pink-400" />,
    },
    {
      key: 'system',
      label: language === 'hi' ? 'सिस्टम ऑटो (System Auto)' : 'System Auto',
      desc: language === 'hi' ? 'ऑपरेटिंग सिस्टम की थीम के अनुसार' : 'Automatically match your operating system theme',
      icon: <BootstrapIcon name="laptop" size={20} className="text-sky-400" />,
    },
  ];

  return (
    <div className="page-container settings-page">
      {/* Header */}
      <header className="page-header-row">
        <div>
          <h1 className="page-title">
            {language === 'hi'
              ? 'भाषा एवं सुगमता सेटिंग्स'
              : language === 'mai'
              ? 'भाषा व सुगमता सेटिंग्स'
              : 'Language & Accessibility Settings'}
          </h1>
          <p className="page-subtitle">
            {language === 'hi'
              ? 'अपनी सुविधा के अनुसार भाषा, कंट्रास्ट और फॉन्ट आकार कस्टमाइज़ करें'
              : 'Customize language preferences, visual accessibility, and interface scaling'}
          </p>
        </div>
      </header>

      <div className="settings-cards-grid">
        {/* ChitChat Theme System Selector */}
        <section className="settings-card span-full" aria-labelledby="theme-setting-heading">
          <div className="card-header">
            <BootstrapIcon name="palette-fill" size={20} className="text-primary" />
            <h2 id="theme-setting-heading" className="card-title">
              {language === 'hi' ? 'ChitChat थीम प्रणाली (Display Theme)' : 'ChitChat Display Theme'}
            </h2>
          </div>

          <p className="card-desc">
            {language === 'hi'
              ? 'ChitChat डिजाइन प्रणाली से 3 प्रीमियम थीम में से चुनें — डार्क, लाइट (अरोरा सनराइज), या नियॉन साइबरपंक।'
              : 'Choose between ChitChat’s signature aesthetic themes — Dark (Obsidian), Light (Aurora Sunrise & Horizon Glass), or Cyberpunk (Neon Grid).'}
          </p>

          <div className="theme-cards-grid">
            {themeOptions.map((opt) => (
              <button
                key={opt.key}
                type="button"
                onClick={() => setTheme(opt.key)}
                className={`theme-card-option ${theme === opt.key ? 'active' : ''}`}
                aria-pressed={theme === opt.key}
              >
                <div className="theme-option-top">
                  <div className="theme-icon-box">{opt.icon}</div>
                  {theme === opt.key && (
                    <span className="theme-check-pill">
                      <BootstrapIcon name="check-lg" size={14} />
                    </span>
                  )}
                </div>
                <span className="theme-option-label">{opt.label}</span>
                <span className="theme-option-desc">{opt.desc}</span>
              </button>
            ))}
          </div>
        </section>

        {/* Section 1: Language Priority */}
        <section className="settings-card" aria-labelledby="lang-setting-heading">
          <div className="card-header">
            <BootstrapIcon name="globe2" size={20} className="text-info" />
            <h2 id="lang-setting-heading" className="card-title">
              {language === 'hi' ? 'प्राथमिक भाषा (Language Preference)' : 'Preferred Language'}
            </h2>
          </div>

          <p className="card-desc">
            {language === 'hi'
              ? 'सचेतसारथी की प्राथमिक भाषाएं: हिंदी (प्रथम प्राथमिकता), मैथिली (द्वितीय), अंग्रेजी (तृतीय)।'
              : 'Emergency warnings and AI advice are natively delivered in your chosen language.'}
          </p>

          <div className="lang-options-list" role="radiogroup" aria-label="Select Application Language">
            {INDIAN_LANGUAGES.map((opt) => (
              <button
                key={opt.code}
                className={`lang-option-btn ${language === opt.code ? 'selected' : ''}`}
                onClick={() => setLanguage(opt.code)}
                role="radio"
                aria-checked={language === opt.code}
              >
                <div className="option-text">
                  <span className="option-name">{opt.name} ({opt.nameEn})</span>
                  <span className="option-sub">{opt.region} • {opt.script} Script</span>
                </div>
                {language === opt.code && <BootstrapIcon name="check-circle-fill" size={20} className="text-warning check-icon" />}
              </button>
            ))}
          </div>
        </section>

        {/* Section 2: Visual Accessibility (WCAG 2.1 AA) */}
        <section className="settings-card" aria-labelledby="a11y-setting-heading">
          <div className="card-header">
            <BootstrapIcon name="eye-fill" size={20} className="text-warning" />
            <h2 id="a11y-setting-heading" className="card-title">
              {language === 'hi' ? 'दृश्य सुगमता (Visual Accessibility)' : 'Visual Accessibility (WCAG 2.1 AA)'}
            </h2>
          </div>

          <div className="setting-toggle-row">
            <div>
              <strong className="toggle-label">
                {language === 'hi' ? 'उच्च कंट्रास्ट मोड (High Contrast)' : 'High Contrast Mode'}
              </strong>
              <p className="toggle-sub">
                {language === 'hi'
                  ? 'अल्प दृष्टि व कम रोशनी में 7:1 कंट्रास्ट अनुपात सुनिश्चित करता है।'
                  : 'Enhances visibility with high-contrast borders and text for low-vision users.'}
              </p>
            </div>

            <button
              onClick={toggleHighContrast}
              className={`btn-toggle-switch ${isHighContrast ? 'active' : ''}`}
              aria-label={isHighContrast ? 'Disable high contrast mode' : 'Enable high contrast mode'}
              aria-pressed={isHighContrast}
            >
              <span className="toggle-slider" />
            </button>
          </div>

          {/* Font Scaling Section */}
          <div className="setting-font-row">
            <div>
              <strong className="toggle-label">
                {language === 'hi' ? 'फॉन्ट आकार समायोजन' : 'Text Size Scaling'}
              </strong>
              <p className="toggle-sub">
                {language === 'hi'
                  ? `वर्तमान फॉन्ट स्केल: ${Math.round(fontScale * 100)}%`
                  : `Current scale: ${Math.round(fontScale * 100)}%`}
              </p>
            </div>

            <div className="font-scaling-buttons">
              <button
                className="btn-scale-action"
                onClick={decreaseFont}
                aria-label="Decrease text size"
              >
                A-
              </button>
              <button
                className="btn-scale-action reset"
                onClick={resetFont}
                aria-label="Reset text size to standard"
              >
                Reset
              </button>
              <button
                className="btn-scale-action"
                onClick={increaseFont}
                aria-label="Increase text size"
              >
                A+
              </button>
            </div>
          </div>
        </section>

        {/* Section 3: Audio & Speech Preferences */}
        <section className="settings-card" aria-labelledby="audio-setting-heading">
          <div className="card-header">
            <BootstrapIcon name="volume-up-fill" size={20} className="text-accent" />
            <h2 id="audio-setting-heading" className="card-title">
              {language === 'hi' ? 'ऑडियो व वाक् सेटिंग्स' : 'Speech & Audio Preferences'}
            </h2>
          </div>

          <p className="card-desc">
            {language === 'hi'
              ? 'आपातकालीन सलाह को स्पष्ट सुनाने के लिए वाक् दर (TTS speed) नियंत्रित करें।'
              : 'Adjust text-to-speech voice readout speed for maximum intelligibility in emergencies.'}
          </p>

          <div className="speed-pills-row" role="radiogroup" aria-label="Speech rate">
            <span className="speed-label">{language === 'hi' ? 'वाक् गति: ' : 'Playback Speed: '}</span>
            {['0.8x', '1.0x', '1.2x'].map((spd) => (
              <button
                key={spd}
                className={`btn-filter-pill ${spd === '1.0x' ? 'active' : ''}`}
              >
                {spd}
              </button>
            ))}
          </div>
        </section>

        {/* Section 4: Privacy & Session Reset */}
        <section className="settings-card" aria-labelledby="privacy-setting-heading">
          <div className="card-header">
            <BootstrapIcon name="trash3-fill" size={20} className="text-danger" />
            <h2 id="privacy-setting-heading" className="card-title">
              {language === 'hi' ? 'गोपनीयता व सत्र नियंत्रण' : 'Privacy & Session Control'}
            </h2>
          </div>

          <p className="card-desc">
            {language === 'hi'
              ? 'सचेतसारथी गोपनीयता का पूर्ण सम्मान करता है। आपके सत्र टोकन केवल ब्राउज़र स्टोरेज में सुरक्षित रहते हैं।'
              : 'Reset your active cryptographic conversation session and clear cached dialogue turns.'}
          </p>

          <button
            className="btn-danger-outline"
            onClick={resetConversation}
            aria-label="Clear active conversation session"
          >
            <BootstrapIcon name="trash3-fill" size={16} />
            <span>{language === 'hi' ? 'सक्रिय सत्र रीसेट करें' : 'Reset Active Session'}</span>
          </button>
        </section>

        {/* Section 5: System Information & Status */}
        <section className="settings-card span-full" aria-labelledby="system-info-heading">
          <div className="card-header">
            <BootstrapIcon name="broadcast-pin" size={20} className="text-success" />
            <h2 id="system-info-heading" className="card-title">
              {language === 'hi' ? 'सिस्टम स्थिति व प्रमाणन' : 'System Information & Certification'}
            </h2>
          </div>

          <div className="system-info-grid">
            <div className="sys-item">
              <span className="label">System Application:</span>
              <span className="val">SachetSaarthi Client v1.0.0</span>
            </div>
            <div className="sys-item">
              <span className="label">Network Status:</span>
              <span className="val">{isOnline ? 'Online (Connected)' : 'Offline (Local Protocols)'}</span>
            </div>
            <div className="sys-item">
              <span className="label">Backend Compatibility:</span>
              <span className="val">Spring Boot 4.1.2 REST API</span>
            </div>
            <div className="sys-item">
              <span className="label">Official Advisory Layer:</span>
              <span className="val">C-DOT / NDMA Complementary</span>
            </div>
          </div>
        </section>
      </div>
    </div>
  );
};
