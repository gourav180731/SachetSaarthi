import React, { useState, useEffect } from 'react';
import { BootstrapIcon } from '../common/BootstrapIcon';

interface TranscriptCorrectionModalProps {
  isOpen: boolean;
  transcript: string;
  detectedLanguage: string;
  confidence: number;
  onConfirm: (correctedText: string) => void;
  onRerecord: () => void;
  onCancel: () => void;
}

export const TranscriptCorrectionModal: React.FC<TranscriptCorrectionModalProps> = ({
  isOpen,
  transcript,
  detectedLanguage,
  confidence,
  onConfirm,
  onRerecord,
  onCancel,
}) => {
  const [editedText, setEditedText] = useState(transcript);

  useEffect(() => {
    setEditedText(transcript);
  }, [transcript]);

  if (!isOpen) return null;

  const confidencePercent = Math.round(confidence * 100);

  return (
    <div
      className="modal-overlay"
      role="dialog"
      aria-modal="true"
      aria-labelledby="transcript-modal-title"
    >
      <div className="modal-content transcript-correction-card">
        <div className="modal-header">
          <div className="modal-title-wrap">
            <BootstrapIcon name="pencil-square" size={20} className="text-warning" />
            <h2 id="transcript-modal-title" className="modal-title">
              {detectedLanguage === 'hi'
                ? 'आवाज ट्रांसक्रिप्ट की समीक्षा व सुधार'
                : detectedLanguage === 'mai'
                ? 'ध्वनि ट्रांसक्रिप्ट समीक्षा ओ सुधार'
                : 'Review & Correct Speech Transcript'}
            </h2>
          </div>
          <button
            className="modal-close-btn"
            onClick={onCancel}
            aria-label="Close dialog"
          >
            <BootstrapIcon name="x-lg" size={17} />
          </button>
        </div>

        <div className="modal-body">
          <div className="transcript-meta-row">
            <span className="badge badge-outline">
              Language: <strong>{detectedLanguage.toUpperCase()}</strong>
            </span>
            <span className="badge badge-confidence">
              Accuracy: <strong>{confidencePercent}%</strong>
            </span>
          </div>

          <p className="modal-description text-muted">
            {detectedLanguage === 'hi'
              ? 'आपातकालीन सलाह हेतु सटीक स्थान व संख्या अत्यंत आवश्यक हैं। कृपया आवश्यकतानुसार नीचे सुधारें:'
              : 'Accurate locations and numbers are vital for emergency safety. Please correct any misrecognized words below before submission:'}
          </p>

          <label htmlFor="transcript-input" className="sr-only">
            Edit recognized speech
          </label>
          <textarea
            id="transcript-input"
            className="transcript-textarea"
            rows={4}
            value={editedText}
            onChange={(e) => setEditedText(e.target.value)}
            placeholder="Type your corrected question here..."
          />

          {confidencePercent < 60 && (
            <div className="transcript-warning-notice">
              <BootstrapIcon name="exclamation-triangle-fill" size={16} className="text-warning" />
              <span>
                {detectedLanguage === 'hi'
                  ? 'ध्वनि स्पष्टता कम थी। कृपया नामों व स्थान की पुनः जांच कर लें।'
                  : 'Low audio clarity detected. Please verify district or village names.'}
              </span>
            </div>
          )}
        </div>

        <div className="modal-footer">
          <button
            type="button"
            className="btn btn-secondary"
            onClick={onRerecord}
          >
            <BootstrapIcon name="arrow-repeat" size={15} />
            <span>
              {detectedLanguage === 'hi'
                ? 'पुनः बोलें (Re-record)'
                : 'Re-record'}
            </span>
          </button>

          <button
            type="button"
            className="btn btn-primary"
            onClick={() => onConfirm(editedText)}
            disabled={!editedText.trim()}
          >
            <BootstrapIcon name="check-lg" size={16} />
            <span>
              {detectedLanguage === 'hi'
                ? 'पुष्टि करें व सुरक्षा निर्देश पाएं'
                : 'Confirm & Get Advice'}
            </span>
          </button>
        </div>
      </div>
    </div>
  );
};
