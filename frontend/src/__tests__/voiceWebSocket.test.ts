import { describe, it, expect, vi, beforeEach, afterEach } from 'vitest';
import { VoiceWebSocketClient, VoiceState } from '../services/voiceWebSocket';

// Mock WebSocket
class MockWebSocket {
  static instances: MockWebSocket[] = [];
  url: string;
  readyState: number = WebSocket.CONNECTING;
  onopen: (() => void) | null = null;
  onclose: (() => void) | null = null;
  onmessage: ((event: { data: string }) => void) | null = null;
  onerror: ((error: any) => void) | null = null;
  sentMessages: string[] = [];

  constructor(url: string) {
    this.url = url;
    MockWebSocket.instances.push(this);
    setTimeout(() => {
      this.readyState = WebSocket.OPEN;
      if (this.onopen) this.onopen();
    }, 10);
  }

  send(data: string) {
    this.sentMessages.push(data);
  }

  close() {
    this.readyState = WebSocket.CLOSED;
    if (this.onclose) this.onclose();
  }
}

describe('VoiceWebSocketClient', () => {
  const originalWebSocket = global.WebSocket;

  beforeEach(() => {
    MockWebSocket.instances = [];
    (global as any).WebSocket = MockWebSocket;
  });

  afterEach(() => {
    (global as any).WebSocket = originalWebSocket;
  });

  it('connects to voice gateway and initializes session', async () => {
    const states: VoiceState[] = [];
    const client = new VoiceWebSocketClient(
      {
        onStateChange: (st) => states.push(st),
      },
      'ws://localhost:8000/ws/voice'
    );

    client.connect('conv-123', 'tok-abc', 'hi');

    await new Promise((r) => setTimeout(r, 20));

    expect(MockWebSocket.instances.length).toBe(1);
    const ws = MockWebSocket.instances[0];
    expect(ws.sentMessages.length).toBe(1);

    const startMsg = JSON.parse(ws.sentMessages[0]);
    expect(startMsg.type).toBe('session.start');
    expect(startMsg.data.conversation_id).toBe('conv-123');
    expect(startMsg.data.language).toBe('hi');

    client.disconnect();
  });

  it('handles incoming speech and response events correctly', async () => {
    const speechStarted = vi.fn();
    const transcriptionReceived = vi.fn();
    const audioChunkReceived = vi.fn();
    const interrupted = vi.fn();

    const client = new VoiceWebSocketClient(
      {
        onStateChange: vi.fn(),
        onSpeechStarted: speechStarted,
        onTranscriptionFinal: transcriptionReceived,
        onAudioChunk: audioChunkReceived,
        onInterrupted: interrupted,
      },
      'ws://localhost:8000/ws/voice'
    );

    client.connect('conv-123', 'tok-abc', 'mai');
    await new Promise((r) => setTimeout(r, 20));

    const ws = MockWebSocket.instances[0];

    // Simulate speech started event
    ws.onmessage?.({
      data: JSON.stringify({
        type: 'speech.started',
        state: 'SPEECH_DETECTED',
      }),
    });
    expect(speechStarted).toHaveBeenCalled();

    // Simulate transcription final event
    ws.onmessage?.({
      data: JSON.stringify({
        type: 'transcription.final',
        text: 'बाढ़ि में की करब?',
        language: 'mai',
        confidence: 0.94,
      }),
    });
    expect(transcriptionReceived).toHaveBeenCalledWith('बाढ़ि में की करब?', 'mai', 0.94);

    // Simulate chunked audio playback event
    ws.onmessage?.({
      data: JSON.stringify({
        type: 'response.audio.chunk',
        turn_sequence: 1,
        chunk_index: 0,
        audio_base64: 'UklGRi4AAABXQVZFZm10IBAAAAABAAEA',
      }),
    });
    expect(audioChunkReceived).toHaveBeenCalledWith(
      'UklGRi4AAABXQVZFZm10IBAAAAABAAEA',
      1,
      0
    );

    // Simulate interruption / barge-in event
    ws.onmessage?.({
      data: JSON.stringify({
        type: 'response.interrupted',
        turn_sequence: 1,
      }),
    });
    expect(interrupted).toHaveBeenCalledWith(1);

    client.disconnect();
  });

  it('sends barge-in interrupt event to the server', async () => {
    const client = new VoiceWebSocketClient(
      { onStateChange: vi.fn() },
      'ws://localhost:8000/ws/voice'
    );

    client.connect('conv-123', 'tok-abc', 'en');
    await new Promise((r) => setTimeout(r, 20));

    const ws = MockWebSocket.instances[0];
    client.interrupt();

    expect(ws.sentMessages.length).toBe(2);
    const interruptMsg = JSON.parse(ws.sentMessages[1]);
    expect(interruptMsg.type).toBe('session.interrupt');

    client.disconnect();
  });
});
