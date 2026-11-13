import React, { createContext, useContext, useState, useEffect, useCallback } from 'react';
import { conversationService } from '../services/conversationService';
import { voiceService } from '../services/voiceService';
import { ChatMessage } from '../types/conversation';
import { AlertResponse } from '../types/alert';
import { useAccessibility } from './AccessibilityContext';

interface ConversationContextType {
  conversationId: string | null;
  sessionToken: string | null;
  messages: ChatMessage[];
  isTyping: boolean;
  activeAlert: AlertResponse | null;
  setActiveAlert: (alert: AlertResponse | null) => void;
  sendTextMessage: (text: string) => Promise<void>;
  sendVoiceMessage: (audioBlob: Blob, fileExt: string) => Promise<string | null>;
  resetConversation: () => Promise<void>;
  error: string | null;
  clearError: () => void;
}

const ConversationContext = createContext<ConversationContextType | undefined>(undefined);

export const ConversationProvider: React.FC<{ children: React.ReactNode }> = ({ children }) => {
  const { language } = useAccessibility();
  const [conversationId, setConversationId] = useState<string | null>(() => {
    return sessionStorage.getItem('ss_conv_id');
  });
  const [sessionToken, setSessionToken] = useState<string | null>(() => {
    return sessionStorage.getItem('ss_conv_token');
  });
  const [activeAlert, setActiveAlert] = useState<AlertResponse | null>(null);
  const [messages, setMessages] = useState<ChatMessage[]>([]);
  const [isTyping, setIsTyping] = useState<boolean>(false);
  const [error, setError] = useState<string | null>(null);

  const getWelcomeMessage = useCallback(() => {
    if (language === 'hi') {
      return 'नमस्ते। मैं सचेतसारथी हूँ — आपका आधिकारिक आपातकालीन सहायता सहायक। बाढ़, आंधी, बिजली या अन्य आपदाओं से संबंधित सुरक्षा निर्देश जानने के लिए सवाल पूछें।';
    } else if (language === 'mai') {
      return 'प्रणाम। हम सचेतसारथी छी — अहाँक आधिकारिक आपदा सुरक्षा सहायक। बाढ़ि, आंधी वा कोनो आपातकालीन स्थिति पर प्रश्न पूछू।';
    }
    return 'Welcome. I am SachetSaarthi, your official emergency assistance assistant. Please ask any question regarding active disaster warnings, flood, fire, or earthquake safety.';
  }, [language]);

  const initOrResumeSession = useCallback(async () => {
    try {
      let activeId = conversationId;
      let activeTok = sessionToken;

      if (activeId && activeTok) {
        // Attempt loading history
        try {
          const hist = await conversationService.getHistory(activeId, activeTok);
          if (hist && Array.isArray(hist.messages) && hist.messages.length > 0) {
            const loaded = hist.messages.map((m: any, idx: number) => ({
              id: m.id || `msg-${idx}`,
              role: m.role ? m.role.toLowerCase() : 'assistant',
              content: m.content || m.answer || '',
              timestamp: m.timestamp || new Date().toISOString(),
              sources: m.sources || [],
              limitations: m.limitations || [],
            }));
            setMessages(loaded);
            return;
          }
        } catch {
          // Token expired or invalid, reset
          sessionStorage.removeItem('ss_conv_id');
          sessionStorage.removeItem('ss_conv_token');
          setConversationId(null);
          setSessionToken(null);
          activeId = null;
          activeTok = null;
        }
      }

      // Start fresh session with alertId if present
      const res = await conversationService.startSession(activeAlert?.id, language);
      setConversationId(res.conversationId);
      setSessionToken(res.ownershipToken);
      sessionStorage.setItem('ss_conv_id', res.conversationId);
      sessionStorage.setItem('ss_conv_token', res.ownershipToken);

      setMessages([
        {
          id: `welcome-${Date.now()}`,
          role: 'assistant',
          content: getWelcomeMessage(),
          timestamp: new Date().toISOString(),
        },
      ]);
    } catch (err: any) {
      console.warn('Could not initialize conversation session:', err);
      setMessages([
        {
          id: `fallback-${Date.now()}`,
          role: 'assistant',
          content: getWelcomeMessage(),
          timestamp: new Date().toISOString(),
        },
      ]);
    }
  }, [conversationId, sessionToken, activeAlert?.id, language, getWelcomeMessage]);

  useEffect(() => {
    initOrResumeSession();
  }, [activeAlert?.id]);

  const sendTextMessage = async (text: string) => {
    if (!text.trim()) return;

    const userMsg: ChatMessage = {
      id: `user-${Date.now()}`,
      role: 'user',
      content: text.trim(),
      timestamp: new Date().toISOString(),
    };

    setMessages((prev) => [...prev, userMsg]);
    setIsTyping(true);
    setError(null);

    try {
      let currentId = conversationId;
      let currentTok = sessionToken;

      if (!currentId || !currentTok) {
        const init = await conversationService.startSession(activeAlert?.id, language);
        currentId = init.conversationId;
        currentTok = init.ownershipToken;
        setConversationId(currentId);
        setSessionToken(currentTok);
        sessionStorage.setItem('ss_conv_id', currentId);
        sessionStorage.setItem('ss_conv_token', currentTok);
      }

      let turn;
      try {
        turn = await conversationService.sendMessage(currentId, currentTok, text, language);
      } catch (sendErr: any) {
        // Auto-heal on stale session (e.g. backend restarted or session 404/401/403)
        if (sendErr?.status === 404 || sendErr?.status === 401 || sendErr?.status === 403) {
          sessionStorage.removeItem('ss_conv_id');
          sessionStorage.removeItem('ss_conv_token');
          const fresh = await conversationService.startSession(activeAlert?.id, language);
          currentId = fresh.conversationId;
          currentTok = fresh.ownershipToken;
          setConversationId(currentId);
          setSessionToken(currentTok);
          sessionStorage.setItem('ss_conv_id', currentId);
          sessionStorage.setItem('ss_conv_token', currentTok);
          turn = await conversationService.sendMessage(currentId, currentTok, text, language);
        } else {
          throw sendErr;
        }
      }

      setIsTyping(false);

      const assistantMsg: ChatMessage = {
        id: `asst-${Date.now()}`,
        role: 'assistant',
        content: turn.answer,
        timestamp: turn.timestamp || new Date().toISOString(),
        sources: turn.sources,
        limitations: turn.limitations,
        mode: turn.mode,
        confidence: turn.confidence,
        liveDataAvailable: turn.liveDataAvailable,
        disclosure: turn.disclosure,
        steps: turn.steps,
        escalation: turn.escalation,
        knowledgeVersion: turn.knowledgeVersion,
        reviewedAt: turn.reviewedAt,
      };

      setMessages((prev) => [...prev, assistantMsg]);
    } catch (err: any) {
      setIsTyping(false);
      if (err.status === 401 || err.status === 403 || err.status === 404) {
        sessionStorage.removeItem('ss_conv_id');
        sessionStorage.removeItem('ss_conv_token');
        setConversationId(null);
        setSessionToken(null);
        setError('सत्र समाप्त हो गया था। कृपया अपना प्रश्न पुनः पूछें। (Session expired, please retry)');
      } else {
        setError('सेवा अस्थायी रूप से अनुपलब्ध है। आपात स्थिति में तुरंत 112 डायल करें। (Service unavailable, call 112)');
      }
    }
  };

  const sendVoiceMessage = async (audioBlob: Blob, fileExt: string): Promise<string | null> => {
    const userVoiceMsg: ChatMessage = {
      id: `user-voice-${Date.now()}`,
      role: 'user',
      content: '🎙️ [ऑडियो प्रश्न भेजा जा रहा है... (Voice question sent)]',
      timestamp: new Date().toISOString(),
    };

    setMessages((prev) => [...prev, userVoiceMsg]);
    setIsTyping(true);
    setError(null);

    try {
      let currentId = conversationId;
      let currentTok = sessionToken;

      if (!currentId || !currentTok) {
        const init = await conversationService.startSession(activeAlert?.id, language);
        currentId = init.conversationId;
        currentTok = init.ownershipToken;
        setConversationId(currentId);
        setSessionToken(currentTok);
        sessionStorage.setItem('ss_conv_id', currentId);
        sessionStorage.setItem('ss_conv_token', currentTok);
      }

      let turn;
      try {
        turn = await voiceService.sendVoiceTurn(
          currentId,
          currentTok,
          audioBlob,
          `query.${fileExt}`,
          language
        );
      } catch (voiceErr: any) {
        if (voiceErr?.status === 404 || voiceErr?.status === 401 || voiceErr?.status === 403) {
          sessionStorage.removeItem('ss_conv_id');
          sessionStorage.removeItem('ss_conv_token');
          const fresh = await conversationService.startSession(activeAlert?.id, language);
          currentId = fresh.conversationId;
          currentTok = fresh.ownershipToken;
          setConversationId(currentId);
          setSessionToken(currentTok);
          sessionStorage.setItem('ss_conv_id', currentId);
          sessionStorage.setItem('ss_conv_token', currentTok);
          turn = await voiceService.sendVoiceTurn(
            currentId,
            currentTok,
            audioBlob,
            `query.${fileExt}`,
            language
          );
        } else {
          throw voiceErr;
        }
      }

      setIsTyping(false);

      // Update user message with transcribed text if available
      if (turn.transcription) {
        setMessages((prev) =>
          prev.map((m) =>
            m.id === userVoiceMsg.id
              ? { ...m, content: `🎙️ "${turn.transcription}"` }
              : m
          )
        );
      }

      const assistantMsg: ChatMessage = {
        id: `asst-voice-${Date.now()}`,
        role: 'assistant',
        content: turn.textResponse,
        timestamp: new Date().toISOString(),
        sources: turn.sources as any,
        limitations: turn.limitations,
        audioBase64: turn.audioBase64,
      };

      setMessages((prev) => [...prev, assistantMsg]);
      return turn.audioBase64 || null;
    } catch (err: any) {
      setIsTyping(false);
      setError('वॉइस प्रोसेसिंग में त्रुटि हुई। कृपया टेक्स्ट का उपयोग करें अथवा 112 डायल करें।');
      return null;
    }
  };

  const resetConversation = async () => {
    if (conversationId && sessionToken) {
      try {
        await conversationService.closeSession(conversationId, sessionToken);
      } catch {}
    }
    sessionStorage.removeItem('ss_conv_id');
    sessionStorage.removeItem('ss_conv_token');
    setConversationId(null);
    setSessionToken(null);
    setMessages([
      {
        id: `welcome-${Date.now()}`,
        role: 'assistant',
        content: getWelcomeMessage(),
        timestamp: new Date().toISOString(),
      },
    ]);
  };

  return (
    <ConversationContext.Provider
      value={{
        conversationId,
        sessionToken,
        messages,
        isTyping,
        activeAlert,
        setActiveAlert,
        sendTextMessage,
        sendVoiceMessage,
        resetConversation,
        error,
        clearError: () => setError(null),
      }}
    >
      {children}
    </ConversationContext.Provider>
  );
};

export const useConversation = (): ConversationContextType => {
  const context = useContext(ConversationContext);
  if (!context) {
    throw new Error('useConversation must be used within a ConversationProvider');
  }
  return context;
};
