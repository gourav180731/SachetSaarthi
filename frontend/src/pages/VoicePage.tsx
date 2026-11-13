import React, { useState, useEffect, useRef, useCallback } from 'react';
import { useNavigate } from 'react-router-dom';
import { BootstrapIcon } from '../components/common/BootstrapIcon';
import { useVoiceRecorder } from '../hooks/useVoiceRecorder';
import { useAudioPlayer } from '../hooks/useAudioPlayer';
import { useConversation } from '../contexts/ConversationContext';
import { useAccessibility, INDIAN_LANGUAGES, Language } from '../contexts/AccessibilityContext';
import { VoiceWebSocketClient, VoiceState, VoiceEventHandlers } from '../services/voiceWebSocket';
import { AudioWaveform } from '../components/voice/AudioWaveform';
import { TranscriptCorrectionModal } from '../components/voice/TranscriptCorrectionModal';
import { Loader } from '../components/voice/Loader';

export const VoicePage: React.FC = () => {
  const navigate = useNavigate();
  const { language, setLanguage } = useAccessibility();
  const { conversationId, sessionToken, sendVoiceMessage, sendTextMessage, isTyping, messages } =
    useConversation();
  const {
    isRecording,
    recordingDuration,
    startRecording,
    stopRecording,
    error: recorderError,
  } = useVoiceRecorder();
  const { isPlaying, playText, playBase64, queueChunk, clearQueue, stop } = useAudioPlayer();

  // Voice Gateway WebSocket & state management
  const [voiceState, setVoiceState] = useState<VoiceState>('IDLE');
  const [gatewayConnected, setGatewayConnected] = useState<boolean>(false);
  const [currentTurnSeq, setCurrentTurnSeq] = useState<number>(0);
  const [liveTranscript, setLiveTranscript] = useState<string>('');
  const [confidence, setConfidence] = useState<number>(0.85);
  const [reviewBeforeSubmit, setReviewBeforeSubmit] = useState<boolean>(false);
  const [isCorrectionModalOpen, setIsCorrectionModalOpen] = useState<boolean>(false);
  const [voiceTurnError, setVoiceTurnError] = useState<string | null>(null);

  // Fallback text input
  const [showFallbackInput, setShowFallbackInput] = useState<boolean>(false);
  const [fallbackQuestion, setFallbackQuestion] = useState<string>('');
  const [isSubmittingFallback, setIsSubmittingFallback] = useState<boolean>(false);

  const wsClientRef = useRef<VoiceWebSocketClient | null>(null);
  const maxDuration = 30;

  // Latest assistant response message
  const latestAssistantMsg = [...messages].reverse().find((m) => m.role === 'assistant');

  const handlersRef = useRef<VoiceEventHandlers>({
    onStateChange: (state: VoiceState) => {
      setVoiceState(state);
      if (state !== 'SERVICE_UNAVAILABLE' && state !== 'NETWORK_DEGRADED') {
        setGatewayConnected(true);
        setVoiceTurnError(null);
      }
    },
  });

  // Keep handlers up-to-date without triggering reconnect
  useEffect(() => {
    handlersRef.current = {
      onStateChange: (state: VoiceState) => {
        setVoiceState(state);
        if (state !== 'SERVICE_UNAVAILABLE' && state !== 'NETWORK_DEGRADED') {
          setGatewayConnected(true);
          setVoiceTurnError(null);
        }
      },
      onSpeechStarted: () => {
        setVoiceState('SPEECH_DETECTED');
      },
      onSpeechStopped: () => {
        setVoiceState('PROCESSING_AUDIO');
      },
      onTranscriptionPartial: (text: string) => {
        setLiveTranscript(text);
      },
      onTranscriptionFinal: (text: string, _lang: string, conf: number) => {
        setLiveTranscript(text);
        setConfidence(conf);
        if (reviewBeforeSubmit) {
          setIsCorrectionModalOpen(true);
        }
      },
      onResponseStarted: (seq: number) => {
        setCurrentTurnSeq(seq);
        clearQueue();
      },
      onResponseText: (_answer: string) => {
        setLiveTranscript('');
      },
      onAudioChunk: (chunkBase64: string, seq: number) => {
        queueChunk(chunkBase64, seq);
      },
      onResponseCompleted: () => {
        setVoiceState('WAITING_FOR_FOLLOWUP');
      },
      onInterrupted: () => {
        clearQueue();
        stop();
        setVoiceState('INTERRUPTED');
      },
      onError: (errMsg: string) => {
        setVoiceTurnError(errMsg);
      },
    };
    if (wsClientRef.current) {
      wsClientRef.current.updateHandlers(handlersRef.current);
    }
  });

  // Initialize Voice Gateway WebSocket ONLY when conversation or language genuinely changes
  useEffect(() => {
    if (!conversationId || !sessionToken) return;

    const proxyHandlers: VoiceEventHandlers = {
      onStateChange: (s: VoiceState) => handlersRef.current.onStateChange(s),
      onSpeechStarted: () => handlersRef.current.onSpeechStarted?.(),
      onSpeechStopped: () => handlersRef.current.onSpeechStopped?.(),
      onTranscriptionPartial: (t: string) => handlersRef.current.onTranscriptionPartial?.(t),
      onTranscriptionFinal: (t: string, l: string, c: number) => handlersRef.current.onTranscriptionFinal?.(t, l, c),
      onResponseStarted: (seq: number) => handlersRef.current.onResponseStarted?.(seq),
      onResponseText: (a: string, l: string, g: string, s: any[], lim: string[]) =>
        handlersRef.current.onResponseText?.(a, l, g, s, lim),
      onAudioChunk: (c: string, seq: number, idx: number) =>
        handlersRef.current.onAudioChunk?.(c, seq, idx),
      onResponseCompleted: (seq: number) => handlersRef.current.onResponseCompleted?.(seq),
      onInterrupted: (seq: number) => handlersRef.current.onInterrupted?.(seq),
      onError: (err: string) => handlersRef.current.onError?.(err),
    };

    const client = new VoiceWebSocketClient(proxyHandlers);
    client.connect(conversationId, sessionToken, language);
    wsClientRef.current = client;

    return () => {
      client.disconnect();
      wsClientRef.current = null;
    };
  }, [conversationId, sessionToken, language]);

  // Handle Barge-in / Interruption
  const handleBargeIn = useCallback(() => {
    // 1. Invalidate and clear audio playback
    clearQueue();
    stop();

    // 2. Notify Python Voice Gateway of turn cancellation
    if (wsClientRef.current && wsClientRef.current.isOpen()) {
      wsClientRef.current.interrupt();
    }

    setVoiceState('INTERRUPTED');

    // 3. Auto-start recording for fresh citizen turn
    setTimeout(() => {
      startRecording();
    }, 150);
  }, [clearQueue, stop, startRecording]);

  // Mic Toggle Action
  const handleMicClick = async () => {
    setVoiceTurnError(null);

    // If assistant is currently speaking, clicking mic interrupts it immediately
    if (isPlaying || voiceState === 'SPEAKING') {
      handleBargeIn();
      return;
    }

    if (isRecording) {
      setVoiceState('PROCESSING_AUDIO');
      const recResult = await stopRecording();
      if (recResult && recResult.blob && recResult.blob.size > 0) {
        try {
          if (reviewBeforeSubmit) {
            // Convert to base64 and transcribe for review
            const reader = new FileReader();
            reader.onloadend = () => {
              const base64Data = (reader.result as string).split(',')[1];
              if (wsClientRef.current && wsClientRef.current.isOpen()) {
                wsClientRef.current.submitTurn(undefined, base64Data);
              }
            };
            reader.readAsDataURL(recResult.blob);
          } else {
            // Direct submission to Spring Boot + Voice Gateway
            const base64Audio = await sendVoiceMessage(recResult.blob, recResult.ext || 'webm');
            if (base64Audio) {
              playBase64(`voice-turn-${Date.now()}`, base64Audio);
            } else if (latestAssistantMsg?.content) {
              playText('voice-turn-latest', latestAssistantMsg.content, language);
            }
          }
        } catch {
          setVoiceTurnError(
            language === 'hi'
              ? 'ऑडियो प्रोसेसिंग में त्रुटि हुई। कृपया दोबारा बोलें।'
              : 'Voice processing failed. Please try again.'
          );
        }
      }
    } else {
      if (isPlaying) {
        clearQueue();
        stop();
      }
      setVoiceState('LISTENING');
      await startRecording();
    }
  };

  // Confirm transcript correction modal
  const handleConfirmTranscript = async (correctedText: string) => {
    setIsCorrectionModalOpen(false);
    if (!correctedText.trim()) return;

    setVoiceState('PROCESSING_QUESTION');
    try {
      await sendTextMessage(correctedText);
      setLiveTranscript('');
    } catch {
      setVoiceTurnError(
        language === 'hi'
          ? 'सुरक्षा निर्देश प्राप्त करने में त्रुटि हुई।'
          : 'Failed to retrieve safety guidance.'
      );
    }
  };

  // Fallback text submit
  const handleFallbackSubmit = async (e: React.FormEvent) => {
    e.preventDefault();
    if (!fallbackQuestion.trim() || isSubmittingFallback) return;

    setIsSubmittingFallback(true);
    setVoiceTurnError(null);
    try {
      await sendTextMessage(fallbackQuestion.trim());
      setFallbackQuestion('');
      setShowFallbackInput(false);
      // Automatically speak the response
      if (latestAssistantMsg?.content) {
        playText('voice-turn-latest', latestAssistantMsg.content, language);
      }
    } catch {
      setVoiceTurnError(
        language === 'hi'
          ? 'प्रश्न भेजने में विफल। कृपया पुनः प्रयास करें।'
          : 'Failed to submit question. Please try again.'
      );
    } finally {
      setIsSubmittingFallback(false);
    }
  };

  const formatSeconds = (sec: number) => {
    const s = sec % 60;
    return `00:${s < 10 ? '0' : ''}${s}`;
  };

  // Conversational state badge text
  const getStateBadge = () => {
    switch (voiceState) {
      case 'LISTENING':
        return {
          text: language === 'hi' ? 'माइक सक्रिय है — बोलिए' : 'Listening... Speak now',
          cls: 'listening',
        };
      case 'SPEECH_DETECTED':
        return {
          text: language === 'hi' ? 'ध्वनि पहचानी गई' : 'Speech Detected',
          cls: 'listening',
        };
      case 'PROCESSING_AUDIO':
      case 'TRANSCRIBING':
        return {
          text: language === 'hi' ? 'आवाज विश्लेषण (ASR)...' : 'Analyzing Speech (ASR)...',
          cls: 'processing',
        };
      case 'PROCESSING_QUESTION':
      case 'VALIDATING_RESPONSE':
        return {
          text: language === 'hi' ? 'आधिकारिक सुरक्षा सत्यापन...' : 'Validating NDMA Guidance...',
          cls: 'processing',
        };
      case 'SPEAKING':
      case 'GENERATING_SPEECH':
        return {
          text: language === 'hi' ? 'सुरक्षा निर्देश बोले जा रहे हैं' : 'Speaking Guidance...',
          cls: 'speaking',
        };
      case 'INTERRUPTED':
        return {
          text: language === 'hi' ? 'वार्तालाप रोका गया (हस्तक्षेप)' : 'Interrupted (Barge-in)',
          cls: 'interrupted',
        };
      case 'WAITING_FOR_FOLLOWUP':
        return {
          text: language === 'hi' ? 'फॉलो-अप प्रश्न पूछें' : 'Ready for Follow-up Question',
          cls: 'listening',
        };
      case 'NETWORK_DEGRADED':
      case 'SERVICE_UNAVAILABLE':
        return {
          text: language === 'hi' ? 'ऑफलाइन/स्थानीय मोड सक्रिय' : 'Local Fallback Mode Active',
          cls: 'interrupted',
        };
      default:
        return {
          text: language === 'hi' ? 'बोलने हेतु माइक दबाएं' : 'Touch Mic to Speak',
          cls: '',
        };
    }
  };

  const badgeInfo = getStateBadge();

  return (
    <div className="page-container voice-page">
      {/* Studio Header */}
      <header className="voice-studio-header">
        <div>
          <h1 className="studio-title">
            {language === 'hi'
              ? 'आवाज से सहायता प्राप्त करें (Voice Assistant)'
              : language === 'mai'
              ? 'ध्वनि सँ सहायता पाबू (Voice Studio)'
              : 'Emergency Voice Assistance Studio'}
          </h1>
          <p className="studio-subtitle">
            {language === 'hi'
              ? 'माइक दबाकर किसी भी आपदा पर प्रश्न पूछें। आधिकारिक एनडीएमए सुरक्षा निर्देश बोलकर सुनाए जाएंगे।'
              : 'Speak naturally in your regional language. Receive verified NDMA emergency instructions spoken back.'}
          </p>
        </div>

        {/* Gateway Connection & Mode Pill */}
        <div className="voice-controls-bar">
          <span
            className={`voice-gateway-status ${gatewayConnected ? 'connected' : ''}`}
            title="Real-Time Voice Gateway Connection Status"
          >
            <span className="status-dot" />
            {gatewayConnected
              ? 'Real-Time Voice Gateway Active'
              : 'Direct Spring Boot Connected'}
          </span>

          {currentTurnSeq > 0 && (
            <span className="voice-gateway-status">
              Turn #{currentTurnSeq}
            </span>
          )}

          <label className="checkbox-label" style={{ fontSize: '0.82rem', cursor: 'pointer' }}>
            <input
              type="checkbox"
              checked={reviewBeforeSubmit}
              onChange={(e) => setReviewBeforeSubmit(e.target.checked)}
            />
            <span style={{ marginLeft: 6 }}>
              {language === 'hi' ? 'भेजने से पहले समीक्षा करें' : 'Review transcript before sending'}
            </span>
          </label>
        </div>

        {/* Multilingual Selector: Top 3 Primary + Dropdown for 22 Regional Languages */}
        <div className="voice-lang-tabs" role="tablist" aria-label="Select Voice Language">
          <button
            role="tab"
            aria-selected={language === 'hi'}
            className={`btn-lang-tab ${language === 'hi' ? 'active' : ''}`}
            onClick={() => setLanguage('hi')}
          >
            हिन्दी (Hindi)
          </button>
          <button
            role="tab"
            aria-selected={language === 'mai'}
            className={`btn-lang-tab ${language === 'mai' ? 'active' : ''}`}
            onClick={() => setLanguage('mai')}
          >
            मैथिली (Maithili)
          </button>
          <button
            role="tab"
            aria-selected={language === 'en'}
            className={`btn-lang-tab ${language === 'en' ? 'active' : ''}`}
            onClick={() => setLanguage('en')}
          >
            English
          </button>

          <select
            className="voice-regional-select"
            value={language}
            onChange={(e) => setLanguage(e.target.value as Language)}
            aria-label="Select regional language"
          >
            <option value="" disabled>
              अन्य भारतीय भाषाएं (More Languages)...
            </option>
            {INDIAN_LANGUAGES.map((lang) => (
              <option key={lang.code} value={lang.code}>
                {lang.name} ({lang.nameEn}) — {lang.region}
              </option>
            ))}
          </select>
        </div>
      </header>

      {/* Main Interactive Mic Stage */}
      <div className="voice-interactive-stage">
        {/* Real-time Dynamic Audio Waveform Canvas */}
        <AudioWaveform
          isRecording={isRecording}
          isPlaying={isPlaying}
          state={voiceState}
          barCount={24}
        />

        {/* Glowing Orb Voice Stage */}
        <div className="mic-wrapper" style={{ width: 200, height: 200 }}>
          <Loader
            text={
              isRecording
                ? (language === 'hi' ? 'सुन रहे हैं' : 'Listening')
                : isPlaying
                ? (language === 'hi' ? 'बोल रहे हैं' : 'Speaking')
                : isTyping
                ? (language === 'hi' ? 'सोच रहे हैं' : 'Thinking')
                : language === 'hi'
                ? 'बोलें'
                : 'Speak'
            }
            onClick={handleMicClick}
            disabled={isTyping}
            ariaLabel={
              isRecording
                ? 'Stop recording voice question'
                : isPlaying
                ? 'Interrupt speech and speak'
                : 'Start recording voice question'
            }
          />
        </div>

        {/* ChitChat Signature Call Window Glass Controls Dock */}
        <div className="cw-dock" role="toolbar" aria-label="Voice Controls Dock">
          <button
            type="button"
            className={`cw-ctrl-btn ${isRecording ? 'recording' : ''}`}
            onClick={handleMicClick}
            disabled={isTyping}
            title={isRecording ? 'Stop speaking' : 'Touch to speak'}
            aria-label={isRecording ? 'Stop speaking' : 'Touch to speak'}
          >
            <BootstrapIcon
              name="mic-fill"
              size={22}
              className={isRecording ? 'text-white' : 'text-indigo-400'}
            />
          </button>

          {isPlaying && (
            <button
              type="button"
              className="cw-ctrl-btn"
              onClick={handleBargeIn}
              title="Barge-in / Interrupt speech"
              aria-label="Interrupt assistant speech and speak"
            >
              <BootstrapIcon name="volume-mute-fill" size={20} className="text-red-400" />
            </button>
          )}

          <button
            type="button"
            className="cw-ctrl-btn"
            onClick={() => setShowFallbackInput((prev) => !prev)}
            title="Type question instead of speaking"
            aria-label="Type question"
          >
            <BootstrapIcon name="chat-square-text-fill" size={19} className="text-white/80" />
          </button>

          <a
            href="tel:112"
            className="cw-ctrl-btn"
            title="Call National Emergency 112"
            aria-label="Call 112"
          >
            <BootstrapIcon name="telephone-fill" size={19} className="text-red-400" />
          </a>
        </div>

        {/* Tactile Barge-in Button when assistant is playing */}
        {isPlaying && (
          <button
            className="btn-barge-in"
            onClick={handleBargeIn}
            aria-label="Interrupt assistant speech and speak"
          >
            <BootstrapIcon name="volume-mute-fill" size={18} />
            <span>
              {language === 'hi'
                ? 'रोकें और नया प्रश्न बोलें (Barge-in)'
                : 'Interrupt & Ask Question'}
            </span>
          </button>
        )}

        {/* State Badge and Timer */}
        <div className="voice-stage-status">
          <div className={`voice-state-badge ${badgeInfo.cls}`}>
            <span>{badgeInfo.text}</span>
            {isRecording && (
              <div className="timer-badge">
                <BootstrapIcon name="clock-history" size={13} />
                <span>
                  {formatSeconds(recordingDuration)} / {formatSeconds(maxDuration)}
                </span>
              </div>
            )}
          </div>
        </div>

        {/* Live Partial / Final Transcript Preview Bar */}
        {liveTranscript && (
          <div className="transcript-preview-bar">
            <div className="transcript-title-row">
              <span>{language === 'hi' ? 'पहचानी गई आवाज:' : 'Recognized Speech:'}</span>
              <button
                className="btn-edit-transcript"
                onClick={() => setIsCorrectionModalOpen(true)}
              >
                <BootstrapIcon name="sliders" size={13} />
                <span>{language === 'hi' ? 'सुधारें (Edit)' : 'Edit'}</span>
              </button>
            </div>
            <p className="transcript-text">{liveTranscript}</p>
          </div>
        )}

        {/* Error notification */}
        {(recorderError || voiceTurnError) && (
          <div className="voice-error-card" role="alert">
            <BootstrapIcon name="exclamation-circle-fill" size={15} className="text-rose-400" />
            <span>{recorderError || voiceTurnError}</span>
            <button
              type="button"
              onClick={() => setVoiceTurnError(null)}
              className="btn-dismiss-voice-error"
              aria-label="Dismiss notification"
            >
              <BootstrapIcon name="x-lg" size={11} />
            </button>
          </div>
        )}
      </div>

      {/* Transcript Correction Dialog */}
      <TranscriptCorrectionModal
        isOpen={isCorrectionModalOpen}
        transcript={liveTranscript}
        detectedLanguage={language}
        confidence={confidence}
        onConfirm={handleConfirmTranscript}
        onRerecord={() => {
          setIsCorrectionModalOpen(false);
          startRecording();
        }}
        onCancel={() => setIsCorrectionModalOpen(false)}
      />

      {/* Spoken Response Inspection Card */}
      {latestAssistantMsg && (
        <section className="voice-response-card" aria-labelledby="voice-response-heading">
          <div className="response-card-header">
            <div className="header-meta">
              <BootstrapIcon name="robot" size={20} className="text-info" />
              <h2 id="voice-response-heading" className="response-card-title">
                {language === 'hi' ? 'आधिकारिक उत्तर (Spoken Advice)' : 'Official Voice Response'}
              </h2>
            </div>

            <button
              onClick={() => {
                if (isPlaying) {
                  stop();
                } else if (latestAssistantMsg?.content) {
                  playText('voice-turn-latest', latestAssistantMsg.content, language);
                }
              }}
              className={`btn-play-toggle ${isPlaying ? 'playing' : ''}`}
              aria-label={isPlaying ? 'Stop audio playback' : 'Play audio response'}
            >
              <BootstrapIcon name={isPlaying ? 'pause-fill' : 'play-fill'} size={18} />
              <span>
                {isPlaying
                  ? language === 'hi'
                    ? 'रोकें'
                    : 'Stop'
                  : language === 'hi'
                  ? 'पुनः सुनें'
                  : 'Listen'}
              </span>
            </button>
          </div>

          <div className="response-card-body">
            <p className="response-transcript-text">{latestAssistantMsg.content}</p>

            {latestAssistantMsg.sources && latestAssistantMsg.sources.length > 0 && (
              <div className="response-provenance-box">
                <BootstrapIcon name="shield-check" size={14} className="text-success" />
                <span>
                  <strong>{language === 'hi' ? 'स्रोत: ' : 'Source: '}</strong>
                  {latestAssistantMsg.sources[0]?.documentTitle || 'NDMA Emergency Standard'}
                </span>
              </div>
            )}
          </div>

          <div className="response-card-footer">
            <button className="btn-switch-text" onClick={() => navigate('/assistant')}>
              <BootstrapIcon name="chat-dots-fill" size={14} className="mr-1" />
              <span>{language === 'hi' ? 'टेक्स्ट चैट पर जाएं' : 'Continue in Text Chat'}</span>
            </button>
          </div>
        </section>
      )}

      {/* Mic Unavailable Fallback: Inline Text Question Drawer */}
      <div className="voice-fallback-drawer">
        <button
          className="btn btn-secondary btn-sm"
          onClick={() => setShowFallbackInput((prev) => !prev)}
        >
          <BootstrapIcon name="chat-square-text" size={15} />
          <span>
            {language === 'hi'
              ? 'माइक नहीं चल रहा? टेक्स्ट से पूछें'
              : 'Mic unavailable? Type question'}
          </span>
        </button>

        {showFallbackInput && (
          <form className="voice-fallback-form" onSubmit={handleFallbackSubmit}>
            <input
              type="text"
              className="voice-fallback-input"
              value={fallbackQuestion}
              onChange={(e) => setFallbackQuestion(e.target.value)}
              placeholder={
                language === 'hi'
                  ? 'आपातकालीन प्रश्न यहाँ लिखें...'
                  : 'Type your emergency question here...'
              }
              disabled={isSubmittingFallback}
            />
            <button
              type="submit"
              className="btn btn-primary"
              disabled={isSubmittingFallback || !fallbackQuestion.trim()}
            >
              <BootstrapIcon name="send-fill" size={14} />
              <span>{isSubmittingFallback ? '...' : language === 'hi' ? 'पूछें' : 'Ask'}</span>
            </button>
          </form>
        )}
      </div>

      {/* Emergency Helpline Bar */}
      <footer className="emergency-hotlines-bar" aria-label="Official Emergency Helplines">
        <a href="tel:112" className="hotline-item">
          <BootstrapIcon name="telephone-fill" size={15} />
          <span>112 (राष्ट्रीय आपातकालीन / Police, Fire, Ambulance)</span>
        </a>
        <a href="tel:1070" className="hotline-item">
          <BootstrapIcon name="telephone-fill" size={15} />
          <span>1070 (NDMA राष्ट्रीय आपदा नियंत्रण)</span>
        </a>
        <a href="tel:1077" className="hotline-item">
          <BootstrapIcon name="telephone-fill" size={15} />
          <span>1077 (SDMA जिला आपदा नियंत्रण)</span>
        </a>
      </footer>
    </div>
  );
};
