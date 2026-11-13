import React, { useEffect, useState } from 'react';
import { BootstrapIcon } from '../components/common/BootstrapIcon';
import { notificationService } from '../services/notificationService';
import { useAccessibility } from '../contexts/AccessibilityContext';
import { CitizenNotification } from '../types/notification';

export const NotificationsPage: React.FC = () => {
  const { language } = useAccessibility();
  const [notifications, setNotifications] = useState<CitizenNotification[]>([]);
  const [loading, setLoading] = useState<boolean>(true);
  const [error, setError] = useState<string | null>(null);
  const [filterChannel, setFilterChannel] = useState<string>('ALL');
  const [selectedNotification, setSelectedNotification] = useState<CitizenNotification | null>(null);
  const [readIds, setReadIds] = useState<Set<string>>(new Set());

  const fetchNotifications = async () => {
    try {
      setLoading(true);
      setError(null);
      const res = await notificationService.getActiveNotifications(language);
      setNotifications(res || []);
    } catch {
      setError(
        language === 'hi'
          ? 'सूचनाएं प्राप्त करने में असमर्थ।'
          : 'Unable to retrieve broadcast notifications.'
      );
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    fetchNotifications();
  }, [language]);

  const handleMarkRead = (id: string) => {
    setReadIds((prev) => new Set(prev).add(id));
  };

  const getPriorityBadgeClass = (priority?: string) => {
    switch ((priority || '').toUpperCase()) {
      case 'URGENT_LIFE_SAFETY':
        return 'badge-danger';
      case 'HIGH_PRIORITY':
        return 'badge-warning';
      default:
        return 'badge-info';
    }
  };

  const filtered = notifications.filter((n) => {
    if (filterChannel === 'ALL') return true;
    return (n.category || n.type || '').toUpperCase() === filterChannel;
  });

  return (
    <div className="page-container notifications-page">
      {/* Header */}
      <header className="page-header-row">
        <div>
          <h1 className="page-title">
            {language === 'hi'
              ? 'आपातकालीन सूचना केंद्र (Notifications)'
              : language === 'mai'
              ? 'आपदा सूचना केंद्र'
              : 'Emergency Notification Centre'}
          </h1>
          <p className="page-subtitle">
            {language === 'hi'
              ? 'आधिकारिक आपदा प्राधिकरणों द्वारा प्रेषित तत्काल बुलेटिन व चेतावनी संदेश'
              : 'Official emergency broadcast dispatches and warning advisories'}
          </p>
        </div>

        <button
          onClick={fetchNotifications}
          className="btn-refresh"
          disabled={loading}
          aria-label="Refresh notification feed"
        >
          <BootstrapIcon name="arrow-repeat" size={15} className={loading ? 'spin-icon' : ''} />
          <span>{language === 'hi' ? 'ताज़ा करें' : 'Refresh'}</span>
        </button>
      </header>

      {/* Channel Filters */}
      <div className="notification-controls-bar">
        <div className="filter-pill-group" role="radiogroup" aria-label="Filter Channel">
          {['ALL', 'ALERT_BROADCAST', 'WEATHER_BULLETIN', 'SYSTEM_ADVISORY'].map((ch) => (
            <button
              key={ch}
              className={`btn-filter-pill ${filterChannel === ch ? 'active' : ''}`}
              onClick={() => setFilterChannel(ch)}
            >
              {ch === 'ALL'
                ? language === 'hi'
                  ? 'सभी सूचनाएं'
                  : 'All Feeds'
                : ch.replace('_', ' ')}
            </button>
          ))}
        </div>
      </div>

      {/* Content Feed */}
      {loading ? (
        <div className="loading-card">
          <BootstrapIcon name="clock-history" size={32} className="spin-icon text-warning" />
          <p>{language === 'hi' ? 'सूचनाएं लोड हो रही हैं...' : 'Loading notifications...'}</p>
        </div>
      ) : error ? (
        <div className="error-card">
          <BootstrapIcon name="exclamation-triangle-fill" size={32} className="text-danger" />
          <p>{error}</p>
          <button onClick={fetchNotifications} className="btn-retry">
            {language === 'hi' ? 'पुनः प्रयास करें' : 'Retry'}
          </button>
        </div>
      ) : filtered.length === 0 ? (
        <div className="empty-alerts-card">
          <BootstrapIcon name="check-circle-fill" size={48} className="text-success" />
          <h3>{language === 'hi' ? 'कोई नई सूचना नहीं' : 'No Notifications'}</h3>
          <p>
            {language === 'hi'
              ? 'आपके क्षेत्र के लिए वर्तमान में कोई नया ब्रॉडकास्ट संदेश नहीं है।'
              : 'No official broadcast messages have been dispatched for your feed.'}
          </p>
        </div>
      ) : (
        <div className="notifications-list">
          {filtered.map((n) => {
            const isRead = readIds.has(n.notificationId);
            return (
              <article
                key={n.notificationId}
                className={`notification-item-card ${isRead ? 'read' : 'unread'}`}
                onClick={() => {
                  setSelectedNotification(n);
                  handleMarkRead(n.notificationId);
                }}
              >
                <div className="notif-card-header">
                  <div className="notif-badges">
                    {!isRead && <span className="unread-dot" aria-label="Unread" />}
                    <span className={`badge ${getPriorityBadgeClass(n.priority)}`}>
                      {n.priority?.replace('_', ' ') || 'NORMAL'}
                    </span>
                    <span className="notif-channel-tag">{n.category || n.type}</span>
                  </div>

                  <div className="notif-time">
                    <BootstrapIcon name="clock-history" size={13} />
                    <span>
                      {n.publishedAt
                        ? new Date(n.publishedAt).toLocaleTimeString([], { hour: '2-digit', minute: '2-digit' })
                        : 'Recent'}
                    </span>
                  </div>
                </div>

                <h2 className="notif-title">{n.title}</h2>
                <p className="notif-snippet">{n.body}</p>

                <div className="notif-footer-actions">
                  <span className="click-to-read">
                    {language === 'hi' ? 'पूर्ण विवरण देखें →' : 'View full details →'}
                  </span>
                  {!isRead && (
                    <button
                      className="btn-mark-read"
                      onClick={(e) => {
                        e.stopPropagation();
                        handleMarkRead(n.notificationId);
                      }}
                    >
                      <BootstrapIcon name="envelope-open-fill" size={13} />
                      <span>{language === 'hi' ? 'पढ़ा हुआ चिन्हित करें' : 'Mark as read'}</span>
                    </button>
                  )}
                </div>
              </article>
            );
          })}
        </div>
      )}

      {/* Notification Detail Dialog Modal */}
      {selectedNotification && (
        <div className="modal-backdrop" onClick={() => setSelectedNotification(null)}>
          <div
            className="modal-container notification-modal"
            onClick={(e) => e.stopPropagation()}
            role="dialog"
            aria-modal="true"
            aria-labelledby="modal-notif-title"
          >
            <div className="modal-header">
              <div className="modal-badges">
                <span className={`badge ${getPriorityBadgeClass(selectedNotification.priority)}`}>
                  {selectedNotification.priority}
                </span>
                <span className="badge badge-neutral">{selectedNotification.category || selectedNotification.type}</span>
              </div>
              <button
                className="btn-close-modal"
                onClick={() => setSelectedNotification(null)}
                aria-label="Close notification"
              >
                <BootstrapIcon name="x-lg" size={15} />
              </button>
            </div>

            <h2 id="modal-notif-title" className="modal-title">
              {selectedNotification.title}
            </h2>

            <div className="modal-body">
              <p className="notif-full-message">{selectedNotification.body}</p>

              <div className="notif-specs-box">
                <div className="spec-row">
                  <span className="label">Timestamp:</span>
                  <span className="val">
                    {selectedNotification.publishedAt
                      ? new Date(selectedNotification.publishedAt).toLocaleString()
                      : 'Recent'}
                  </span>
                </div>
                {selectedNotification.alertId && (
                  <div className="spec-row">
                    <span className="label">Linked Alert ID:</span>
                    <span className="val mono">{selectedNotification.alertId}</span>
                  </div>
                )}
              </div>
            </div>

            <div className="modal-footer">
              <button
                className="btn-primary"
                onClick={() => setSelectedNotification(null)}
              >
                <span>{language === 'hi' ? 'बंद करें' : 'Close'}</span>
              </button>
            </div>
          </div>
        </div>
      )}
    </div>
  );
};
