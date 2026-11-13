import React from 'react';
import { useActiveAlerts } from '../hooks/useActiveAlerts';
import { useConversation } from '../contexts/ConversationContext';
import { AlertBanner } from '../components/citizen/AlertBanner';
import { ChatHistory } from '../components/citizen/ChatHistory';
import { VoiceInputPanel } from '../components/citizen/VoiceInputPanel';

export const CitizenPage: React.FC = () => {
  const { alerts, selectedAlert, setSelectedAlert } = useActiveAlerts();
  const { setActiveAlert } = useConversation();

  const handleSelectAlert = (alert: any) => {
    setSelectedAlert(alert);
    setActiveAlert(alert);
  };

  return (
    <main id="main-content" className="citizen-page-layout" role="main">
      <AlertBanner
        alerts={alerts}
        selectedAlert={selectedAlert}
        onSelectAlert={handleSelectAlert}
      />

      <div className="conversational-area">
        <ChatHistory />
        <VoiceInputPanel />
      </div>
    </main>
  );
};
