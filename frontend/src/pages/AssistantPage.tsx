import React, { useState, useEffect, useRef } from 'react';
import { useSearchParams, useNavigate } from 'react-router-dom';
import { BootstrapIcon } from '../components/common/BootstrapIcon';
import { useConversation } from '../contexts/ConversationContext';
import { useAccessibility, INDIAN_LANGUAGES, Language } from '../contexts/AccessibilityContext';
import { useActiveAlerts } from '../hooks/useActiveAlerts';
import { ChatHistory } from '../components/citizen/ChatHistory';

export const AssistantPage: React.FC = () => {
  const [searchParams] = useSearchParams();
  const navigate = useNavigate();
  const queryAlertId = searchParams.get('alertId');
  const queryTopic = searchParams.get('topic');

  const { language, setLanguage } = useAccessibility();
  const { alerts } = useActiveAlerts();
  const {
    isTyping,
    sendTextMessage,
    resetConversation,
    activeAlert,
    setActiveAlert,
    error,
    clearError,
  } = useConversation();

  const [inputQuery, setInputQuery] = useState('');
  const [attachedFile, setAttachedFile] = useState<File | null>(null);
  const [previewUrl, setPreviewUrl] = useState<string | null>(null);
  const fileInputRef = useRef<HTMLInputElement | null>(null);
  const textareaRef = useRef<HTMLTextAreaElement | null>(null);

  // Link alert from query param if provided
  useEffect(() => {
    if (queryAlertId && alerts.length > 0) {
      const found = alerts.find((a) => a.id === queryAlertId);
      if (found) {
        setActiveAlert(found);
      }
    }
  }, [queryAlertId, alerts, setActiveAlert]);

  // Handle topic suggestion pre-fill
  useEffect(() => {
    if (queryTopic) {
      setInputQuery(`${queryTopic} के दौरान क्या सावधानियां बरतनी चाहिए?`);
    }
  }, [queryTopic]);

  const handleFileChange = (e: React.ChangeEvent<HTMLInputElement>) => {
    if (e.target.files && e.target.files[0]) {
      const file = e.target.files[0];
      setAttachedFile(file);
      if (file.type.startsWith('image/')) {
        setPreviewUrl(URL.createObjectURL(file));
      } else {
        setPreviewUrl(null);
      }
    }
  };

  const removeAttachment = () => {
    if (previewUrl) {
      URL.revokeObjectURL(previewUrl);
    }
    setAttachedFile(null);
    setPreviewUrl(null);
    if (fileInputRef.current) {
      fileInputRef.current.value = '';
    }
  };

  const handleSubmit = async (e: React.FormEvent) => {
    e.preventDefault();
    if ((!inputQuery.trim() && !attachedFile) || isTyping) return;

    let fullMessage = inputQuery.trim();
    if (attachedFile) {
      fullMessage = fullMessage
        ? `[Attached: ${attachedFile.name}] ${fullMessage}`
        : `[Attached Disaster Media: ${attachedFile.name}] Please review situation guidelines.`;
    }

    setInputQuery('');
    removeAttachment();
    await sendTextMessage(fullMessage);
  };

  const handleKeyDown = (e: React.KeyboardEvent<HTMLTextAreaElement>) => {
    if (e.key === 'Enter' && !e.shiftKey) {
      e.preventDefault();
      handleSubmit(e);
    }
  };

  const quickPrompts = [
    {
      hi: 'बाढ़ में क्या सावधानी बरतें?',
      mai: 'बाढ़ि मे की सावधानी राखू?',
      en: 'What safety precautions to take during flood?',
    },
    {
      hi: 'आपातकालीन किट में क्या रखें?',
      mai: 'आपदा किट मे की राखू?',
      en: 'What items to pack in emergency survival kit?',
    },
    {
      hi: 'भूकंप के झटके महसूस होने पर क्या करें?',
      mai: 'भूकंप अएला पर की करू?',
      en: 'What to do when earthquake tremors are felt?',
    },
    {
      hi: 'आकाशीय बिजली से कैसे बचें?',
      mai: 'बिजली चमकय काल की करू?',
      en: 'How to protect against lightning strikes?',
    },
  ];

  return (
    <div className="page-container assistant-page">
      <div className="card-outer-wrapper">
        <div className="card-inner-container">
          <div className="assistant-card">
            {/* Header: Title, Status, Language Picker & Actions */}
            <div className="assistant-card-header">
              <div className="assistant-card-title-group">
                <div className="assistant-avatar-badge">
                  <img
                    src="/sachetsaarthi-icon.png"
                    alt="sachetSaarthi AI Logo"
                    className="assistant-avatar-img"
                  />
                </div>
                <div>
                  <h1 className="assistant-card-title">
                    <span className="brand-sachet">sachet</span>
                    <span className="brand-saarthi">Saarthi</span>{' '}
                    <span className="text-white/90">AI</span>
                    <span className="assistant-badge-tag">
                      {language === 'hi' ? 'आपदा सुरक्षा' : 'Emergency Safety'}
                    </span>
                  </h1>
                  <span className="assistant-card-status">
                    <span className="status-dot-pulse" />
                    {language === 'hi'
                      ? 'आधिकारिक NDMA एसओपी से सत्यापित उत्तर'
                      : 'Strictly Grounded in Official CAP Warnings & NDMA Protocols'}
                  </span>
                </div>
              </div>

              <div className="assistant-card-header-actions">
                {/* Language Selector Dropdown */}
                <div className="lang-picker-wrapper">
                  <BootstrapIcon name="globe2" size={14} className="lang-icon" />
                  <select
                    value={language}
                    onChange={(e) => setLanguage(e.target.value as Language)}
                    className="lang-select"
                    aria-label="Select conversation language"
                  >
                    <option value="hi">हिन्दी (Hindi)</option>
                    <option value="mai">मैथिली (Maithili)</option>
                    <option value="en">English</option>
                    {INDIAN_LANGUAGES.filter(
                      (l) => l.code !== 'hi' && l.code !== 'mai' && l.code !== 'en'
                    ).map((l) => (
                      <option key={l.code} value={l.code}>
                        {l.name} ({l.nameEn})
                      </option>
                    ))}
                  </select>
                </div>

                {/* Reset Session Button */}
                <button
                  onClick={resetConversation}
                  className="btn-reset-session"
                  title="Start new conversation session"
                  aria-label="Start new conversation session"
                >
                  <BootstrapIcon name="arrow-counterclockwise" size={14} />
                  <span>{language === 'hi' ? 'नया सत्र' : 'Reset'}</span>
                </button>

                {/* Close to return Home */}
                <button
                  type="button"
                  onClick={() => navigate('/')}
                  className="card-btn-close"
                  aria-label="Close assistant"
                >
                  <BootstrapIcon name="x-lg" size={15} />
                </button>
              </div>
            </div>

            {/* Linked Active Alert Context Banner */}
            {activeAlert && (
              <aside className="linked-alert-banner" aria-label="Linked Alert Context">
                <div className="linked-alert-content">
                  <BootstrapIcon name="exclamation-triangle-fill" size={17} className="text-warning" />
                  <span className="linked-text">
                    <strong>{language === 'hi' ? 'संबद्ध चेतावनी: ' : 'Linked Alert: '}</strong>
                    {activeAlert.headline || activeAlert.identifier}
                  </span>
                </div>
                <button
                  onClick={() => setActiveAlert(null)}
                  className="btn-unlink-alert"
                  title="Unlink alert"
                  aria-label="Unlink this alert"
                >
                  <BootstrapIcon name="x-lg" size={12} />
                </button>
              </aside>
            )}

            {/* Error Notification */}
            {error && (
              <div className="assistant-error-banner" role="alert">
                <BootstrapIcon name="info-circle-fill" size={16} />
                <span>{error}</span>
                <button onClick={clearError} className="btn-dismiss" aria-label="Dismiss">
                  <BootstrapIcon name="x-lg" size={12} />
                </button>
              </div>
            )}

            {/* Conversation Messages Viewport */}
            <div className="assistant-card-body">
              <ChatHistory />
            </div>

            {/* Quick Suggestion Carousel */}
            <div className="assistant-card-suggestions" aria-label="Suggested Questions">
              <span className="suggestions-label">
                <BootstrapIcon name="stars" size={14} className="text-amber-400" />
                <span>{language === 'hi' ? 'सुझाव:' : 'Suggestions:'}</span>
              </span>
              <div className="pills-scroll">
                {quickPrompts.map((p, idx) => {
                  const promptText = (p as any)[language] || p.en;
                  return (
                    <button
                      key={idx}
                      type="button"
                      className="suggestion-pill"
                      onClick={() => sendTextMessage(promptText)}
                      disabled={isTyping}
                    >
                      {promptText}
                    </button>
                  );
                })}
              </div>
            </div>

            {/* Form Composer (Modal Card Style from Uiverse / Preline) */}
            <form onSubmit={handleSubmit} className="assistant-card-composer">
              <div className="composer-relative-box">
                {/* Attached File Preview Chip */}
                {attachedFile && (
                  <div className="attachment-preview-chip">
                    {previewUrl ? (
                      <img src={previewUrl} alt="Disaster Preview" className="attachment-thumb" />
                    ) : (
                      <BootstrapIcon name="paperclip" size={15} />
                    )}
                    <span className="attachment-name">{attachedFile.name}</span>
                    <button
                      type="button"
                      onClick={removeAttachment}
                      className="attachment-btn-remove"
                      aria-label="Remove attachment"
                    >
                      <BootstrapIcon name="x-lg" size={12} />
                    </button>
                  </div>
                )}

                <textarea
                  ref={textareaRef}
                  name="content"
                  id="hs-textarea-ex-2"
                  className="composer-textarea"
                  placeholder={
                    language === 'hi'
                      ? 'सुरक्षा, आश्रय या राहत पर सवाल लिखें... (Enter दबाकर भेजें)'
                      : language === 'mai'
                      ? 'सुरक्षा अथवा राहत पर सवाल लिखू... (Enter दबाब)'
                      : 'Ask a safety, shelter, or emergency question... (Press Enter to send, Shift+Enter for new line)'
                  }
                  value={inputQuery}
                  onChange={(e) => setInputQuery(e.target.value)}
                  onKeyDown={handleKeyDown}
                  disabled={isTyping}
                  rows={3}
                  required={!attachedFile}
                />

                {/* Bottom Inside Floating Toolbar */}
                <div className="composer-toolbar">
                  <div className="composer-toolbar-left">
                    {/* Disaster Photo / Image Upload */}
                    <button
                      type="button"
                      className="composer-icon-btn"
                      title="Attach disaster photo/image"
                      onClick={() => fileInputRef.current?.click()}
                    >
                      <BootstrapIcon name="image" size={18} />
                    </button>
                    <input
                      ref={fileInputRef}
                      id="image"
                      type="file"
                      accept="image/*,.pdf,.doc,.docx"
                      onChange={handleFileChange}
                      style={{ display: 'none' }}
                    />

                    {/* Document / File Attachment */}
                    <button
                      type="button"
                      className="composer-icon-btn"
                      title="Attach checklist or report"
                      onClick={() => fileInputRef.current?.click()}
                    >
                      <BootstrapIcon name="paperclip" size={18} />
                    </button>

                    {/* Quick NDMA Safety Tag */}
                    <button
                      type="button"
                      className="composer-icon-btn"
                      title="Add official guideline request tag"
                      onClick={() =>
                        setInputQuery((prev) =>
                          prev
                            ? `${prev} [NDMA Standard]`
                            : language === 'hi'
                            ? 'NDMA मानक सुरक्षा निर्देश: '
                            : 'NDMA Standard Guidelines: '
                        )
                      }
                    >
                      <BootstrapIcon name="shield-check" size={18} />
                    </button>
                  </div>

                  <div className="composer-toolbar-right">
                    {/* Voice Studio Switch */}
                    <button
                      type="button"
                      className="composer-icon-btn btn-mic"
                      onClick={() => navigate('/voice')}
                      title="Switch to Voice Assistant Studio"
                      aria-label="Open Voice Assistant Studio"
                    >
                      <BootstrapIcon name="mic-fill" size={18} />
                    </button>

                    {/* Elevated Send Button */}
                    <button
                      type="submit"
                      className="composer-send-btn"
                      disabled={(!inputQuery.trim() && !attachedFile) || isTyping}
                      aria-label="Send message"
                    >
                      <BootstrapIcon name="send-fill" size={15} />
                    </button>
                  </div>
                </div>
              </div>
            </form>

            {/* Trust Footer */}
            <footer className="card-trust-footer">
              <BootstrapIcon name="shield-check" size={14} className="text-success" />
              <span>
                {language === 'hi'
                  ? 'सचेतसारथी कभी भी काल्पनिक जानकारी नहीं देता। उत्तर NDMA एसओपी से सत्यापित होते हैं।'
                  : 'Grounded strictly in verified NDMA protocols. No fabricated emergency data.'}
              </span>
            </footer>
          </div>
        </div>
      </div>
    </div>
  );
};
