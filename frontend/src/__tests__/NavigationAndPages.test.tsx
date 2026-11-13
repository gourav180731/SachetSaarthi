import { describe, it, expect, vi, beforeEach } from 'vitest';
import { render, screen } from '@testing-library/react';
import { MemoryRouter, Routes, Route } from 'react-router-dom';
import { AccessibilityProvider } from '../contexts/AccessibilityContext';
import { ThemeProvider } from '../contexts/ThemeContext';
import { AdminAuthProvider } from '../contexts/AdminAuthContext';
import { ConversationProvider } from '../contexts/ConversationContext';
import { AppLayout } from '../components/layout/AppLayout';
import { HomePage } from '../pages/HomePage';
import { AlertsPage } from '../pages/AlertsPage';
import { GuidelinesPage } from '../pages/GuidelinesPage';
import { SettingsPage } from '../pages/SettingsPage';

describe('Multi-Module Application Navigation & Screen Rendering', () => {
  beforeEach(() => {
    vi.restoreAllMocks();
    vi.spyOn(global, 'fetch').mockImplementation(async (input: any) => {
      const url = typeof input === 'string' ? input : input.url || '';
      if (url.includes('/api/v1/alerts/active')) {
        return {
          ok: true,
          headers: new Headers({ 'content-type': 'application/json' }),
          json: async () => [],
        } as Response;
      }
      if (url.includes('/api/v1/conversations')) {
        return {
          ok: true,
          headers: new Headers({ 'content-type': 'application/json' }),
          json: async () => ({
            conversationId: 'test-conv',
            sessionToken: 'test-token',
            status: 'ACTIVE',
            createdAt: new Date().toISOString(),
          }),
        } as Response;
      }
      return {
        ok: true,
        headers: new Headers({ 'content-type': 'application/json' }),
        json: async () => ({}),
      } as Response;
    });
  });

  const renderWithProviders = (initialRoute = '/') => {
    return render(
      <ThemeProvider>
        <AccessibilityProvider>
          <AdminAuthProvider>
            <ConversationProvider>
              <MemoryRouter initialEntries={[initialRoute]}>
                <Routes>
                  <Route path="/" element={<AppLayout />}>
                    <Route index element={<HomePage />} />
                    <Route path="alerts" element={<AlertsPage />} />
                    <Route path="guidelines" element={<GuidelinesPage />} />
                    <Route path="settings" element={<SettingsPage />} />
                  </Route>
                </Routes>
              </MemoryRouter>
            </ConversationProvider>
          </AdminAuthProvider>
        </AccessibilityProvider>
      </ThemeProvider>
    );
  };

  it('renders Home Screen with all core module buttons', () => {
    renderWithProviders('/');

    // Check header branding
    expect(screen.getAllByText('सचेतसारथी').length).toBeGreaterThan(0);

    // Check core feature buttons on Home Screen
    expect(screen.getAllByText(/आपदा अलर्ट/i).length).toBeGreaterThan(0);
    expect(screen.getAllByText(/AI आपातकालीन सहायक/i).length).toBeGreaterThan(0);
    expect(screen.getAllByText(/वॉइस सहायता/i).length).toBeGreaterThan(0);
    expect(screen.getAllByText(/प्रभावित क्षेत्र व मानचित्र/i).length).toBeGreaterThan(0);
    expect(screen.getAllByText(/सुरक्षा निर्देश/i).length).toBeGreaterThan(0);
    expect(screen.getAllByText(/सूचना केंद्र/i).length).toBeGreaterThan(0);
    expect(screen.getAllByText(/भाषा एवं सुगमता/i).length).toBeGreaterThan(0);
    expect(screen.getAllByText(/प्रशासनिक नियंत्रण/i).length).toBeGreaterThan(0);

    // Check national helpline numbers on home screen
    expect(screen.getAllByText('112').length).toBeGreaterThan(0);
    expect(screen.getAllByText('1070').length).toBeGreaterThan(0);
    expect(screen.getAllByText('1078').length).toBeGreaterThan(0);
  });

  it('renders Emergency Alerts Page with filters and search input', () => {
    renderWithProviders('/alerts');

    expect(screen.getByText(/आधिकारिक आपातकालीन अलर्ट/i)).toBeDefined();
    expect(screen.getByPlaceholderText(/आपदा का नाम या प्रभावित जिला खोजें/i)).toBeDefined();
    expect(screen.getByText(/सभी अलर्ट/i)).toBeDefined();
    expect(screen.getByText(/EXTREME/i)).toBeDefined();
  });

  it('renders Safety Guidelines Page with hazard tabs and before/during/after selector', () => {
    renderWithProviders('/guidelines');

    expect(screen.getByText(/आधिकारिक आपदा सुरक्षा निर्देश/i)).toBeDefined();
    expect(screen.getAllByText(/बाढ़ \(Flood\)/i).length).toBeGreaterThan(0);
    expect(screen.getAllByText(/चक्रवात \(Cyclone\)/i).length).toBeGreaterThan(0);
    expect(screen.getAllByText(/भूकंप \(Earthquake\)/i).length).toBeGreaterThan(0);
    expect(screen.getByText(/1\. आपदा से पूर्व/i)).toBeDefined();
    expect(screen.getByText(/2\. आपदा के समय/i)).toBeDefined();
    expect(screen.getByText(/3\. आपदा के बाद/i)).toBeDefined();
  });

  it('renders Settings Page with language options and accessibility controls', () => {
    renderWithProviders('/settings');

    expect(screen.getByText(/भाषा एवं सुगमता सेटिंग्स/i)).toBeDefined();
    expect(screen.getAllByText(/Hindi/i).length).toBeGreaterThan(0);
    expect(screen.getAllByText(/Maithili/i).length).toBeGreaterThan(0);
    expect(screen.getAllByText(/English/i).length).toBeGreaterThan(0);
    expect(screen.getByText(/उच्च कंट्रास्ट मोड/i)).toBeDefined();
    expect(screen.getByText(/फॉन्ट आकार समायोजन/i)).toBeDefined();
  });
});
