import { describe, it, expect, vi, beforeEach } from 'vitest';
import { render, screen, fireEvent } from '@testing-library/react';
import { MemoryRouter } from 'react-router-dom';
import { VoicePage } from '../pages/VoicePage';
import { AccessibilityProvider } from '../contexts/AccessibilityContext';
import { ThemeProvider } from '../contexts/ThemeContext';
import { ConversationProvider } from '../contexts/ConversationContext';

// Mock canvas getContext
beforeEach(() => {
  HTMLCanvasElement.prototype.getContext = vi.fn().mockReturnValue({
    clearRect: vi.fn(),
    beginPath: vi.fn(),
    rect: vi.fn(),
    roundRect: vi.fn(),
    fill: vi.fn(),
    fillStyle: '',
    shadowColor: '',
    shadowBlur: 0,
  }) as any;
});

const renderVoicePage = () => {
  return render(
    <MemoryRouter>
      <ThemeProvider>
        <AccessibilityProvider>
          <ConversationProvider>
            <VoicePage />
          </ConversationProvider>
        </AccessibilityProvider>
      </ThemeProvider>
    </MemoryRouter>
  );
};

describe('VoicePage Studio & Multilingual Voice Subsystem', () => {
  it('renders Studio Header with title, gateway status, and language tabs', () => {
    renderVoicePage();

    // Studio title
    expect(screen.getByText(/आवाज से सहायता प्राप्त करें/i)).toBeDefined();

    // Multilingual tabs
    expect(screen.getByRole('tab', { name: /हिन्दी/i })).toBeDefined();
    expect(screen.getByRole('tab', { name: /मैथिली/i })).toBeDefined();
    expect(screen.getByRole('tab', { name: /English/i })).toBeDefined();

    // Regional languages select
    expect(screen.getByLabelText(/Select regional language/i)).toBeDefined();
  });

  it('allows switching language between Hindi, Maithili, and English', () => {
    renderVoicePage();

    const maiTab = screen.getByRole('tab', { name: /मैथिली/i });
    fireEvent.click(maiTab);
    expect(maiTab.getAttribute('aria-selected')).toBe('true');

    const enTab = screen.getByRole('tab', { name: /English/i });
    fireEvent.click(enTab);
    expect(enTab.getAttribute('aria-selected')).toBe('true');
  });

  it('renders the central tactile microphone button and status badge', () => {
    renderVoicePage();

    const micBtn = screen.getByRole('button', { name: /Start recording voice question/i });
    expect(micBtn).toBeDefined();

    // Waveform visualizer canvas
    expect(screen.getByRole('region', { name: /Real-time Audio Activity Visualizer/i })).toBeDefined();

    // Emergency hotline numbers
    expect(screen.getByText(/112/i)).toBeDefined();
    expect(screen.getByText(/1070/i)).toBeDefined();
    expect(screen.getByText(/1077/i)).toBeDefined();
  });

  it('toggles fallback text drawer when mic is unavailable', () => {
    renderVoicePage();

    const fallbackBtn = screen.getByRole('button', { name: /माइक नहीं चल रहा|Mic unavailable/i });
    expect(fallbackBtn).toBeDefined();

    fireEvent.click(fallbackBtn);

    const input = screen.getByPlaceholderText(/आपातकालीन प्रश्न|emergency question/i);
    expect(input).toBeDefined();
  });
});
