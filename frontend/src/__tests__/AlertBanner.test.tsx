import { describe, it, expect, vi } from 'vitest';
import { render, screen, fireEvent } from '@testing-library/react';
import { AlertBanner } from '../components/citizen/AlertBanner';
import { AlertResponse } from '../types/alert';

describe('AlertBanner Component', () => {
  it('renders "no active alert" message when alert list is empty', () => {
    render(<AlertBanner alerts={[]} selectedAlert={null} onSelectAlert={() => {}} />);
    expect(screen.getByText(/वर्तमान में कोई गंभीर आधिकारिक चेतावनी सक्रिय नहीं है/i)).toBeDefined();
  });

  it('renders emergency alert details with severity badge and headline', () => {
    const alert: AlertResponse = {
      id: 'a1',
      identifier: 'NDMA-001',
      sender: 'ndma@gov.in',
      sentTime: '2026-11-04T09:00:00Z',
      status: 'ACTIVE',
      scope: 'PUBLIC',
      category: 'MET',
      event: 'Severe Flood Surge',
      urgency: 'IMMEDIATE',
      severity: 'SEVERE',
      certainty: 'OBSERVED',
      expiryTime: '2026-11-04T18:00:00Z',
      headline: 'Immediate Evacuation Required for Lowlands',
      description: 'Water level has crossed danger mark by 1.5 meters.',
      instruction: 'Move to designated high-ground shelters.',
      language: 'hi',
      areas: [{ description: 'Patna Ghats' }],
      expired: false,
    };

    const handleSelect = vi.fn();
    render(<AlertBanner alerts={[alert]} selectedAlert={alert} onSelectAlert={handleSelect} />);

    expect(screen.getByText('Immediate Evacuation Required for Lowlands')).toBeDefined();
    expect(screen.getByText(/Severe Flood Surge/i)).toBeDefined();
    expect(screen.getByText(/Patna Ghats/i)).toBeDefined();
    expect(screen.getByText(/Move to designated high-ground shelters/i)).toBeDefined();
  });

  it('switches tabs when multiple alerts are present', () => {
    const alert1: AlertResponse = {
      id: 'a1',
      identifier: 'NDMA-001',
      sender: 'ndma@gov.in',
      sentTime: '2026-11-04T09:00:00Z',
      status: 'ACTIVE',
      scope: 'PUBLIC',
      category: 'MET',
      event: 'Flood',
      urgency: 'IMMEDIATE',
      severity: 'SEVERE',
      certainty: 'OBSERVED',
      expiryTime: '2026-11-04T18:00:00Z',
      headline: 'Flood Warning',
      description: 'Flood desc',
      instruction: 'Flood inst',
      language: 'hi',
      areas: [],
      expired: false,
    };

    const alert2: AlertResponse = {
      id: 'a2',
      identifier: 'NDMA-002',
      sender: 'ndma@gov.in',
      sentTime: '2026-11-04T09:00:00Z',
      status: 'ACTIVE',
      scope: 'PUBLIC',
      category: 'MET',
      event: 'Lightning',
      urgency: 'IMMEDIATE',
      severity: 'EXTREME',
      certainty: 'OBSERVED',
      expiryTime: '2026-11-04T18:00:00Z',
      headline: 'Lightning Warning',
      description: 'Lightning desc',
      instruction: 'Stay indoors',
      language: 'hi',
      areas: [],
      expired: false,
    };

    const handleSelect = vi.fn();
    render(
      <AlertBanner alerts={[alert1, alert2]} selectedAlert={alert1} onSelectAlert={handleSelect} />
    );

    const lightningTab = screen.getByText(/Lightning/i);
    expect(lightningTab).toBeDefined();

    fireEvent.click(lightningTab);
    expect(handleSelect).toHaveBeenCalledWith(alert2);
  });
});
