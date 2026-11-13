export interface TranscriptionResponse {
  text: string;
  language: string;
  confidence: number;
  latencyMs: number;
  lowConfidence: boolean;
  provider: string;
}

export interface VoiceMessageResponse {
  conversationId: string;
  transcription: string;
  detectedLanguage: string;
  textResponse: string;
  audioBase64?: string | null;
  sources?: Array<{
    documentId: string;
    documentTitle: string;
    sourceOrganization?: string;
  }>;
  limitations?: string[];
  intent?: string;
  provider?: string;
}
