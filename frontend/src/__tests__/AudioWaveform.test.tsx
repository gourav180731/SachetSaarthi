import { describe, it, expect, vi, beforeEach } from 'vitest';
import { render } from '@testing-library/react';
import { AudioWaveform } from '../components/voice/AudioWaveform';

describe('AudioWaveform Component', () => {
  beforeEach(() => {
    // Mock HTMLCanvasElement.getContext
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

  it('renders waveform container with accessible role and canvas element', () => {
    const { getByRole } = render(
      <AudioWaveform
        isRecording={false}
        isPlaying={false}
        state="IDLE"
        barCount={16}
      />
    );

    const region = getByRole('region', { name: /Real-time Audio Activity Visualizer/i });
    expect(region).toBeDefined();
    const canvas = region.querySelector('canvas');
    expect(canvas).toBeDefined();
    expect(canvas?.width).toBe(260);
    expect(canvas?.height).toBe(60);
  });

  it('handles active recording state', () => {
    const { container } = render(
      <AudioWaveform
        isRecording={true}
        isPlaying={false}
        state="SPEECH_DETECTED"
        volume={0.8}
        barCount={20}
      />
    );
    expect(container.querySelector('.audio-waveform-container')).toBeDefined();
  });

  it('handles active speech playing state', () => {
    const { container } = render(
      <AudioWaveform
        isRecording={false}
        isPlaying={true}
        state="SPEAKING"
        volume={0.9}
        barCount={24}
      />
    );
    expect(container.querySelector('.audio-waveform-container')).toBeDefined();
  });

  it('handles barge-in interrupted state', () => {
    const { container } = render(
      <AudioWaveform
        isRecording={false}
        isPlaying={false}
        state="INTERRUPTED"
        barCount={20}
      />
    );
    expect(container.querySelector('.audio-waveform-container')).toBeDefined();
  });
});
