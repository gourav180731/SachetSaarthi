import React, { useRef, useEffect } from 'react';
import { useConversation } from '../../contexts/ConversationContext';
import { useAudioPlayer } from '../../hooks/useAudioPlayer';
import { MessageBubble } from './MessageBubble';
import { TypingIndicator } from './TypingIndicator';
import { BootstrapIcon } from '../common/BootstrapIcon';

export const ChatHistory: React.FC = () => {
  const { messages, isTyping, error, clearError } = useConversation();
  const { isPlaying, activeId, provider, playText, playBase64 } = useAudioPlayer();
  const scrollRef = useRef<HTMLDivElement | null>(null);

  useEffect(() => {
    if (scrollRef.current) {
      scrollRef.current.scrollTop = scrollRef.current.scrollHeight;
    }
  }, [messages, isTyping]);

  return (
    <section
      className="chat-history-container"
      role="log"
      aria-live="polite"
      aria-label="आपातकालीन संवाद इतिहास (Emergency Conversation Log)"
      ref={scrollRef}
    >
      <div className="messages-flow">
        {messages.map((msg) => (
          <MessageBubble
            key={msg.id}
            message={msg}
            onPlayAudio={playText}
            onPlayBase64={playBase64}
            isPlaying={isPlaying}
            isCurrentAudio={activeId === msg.id}
            provider={provider}
          />
        ))}

        {isTyping && <TypingIndicator />}

        {error && (
          <div className="chat-error-banner" role="alert">
            <BootstrapIcon name="exclamation-circle-fill" size={16} />
            <span>{error}</span>
            <button type="button" onClick={clearError} className="btn-dismiss-error" aria-label="Dismiss">
              <BootstrapIcon name="x-lg" size={12} />
            </button>
          </div>
        )}
      </div>
    </section>
  );
};
