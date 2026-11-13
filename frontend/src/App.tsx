import React from 'react';
import { BrowserRouter, Routes, Route } from 'react-router-dom';
import { ThemeProvider } from './contexts/ThemeContext';
import { AccessibilityProvider } from './contexts/AccessibilityContext';
import { AdminAuthProvider } from './contexts/AdminAuthContext';
import { ConversationProvider } from './contexts/ConversationContext';
import { AppLayout } from './components/layout/AppLayout';
import { HomePage } from './pages/HomePage';
import { AlertsPage } from './pages/AlertsPage';
import { AlertDetailPage } from './pages/AlertDetailPage';
import { AssistantPage } from './pages/AssistantPage';
import { VoicePage } from './pages/VoicePage';
import { AffectedAreasPage } from './pages/AffectedAreasPage';
import { GuidelinesPage } from './pages/GuidelinesPage';
import { NotificationsPage } from './pages/NotificationsPage';
import { SettingsPage } from './pages/SettingsPage';
import { SheltersPage } from './pages/SheltersPage';
import { CaseTrackerPage } from './pages/CaseTrackerPage';
import { AdminPage } from './pages/AdminPage';
import { OfflinePage } from './pages/OfflinePage';
import { NotFoundPage } from './pages/NotFoundPage';

export const App: React.FC = () => {
  return (
    <ThemeProvider>
      <AccessibilityProvider>
        <AdminAuthProvider>
          <ConversationProvider>
            <BrowserRouter future={{ v7_startTransition: true, v7_relativeSplatPath: true }}>
              <Routes>
                <Route path="/" element={<AppLayout />}>
                  <Route index element={<HomePage />} />
                  <Route path="alerts" element={<AlertsPage />} />
                  <Route path="alerts/:id" element={<AlertDetailPage />} />
                  <Route path="assistant" element={<AssistantPage />} />
                  <Route path="voice" element={<VoicePage />} />
                  <Route path="areas" element={<AffectedAreasPage />} />
                  <Route path="shelters" element={<SheltersPage />} />
                  <Route path="track-case" element={<CaseTrackerPage />} />
                  <Route path="guidelines" element={<GuidelinesPage />} />
                  <Route path="notifications" element={<NotificationsPage />} />
                  <Route path="settings" element={<SettingsPage />} />
                  <Route path="admin" element={<AdminPage />} />
                  <Route path="offline" element={<OfflinePage />} />
                  <Route path="*" element={<NotFoundPage />} />
                </Route>
              </Routes>
            </BrowserRouter>
          </ConversationProvider>
        </AdminAuthProvider>
      </AccessibilityProvider>
    </ThemeProvider>
  );
};

export default App;
