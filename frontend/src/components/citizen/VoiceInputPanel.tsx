import React, { useState } from 'react';
import { useConversation } from '../../contexts/ConversationContext';
import { useAccessibility } from '../../contexts/AccessibilityContext';
import { useVoiceRecorder } from '../../hooks/useVoiceRecorder';
import { BootstrapIcon } from '../common/BootstrapIcon';

export const VoiceInputPanel: React.FC = () => {
  const { language } = useAccessibility();
  const { sendTextMessage, sendVoiceMessage, isTyping } = useConversation();
  const { isRecording, recordingDuration, error: recorderError, startRecording, stopRecording } = useVoiceRecorder();
  const [inputText, setInputText] = useState('');

  const getPlaceholder = () => {
    if (language === 'hi') {
      return 'अपना प्रश्न यहाँ लिखें (उदा. बाढ़ में कहाँ शरण लें?)...';
    } else if (language === 'mai') {
      return 'अपन प्रश्न एतय लिखू (उदा. बाढ़ि में कतय शरण ली?)...';
    }
    return 'Type your emergency question here (e.g. What should I do during a flood?)...';
  };

  const handleTextSubmit = async (e: React.FormEvent) => {
    e.preventDefault();
    if (!inputText.trim() || isTyping) return;
    const text = inputText;
    setInputText('');
    await sendTextMessage(text);
  };

  const handleMicClick = async () => {
    if (isRecording) {
      const result = await stopRecording();
      if (result && result.blob) {
        await sendVoiceMessage(result.blob, result.ext);
      }
    } else {
      await startRecording();
    }
  };

  return (
    <div className="input-panel-container">
      {recorderError && (
        <div className="recorder-error" role="alert">
          {recorderError}
        </div>
      )}

      <div className="voice-controls-row">
        <button
          type="button"
          onClick={handleMicClick}
          disabled={isTyping}
          className={`btn-mic-record ${isRecording ? 'recording' : ''}`}
          aria-label={
            isRecording
              ? 'रिकॉर्डिंग रोकें (Stop voice recording)'
              : 'आपातकालीन सवाल बोलने के लिए माइक दबाएं (Press to record question)'
          }
          title={isRecording ? 'रिकॉर्डिंग रोकें' : 'माइक दबाकर बोलें'}
        >
          {isRecording ? (
            <BootstrapIcon name="square-fill" size={24} className="text-white" />
          ) : (
            <BootstrapIcon name="mic-fill" size={26} className="text-white" />
          )}
        </button>

        <div className="mic-feedback" aria-live="polite">
          {isRecording ? (
            <span className="mic-listening-text">
              🔴 रिकॉर्ड हो रहा है... ({recordingDuration}s / 30s)
            </span>
          ) : (
            <span className="mic-hint-text">
              {language === 'hi'
                ? 'बोलने के लिए माइक दबाएं (Press mic to speak)'
                : language === 'mai'
                ? 'बाजय लेल माइक दबाउ (Press mic to speak)'
                : 'Click mic to speak your emergency question'}
            </span>
          )}
        </div>
      </div>

      <form onSubmit={handleTextSubmit} className="text-input-form">
        <label htmlFor="text-question-input" className="sr-only">
          आपातकालीन प्रश्न लिखें (Type question)
        </label>
        <input
          id="text-question-input"
          type="text"
          value={inputText}
          onChange={(e) => setInputText(e.target.value)}
          placeholder={getPlaceholder()}
          disabled={isTyping}
          className="text-input-field"
          aria-label="Type question"
          autoComplete="off"
        />
        <button
          type="submit"
          disabled={!inputText.trim() || isTyping}
          className="btn-send-message"
          aria-label="प्रश्न भेजें (Send question)"
        >
          <BootstrapIcon name="send-fill" size={17} />
          <span>भेजें (Send)</span>
        </button>
      </form>
    </div>
  );
};
