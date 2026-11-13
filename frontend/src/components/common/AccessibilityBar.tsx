import React, { useState, useEffect } from 'react';
import { useAccessibility } from '../../contexts/AccessibilityContext';
import { notificationService } from '../../services/notificationService';
import { BootstrapIcon } from './BootstrapIcon';

export const AccessibilityBar: React.FC = () => {
  const {
    isHighContrast,
    toggleHighContrast,
    fontScale,
    increaseFont,
    decreaseFont,
    resetFont,
    isScreenReaderMode,
    toggleScreenReaderMode,
    language,
  } = useAccessibility();

  const [pushStatus, setPushStatus] = useState<'default' | 'granted' | 'denied' | 'unsupported'>('default');

  useEffect(() => {
    if (typeof window !== 'undefined' && 'Notification' in window) {
      setPushStatus(Notification.permission);
    } else {
      setPushStatus('unsupported');
    }
  }, []);

  const handlePushToggle = async () => {
    if (pushStatus === 'unsupported') {
      alert('Push notifications are not supported in this browser.');
      return;
    }
    if (pushStatus === 'denied') {
      alert('Notifications are blocked in browser settings. Please enable them to receive official warnings.');
      return;
    }

    try {
      const permission = await Notification.requestPermission();
      setPushStatus(permission);

      if (permission === 'granted' && 'serviceWorker' in navigator) {
        const reg = await navigator.serviceWorker.ready;
        let sub = await reg.pushManager.getSubscription();
        if (!sub) {
          sub = await reg.pushManager.subscribe({ userVisibleOnly: true });
        }

        let p256dh = 'default-p256dh';
        let auth = 'default-auth';
        if (sub.getKey) {
          const k = sub.getKey('p256dh');
          const a = sub.getKey('auth');
          if (k) p256dh = btoa(String.fromCharCode.apply(null, Array.from(new Uint8Array(k))));
          if (a) auth = btoa(String.fromCharCode.apply(null, Array.from(new Uint8Array(a))));
        }

        await notificationService.subscribe({
          endpoint: sub.endpoint,
          p256dhKey: p256dh,
          authSecret: auth,
          preferredLanguage: language,
        });
      }
    } catch (e) {
      console.warn('Push subscription failed:', e);
    }
  };

  return (
    <aside className="accessibility-toolbar" aria-label="सुलभता सेटिंग्स (Accessibility Options)">
      <a href="#main-content" className="skip-link">
        सीधे मुख्य सामग्री पर जाएं (Skip to main content)
      </a>

      <div className="a11y-buttons">
        <button
          type="button"
          onClick={toggleHighContrast}
          className={`btn-a11y ${isHighContrast ? 'active' : ''}`}
          aria-pressed={isHighContrast}
          title="उच्च कंट्रास्ट मोड (High Contrast)"
        >
          <BootstrapIcon name="palette-fill" size={14} />
          <span>कंट्रास्ट (Contrast)</span>
        </button>

        <div className="font-controls" role="group" aria-label="टेक्स्ट का आकार (Text Size)">
          <button
            type="button"
            onClick={decreaseFont}
            className="btn-a11y"
            title="फ़ॉन्ट छोटा करें (Smaller Text)"
            aria-label="Decrease font size"
          >
            A-
          </button>
          <button
            type="button"
            onClick={resetFont}
            className="btn-a11y"
            title="सामान्य आकार (Reset Text)"
            aria-label="Reset font size"
          >
            <BootstrapIcon name="type" size={14} />
            <span>{Math.round(fontScale * 100)}%</span>
          </button>
          <button
            type="button"
            onClick={increaseFont}
            className="btn-a11y"
            title="फ़ॉन्ट बड़ा करें (Larger Text)"
            aria-label="Increase font size"
          >
            A+
          </button>
        </div>

        <button
          type="button"
          onClick={toggleScreenReaderMode}
          className={`btn-a11y ${isScreenReaderMode ? 'active' : ''}`}
          aria-pressed={isScreenReaderMode}
          title="स्क्रीन रीडर मोड (Screen Reader Optimized)"
        >
          <BootstrapIcon name="volume-up-fill" size={14} />
          <span>स्क्रीन रीडर (SR Mode)</span>
        </button>

        {pushStatus !== 'unsupported' && (
          <button
            type="button"
            onClick={handlePushToggle}
            className={`btn-a11y ${pushStatus === 'granted' ? 'active' : ''}`}
            aria-pressed={pushStatus === 'granted'}
            title="आपातकालीन सूचनाएं (Push Notifications)"
          >
            <BootstrapIcon name="bell-fill" size={14} />
            <span>
              {pushStatus === 'granted'
                ? 'सूचनाएं सक्रिय (Alerts ON)'
                : 'सूचनाएं चालू करें (Enable Alerts)'}
            </span>
          </button>
        )}
      </div>
    </aside>
  );
};
