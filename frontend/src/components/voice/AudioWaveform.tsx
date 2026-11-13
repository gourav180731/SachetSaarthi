import React, { useEffect, useRef } from 'react';
import { VoiceState } from '../../services/voiceWebSocket';

interface AudioWaveformProps {
  isRecording: boolean;
  isPlaying: boolean;
  state: VoiceState;
  volume?: number; // 0.0 to 1.0 if provided
  barCount?: number;
  className?: string;
}

export const AudioWaveform: React.FC<AudioWaveformProps> = ({
  isRecording,
  isPlaying,
  state,
  volume = 0.5,
  barCount = 20,
  className = '',
}) => {
  const canvasRef = useRef<HTMLCanvasElement | null>(null);
  const animFrameRef = useRef<number | null>(null);

  useEffect(() => {
    const canvas = canvasRef.current;
    if (!canvas) return;
    const ctx = canvas.getContext('2d');
    if (!ctx) return;

    let phase = 0;

    const render = () => {
      phase += 0.08;
      const width = canvas.width;
      const height = canvas.height;
      ctx.clearRect(0, 0, width, height);

      const barWidth = width / barCount - 3;
      const centerY = height / 2;

      // Determine active color theme
      let primaryColor = '#4caf50'; // Default green
      let glowColor = 'rgba(76, 175, 80, 0.4)';

      if (state === 'INTERRUPTED') {
        primaryColor = '#ef5350'; // Red
        glowColor = 'rgba(239, 83, 80, 0.5)';
      } else if (state === 'SPEECH_DETECTED' || isRecording) {
        primaryColor = '#2196f3'; // Blue
        glowColor = 'rgba(33, 150, 243, 0.5)';
      } else if (isPlaying || state === 'SPEAKING') {
        primaryColor = '#ff9800'; // Amber/Gold
        glowColor = 'rgba(255, 152, 0, 0.5)';
      } else if (
        state === 'TRANSCRIBING' ||
        state === 'PROCESSING_QUESTION' ||
        state === 'VALIDATING_RESPONSE' ||
        state === 'GENERATING_SPEECH'
      ) {
        primaryColor = '#9c27b0'; // Purple
        glowColor = 'rgba(156, 39, 176, 0.5)';
      } else if (state === 'NETWORK_DEGRADED' || state === 'SERVICE_UNAVAILABLE') {
        primaryColor = '#ff5722';
        glowColor = 'rgba(255, 87, 34, 0.4)';
      }

      const isActive = isRecording || isPlaying || state === 'SPEECH_DETECTED' || state === 'SPEAKING';

      for (let i = 0; i < barCount; i++) {
        const x = i * (barWidth + 3) + 2;
        let barHeight = 4; // Baseline idle

        if (isActive) {
          const wave = Math.sin(phase + (i * Math.PI) / (barCount / 2));
          const noise = Math.sin(phase * 1.5 + i * 0.7);
          const amp = Math.max(0.15, Math.abs(wave * 0.6 + noise * 0.4)) * volume;
          barHeight = Math.max(6, amp * (height * 0.85));
        } else if (state === 'TRANSCRIBING' || state === 'PROCESSING_QUESTION') {
          // Traveling wave animation for processing
          const dist = Math.abs((phase * 4) % barCount - i);
          const pulse = Math.max(0, 1 - dist / 3);
          barHeight = 6 + pulse * (height * 0.5);
        }

        const y = centerY - barHeight / 2;
        const radius = Math.min(barWidth / 2, 3);

        ctx.fillStyle = primaryColor;
        ctx.shadowColor = glowColor;
        ctx.shadowBlur = isActive ? 8 : 2;

        ctx.beginPath();
        if (ctx.roundRect) {
          ctx.roundRect(x, y, barWidth, barHeight, radius);
        } else {
          ctx.rect(x, y, barWidth, barHeight);
        }
        ctx.fill();
      }

      animFrameRef.current = requestAnimationFrame(render);
    };

    render();

    return () => {
      if (animFrameRef.current) {
        cancelAnimationFrame(animFrameRef.current);
      }
    };
  }, [isRecording, isPlaying, state, volume, barCount]);

  return (
    <div
      className={`audio-waveform-container ${className}`}
      role="region"
      aria-label="Real-time Audio Activity Visualizer"
    >
      <canvas
        ref={canvasRef}
        width={260}
        height={60}
        className="audio-waveform-canvas"
        style={{ display: 'block', margin: '0 auto', maxWidth: '100%' }}
      />
    </div>
  );
};
