import { request } from './api';
import { VoiceMessageResponse, TranscriptionResponse } from '../types/voice';

const BASE_URL = import.meta.env.VITE_API_BASE_URL || '';

export const voiceService = {
  async sendVoiceTurn(
    conversationId: string,
    token: string,
    audioBlob: Blob,
    filename: string,
    language: string = 'hi',
    speed: number = 1.0
  ): Promise<VoiceMessageResponse> {
    const formData = new FormData();
    formData.append('file', audioBlob, filename);
    formData.append('language', language);
    formData.append('languageHint', language);
    formData.append('speed', speed.toString());

    return request<VoiceMessageResponse>(
      `/api/v1/voice/conversations/${conversationId}/messages`,
      {
        method: 'POST',
        headers: {
          'X-Conversation-Token': token,
        },
        body: formData,
      }
    );
  },

  async speakText(
    text: string,
    language: string = 'hi',
    speed: number = 1.0
  ): Promise<Blob> {
    const response = await fetch(`${BASE_URL}/api/v1/voice/speak`, {
      method: 'POST',
      headers: {
        'Content-Type': 'application/json',
      },
      body: JSON.stringify({
        text,
        language,
        speed,
      }),
    });

    if (!response.ok) {
      throw new Error(`TTS synthesis failed with status ${response.status}`);
    }

    return response.blob();
  },

  async transcribe(
    audioBlob: Blob,
    filename: string,
    language: string = 'hi'
  ): Promise<TranscriptionResponse> {
    const formData = new FormData();
    formData.append('file', audioBlob, filename);
    formData.append('language', language);

    return request<TranscriptionResponse>('/api/v1/voice/transcribe', {
      method: 'POST',
      body: formData,
    });
  },
};
