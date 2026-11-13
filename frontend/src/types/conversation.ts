export type MessageRole = 'USER' | 'ASSISTANT' | 'SYSTEM';

export interface SourceCitation {
  documentId: string;
  documentTitle: string;
  sourceOrganization?: string;
  sectionOrClause?: string;
  relevanceScore?: number;
}

export interface ConversationTurnResponse {
  turnNumber: number;
  role: string;
  answer: string;
  detectedLanguage: string;
  intent?: string;
  sources?: SourceCitation[];
  limitations?: string[];
  timestamp: string;
  audioBase64?: string | null;
  mode?: 'ONLINE' | 'OFFLINE_KB' | 'DEGRADED' | 'UNKNOWN';
  confidence?: 'HIGH' | 'MEDIUM' | 'LOW';
  liveDataAvailable?: boolean;
  disclosure?: string | null;
  steps?: string[];
  escalation?: Record<string, any>;
  knowledgeVersion?: string;
  reviewedAt?: string;
}

export interface CreateConversationResponse {
  conversationId: string;
  sessionToken?: string;
  ownershipToken: string;
  status: string;
  createdAt: string;
}

export interface ChatMessage {
  id: string;
  role: 'user' | 'assistant';
  content: string;
  timestamp: string;
  sources?: SourceCitation[];
  limitations?: string[];
  audioBase64?: string | null;
  mode?: 'ONLINE' | 'OFFLINE_KB' | 'DEGRADED' | 'UNKNOWN';
  confidence?: 'HIGH' | 'MEDIUM' | 'LOW';
  liveDataAvailable?: boolean;
  disclosure?: string | null;
  steps?: string[];
  escalation?: Record<string, any>;
  knowledgeVersion?: string;
  reviewedAt?: string;
}
