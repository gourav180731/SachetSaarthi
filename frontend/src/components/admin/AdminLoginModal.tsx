import React, { useState } from 'react';
import { useAdminAuth } from '../../contexts/AdminAuthContext';
import { BootstrapIcon } from '../common/BootstrapIcon';

export const AdminLoginModal: React.FC = () => {
  const { isLoginModalOpen, closeLoginModal, login } = useAdminAuth();
  const [username, setUsername] = useState('admin');
  const [password, setPassword] = useState('');
  const [error, setError] = useState<string | null>(null);
  const [loading, setLoading] = useState(false);

  if (!isLoginModalOpen) return null;

  const handleSubmit = async (e: React.FormEvent) => {
    e.preventDefault();
    if (!password.trim()) return;

    setLoading(true);
    setError(null);

    const success = await login(password.trim(), username.trim());
    setLoading(false);

    if (!success) {
      setError('Invalid administrator credentials. Please check your username and admin key.');
    } else {
      setPassword('');
    }
  };

  return (
    <div
      className="modal-overlay"
      role="dialog"
      aria-modal="true"
      aria-labelledby="login-modal-title"
    >
      <div className="modal-card">
        <div className="modal-header">
          <div className="modal-icon-badge">
            <BootstrapIcon name="shield-check" size={24} className="text-amber-500" />
          </div>
          <h2 id="login-modal-title" className="modal-title">
            Operations Console Authentication
          </h2>
          <p className="modal-subtitle">
            Authorized emergency review and disaster management personnel only.
          </p>
        </div>

        {error && (
          <div className="modal-error-banner" role="alert">
            <BootstrapIcon name="exclamation-circle-fill" size={16} />
            <span>{error}</span>
          </div>
        )}

        <form onSubmit={handleSubmit} className="modal-form">
          <div className="form-group">
            <label htmlFor="admin-username-input">उपयोगकर्ता नाम (Username)</label>
            <div className="input-with-icon">
              <BootstrapIcon name="person-fill" size={16} className="input-icon" />
              <input
                id="admin-username-input"
                type="text"
                value={username}
                onChange={(e) => setUsername(e.target.value)}
                required
                autoComplete="username"
                placeholder="admin"
              />
            </div>
          </div>

          <div className="form-group">
            <label htmlFor="admin-password-input">पासवर्ड / व्यवस्थापक कुंजी (Admin Key)</label>
            <div className="input-with-icon">
              <BootstrapIcon name="lock-fill" size={16} className="input-icon" />
              <input
                id="admin-password-input"
                type="password"
                value={password}
                onChange={(e) => setPassword(e.target.value)}
                required
                autoComplete="current-password"
                placeholder="Enter admin API key..."
              />
            </div>
          </div>

          <div className="modal-actions">
            <button
              type="submit"
              disabled={loading || !password.trim()}
              className="btn-primary-login"
            >
              {loading ? 'सत्यापित हो रहा है... (Verifying...)' : '🔐 लॉग इन करें (Log In)'}
            </button>
            <button
              type="button"
              onClick={closeLoginModal}
              className="btn-cancel-modal"
            >
              रद्द करें (Cancel)
            </button>
          </div>
        </form>
      </div>
    </div>
  );
};
