import React from 'react';
import { useAccessibility } from '../../contexts/AccessibilityContext';

export const TypingIndicator: React.FC = () => {
  const { language } = useAccessibility();

  const getLoadingText = () => {
    if (language === 'hi') {
      return 'सचेतसारथी उत्तर तैयार कर रहा है...';
    } else if (language === 'mai') {
      return 'सचेतसारथी उत्तर तैयार कऽ रहल अछि...';
    }
    return 'SachetSaarthi is preparing emergency guidance...';
  };

  return (
    <div
      className="typing-indicator-wrapper"
      role="status"
      aria-live="polite"
      aria-label="सहायक उत्तर तैयार कर रहा है"
    >
      <div className="typing-dot"></div>
      <div className="typing-dot"></div>
      <div className="typing-dot"></div>
      <span className="typing-text">{getLoadingText()}</span>
    </div>
  );
};
