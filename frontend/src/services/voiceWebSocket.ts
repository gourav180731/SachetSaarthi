/**
 * SachetSaarthi Voice Gateway WebSocket Client.
 * Real-time full-duplex audio streaming, VAD turn-taking, and barge-in interruption.
 */

export type VoiceState =
  | 'IDLE'
  | 'REQUESTING_MICROPHONE'
  | 'LISTENING'
  | 'SPEECH_DETECTED'
  | 'PROCESSING_AUDIO'
  | 'TRANSCRIBING'
  | 'TRANSCRIPT_REVIEW'
  | 'PROCESSING_QUESTION'
  | 'VALIDATING_RESPONSE'
  | 'GENERATING_SPEECH'
  | 'SPEAKING'
  | 'INTERRUPTED'
  | 'WAITING_FOR_FOLLOWUP'
  | 'NETWORK_DEGRADED'
  | 'SERVICE_UNAVAILABLE'
  | 'FALLBACK_GUIDANCE'
  | 'SESSION_ENDED';

export interface VoiceEventHandlers {
  onStateChange: (state: VoiceState) => void;
  onSpeechStarted?: () => void;
  onSpeechStopped?: () => void;
  onTranscriptionPartial?: (text: string) => void;
  onTranscriptionFinal?: (text: string, language: string, confidence: number) => void;
  onResponseStarted?: (turnSequence: number) => void;
  onResponseText?: (
    answer: string,
    language: string,
    groundingStatus: string,
    sources: any[],
    limitations: string[]
  ) => void;
  onAudioChunk?: (chunkBase64: string, turnSequence: number, chunkIndex: number) => void;
  onResponseCompleted?: (turnSequence: number) => void;
  onInterrupted?: (turnSequence: number) => void;
  onError?: (error: string) => void;
}

export class VoiceWebSocketClient {
  private ws: WebSocket | null = null;
  private url: string;
  private handlers: VoiceEventHandlers;
  private isConnected = false;
  private reconnectAttempts = 0;
  private maxReconnectAttempts = 3;

  constructor(handlers: VoiceEventHandlers, url?: string) {
    this.handlers = handlers;
    const protocol = window.location.protocol === 'https:' ? 'wss:' : 'ws:';
    // Prefer same-origin Vite proxy /ws/voice if available, with direct port 8000 fallback
    const directHost = window.location.hostname || 'localhost';
    this.url = url || (window.location.port === '5173'
      ? `${protocol}//${window.location.host}/ws/voice`
      : `${protocol}//${directHost}:8000/ws/voice`);
  }

  updateHandlers(handlers: VoiceEventHandlers) {
    this.handlers = handlers;
  }

  connect(conversationId: string, token: string, language: string = 'hi') {
    if (this.ws && (this.ws.readyState === WebSocket.OPEN || this.ws.readyState === WebSocket.CONNECTING)) {
      return;
    }

    try {
      this.ws = new WebSocket(this.url);

      this.ws.onopen = () => {
        if (!this.ws) return;
        this.isConnected = true;
        this.reconnectAttempts = 0;
        // Start voice session
        this.sendEvent('session.start', {
          conversation_id: conversationId,
          conversation_token: token,
          language: language,
        });
      };

      this.ws.onmessage = (event) => {
        if (!this.ws) return;
        try {
          const msg = JSON.parse(event.data);
          this.handleEvent(msg);
        } catch (e) {
          console.error('Failed to parse WebSocket message:', e);
        }
      };

      this.ws.onerror = (err) => {
        // Guard against unmount cleanup firing error
        if (!this.ws) return;
        console.warn('Voice WebSocket error:', err);
        this.handlers.onStateChange('NETWORK_DEGRADED');
        if (this.handlers.onError && this.isConnected) {
          this.handlers.onError('Voice streaming connection error. Falling back to local mode.');
        }
      };

      this.ws.onclose = () => {
        if (!this.ws) return;
        this.isConnected = false;
        this.handlers.onStateChange('IDLE');
      };
    } catch (e) {
      console.warn('WebSocket connection attempt failed:', e);
      this.handlers.onStateChange('SERVICE_UNAVAILABLE');
    }
  }

  private handleEvent(msg: any) {
    const type = msg.type;

    if (msg.state) {
      this.handlers.onStateChange(msg.state as VoiceState);
    }

    switch (type) {
      case 'session.started':
        this.handlers.onStateChange('LISTENING');
        break;
      case 'speech.started':
        if (this.handlers.onSpeechStarted) this.handlers.onSpeechStarted();
        break;
      case 'speech.stopped':
        if (this.handlers.onSpeechStopped) this.handlers.onSpeechStopped();
        break;
      case 'transcription.partial':
        if (this.handlers.onTranscriptionPartial) this.handlers.onTranscriptionPartial(msg.text || '');
        break;
      case 'transcription.final':
        if (this.handlers.onTranscriptionFinal) {
          this.handlers.onTranscriptionFinal(msg.text || '', msg.language || 'hi', msg.confidence || 0);
        }
        break;
      case 'response.started':
        if (this.handlers.onResponseStarted) this.handlers.onResponseStarted(msg.turn_sequence || 0);
        break;
      case 'response.text':
        if (this.handlers.onResponseText) {
          this.handlers.onResponseText(
            msg.answer || '',
            msg.language || 'hi',
            msg.grounding_status || 'GROUNDED',
            msg.sources || [],
            msg.limitations || []
          );
        }
        break;
      case 'response.audio.chunk':
        if (this.handlers.onAudioChunk) {
          this.handlers.onAudioChunk(msg.audio_base64 || '', msg.turn_sequence || 0, msg.chunk_index || 0);
        }
        break;
      case 'response.completed':
        if (this.handlers.onResponseCompleted) this.handlers.onResponseCompleted(msg.turn_sequence || 0);
        break;
      case 'response.interrupted':
        if (this.handlers.onInterrupted) this.handlers.onInterrupted(msg.turn_sequence || 0);
        break;
      case 'session.error':
        if (this.handlers.onError) this.handlers.onError(msg.error || 'Unknown error');
        break;
    }
  }

  sendAudioChunk(chunkBase64: string) {
    if (this.isOpen()) {
      this.sendEvent('audio.input', { audio_base64: chunkBase64 });
    }
  }

  submitTurn(text?: string, audioBase64?: string) {
    if (this.isOpen()) {
      this.sendEvent('turn.submit', {
        text: text || '',
        audio_base64: audioBase64 || '',
      });
    }
  }

  interrupt() {
    if (this.isOpen()) {
      this.sendEvent('session.interrupt', {});
    }
  }

  private sendEvent(type: string, data: any) {
    if (this.ws && this.ws.readyState === WebSocket.OPEN) {
      this.ws.send(JSON.stringify({ type, data }));
    }
  }

  getConnected(): boolean {
    return this.isConnected;
  }

  getReconnectAttempts(): number {
    return this.reconnectAttempts;
  }

  isOpen(): boolean {
    return this.ws !== null && this.ws.readyState === WebSocket.OPEN && this.reconnectAttempts <= this.maxReconnectAttempts;
  }

  disconnect() {
    if (this.ws) {
      const socket = this.ws;
      this.ws = null;
      socket.onopen = null;
      socket.onmessage = null;
      socket.onerror = null;
      socket.onclose = null;
      try {
        if (socket.readyState === WebSocket.OPEN || socket.readyState === WebSocket.CONNECTING) {
          socket.close();
        }
      } catch {
        // Ignore close error on unmount
      }
    }
    this.isConnected = false;
  }
}
