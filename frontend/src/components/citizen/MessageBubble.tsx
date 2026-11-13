import React, { useState } from 'react';
import { ChatMessage } from '../../types/conversation';
import { useAccessibility } from '../../contexts/AccessibilityContext';
import { BootstrapIcon } from '../common/BootstrapIcon';

interface MessageBubbleProps {
  message: ChatMessage;
  onPlayAudio: (id: string, text: string, lang: string) => void;
  onPlayBase64?: (id: string, base64: string) => void;
  isPlaying: boolean;
  isCurrentAudio: boolean;
  provider: 'Sachet TTS' | 'Browser Voice' | null;
}

export const MessageBubble: React.FC<MessageBubbleProps> = ({
  message,
  onPlayAudio,
  onPlayBase64,
  isPlaying,
  isCurrentAudio,
  provider,
}) => {
  const { language } = useAccessibility();
  const [showSources, setShowSources] = useState(false);
  const isUser = message.role === 'user';

  const handleSpeak = () => {
    if (message.audioBase64 && onPlayBase64) {
      onPlayBase64(message.id, message.audioBase64);
    } else {
      onPlayAudio(message.id, message.content, language);
    }
  };

  return (
    <article
      className={`message-bubble-wrapper ${isUser ? 'user-wrapper' : 'assistant-wrapper'}`}
      aria-label={`${isUser ? 'नागरिक का सवाल' : 'सचेतसारथी का उत्तर'}`}
    >
      <div className="message-avatar" aria-hidden="true">
        {isUser ? <BootstrapIcon name="person-fill" size={17} /> : <BootstrapIcon name="robot" size={17} />}
      </div>

      <div className={`message-bubble ${isUser ? 'bubble-user' : 'bubble-assistant'}`}>
        <div className="message-header">
          <span className="sender-name">
            {isUser ? 'आप (You)' : 'सचेतसारथी (SachetSaarthi)'}
          </span>
          {!isUser && message.mode === 'OFFLINE_KB' && (
            <span className="inline-flex items-center gap-1 px-2 py-0.5 rounded text-xs font-semibold bg-amber-500/20 text-amber-300 border border-amber-500/40">
              <span className="w-1.5 h-1.5 rounded-full bg-amber-400 animate-pulse"></span>
              ऑफ़लाइन ज्ञानकोष (NDMA Offline KB)
            </span>
          )}
          <time className="message-time">
            {new Date(message.timestamp).toLocaleTimeString([], { hour: '2-digit', minute: '2-digit' })}
          </time>
        </div>

        {message.disclosure && (
          <div className="my-2 p-2.5 rounded-lg bg-amber-950/40 border border-amber-600/50 text-amber-200 text-xs flex items-start gap-2">
            <BootstrapIcon name="exclamation-circle-fill" size={15} className="mt-0.5 shrink-0 text-amber-400" />
            <div>
              <p className="font-semibold text-amber-300">आपातकालीन ऑफ़लाइन सूचना (Offline Disclosure):</p>
              <p className="mt-0.5">{message.disclosure}</p>
            </div>
          </div>
        )}

        <div className="message-body">
          <p className="whitespace-pre-line">{message.content}</p>
        </div>

        {message.steps && message.steps.length > 0 && (
          <div className="my-2.5 p-3 rounded-lg bg-slate-900/60 border border-slate-700/60 text-xs text-slate-200">
            <p className="font-semibold text-sky-400 mb-1.5 flex items-center gap-1.5">
              <span>तत्काल कार्य कदम (Immediate Action Steps):</span>
            </p>
            <ol className="list-decimal list-inside space-y-1">
              {message.steps.map((step, idx) => (
                <li key={idx} className="text-slate-300 leading-relaxed">{step}</li>
              ))}
            </ol>
          </div>
        )}

        {message.escalation && message.escalation.contact && (
          <div className="my-2 flex items-center gap-2">
            <a
              href={`tel:${message.escalation.contact}`}
              className="inline-flex items-center gap-1.5 px-3 py-1.5 rounded-md bg-red-600/80 hover:bg-red-600 text-white font-bold text-xs shadow transition-colors"
            >
              <span>🚨 डायल करें: {message.escalation.contact} ({message.escalation.authority || 'Emergency Helpline'})</span>
            </a>
          </div>
        )}

        {!isUser && (
          <div className="message-actions">
            <button
              type="button"
              onClick={handleSpeak}
              className={`btn-action-speech ${isCurrentAudio && isPlaying ? 'playing' : ''}`}
              aria-label={isCurrentAudio && isPlaying ? 'ऑडियो रोकें (Stop audio)' : 'सुनें (Listen to response)'}
            >
              {isCurrentAudio && isPlaying ? (
                <>
                  <BootstrapIcon name="volume-mute-fill" size={14} />
                  <span>रुकें (Stop)</span>
                  {provider && <span className="provider-pill">{provider}</span>}
                </>
              ) : (
                <>
                  <BootstrapIcon name="volume-up-fill" size={14} />
                  <span>सुनें (Listen)</span>
                </>
              )}
            </button>

            {message.sources && message.sources.length > 0 && (
              <button
                type="button"
                onClick={() => setShowSources((prev) => !prev)}
                className="btn-action-sources"
                aria-expanded={showSources}
              >
                <BootstrapIcon name="book-fill" size={13} />
                <span>स्रोत ({message.sources.length})</span>
                <BootstrapIcon name={showSources ? 'chevron-up' : 'chevron-down'} size={12} />
              </button>
            )}
          </div>
        )}

        {showSources && message.sources && message.sources.length > 0 && (
          <div className="sources-panel" role="region" aria-label="सत्यापित सूचना स्रोत">
            <span className="sources-title">सत्यापित सूचना स्रोत (Approved Knowledge Sources):</span>
            <ul className="sources-list">
              {message.sources.map((src, i) => (
                <li key={i} className="source-item">
                  <strong>{src.documentTitle || 'आधिकारिक आपदा प्रबंधन एसओपी'}</strong>
                  {src.sourceOrganization && (
                    <span className="source-org"> — {src.sourceOrganization}</span>
                  )}
                  {src.sectionOrClause && (
                    <span className="source-clause"> ({src.sectionOrClause})</span>
                  )}
                </li>
              ))}
            </ul>
          </div>
        )}

        {message.limitations && message.limitations.length > 0 && (
          <div className="limitations-badge" role="note">
            <BootstrapIcon name="exclamation-circle" size={12} />
            <span>
              {message.limitations.join(' • ')}
            </span>
          </div>
        )}
      </div>
    </article>
  );
};
