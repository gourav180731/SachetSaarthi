import { request } from './api';
import {
  CreateConversationResponse,
  ConversationTurnResponse,
} from '../types/conversation';

export const conversationService = {
  async startSession(
    alertId?: string,
    preferredLanguage: string = 'hi'
  ): Promise<CreateConversationResponse> {
    const raw = await request<any>('/api/v1/conversations', {
      method: 'POST',
      body: JSON.stringify({
        alertId: alertId || null,
        preferredLanguage,
      }),
    });
    const token = raw.sessionToken || raw.ownershipToken || '';
    return {
      conversationId: raw.conversationId,
      sessionToken: token,
      ownershipToken: token,
      status: raw.status,
      createdAt: raw.createdAt,
    };
  },

  async sendMessage(
    conversationId: string,
    token: string,
    message: string,
    preferredLanguage: string = 'hi'
  ): Promise<ConversationTurnResponse> {
    const res = await request<any>(
      `/api/v1/conversations/${conversationId}/messages`,
      {
        method: 'POST',
        headers: {
          'X-Conversation-Token': token,
        },
        body: JSON.stringify({
          message,
          preferredLanguage,
        }),
      }
    );
    return {
      turnNumber: res.sequenceNumber ?? 1,
      role: 'assistant',
      answer: res.answer,
      detectedLanguage: res.language || preferredLanguage,
      intent: res.intent,
      sources: (res.sources || []).map((s: any) => ({
        documentId: s.documentId || '',
        documentTitle: s.documentTitle || s.sourceOrganization || 'Official Advisory',
        sourceOrganization: s.sourceOrganization,
        sectionOrClause: s.sectionOrClause,
        relevanceScore: s.score || s.relevanceScore,
      })),
      limitations: res.limitations || [],
      timestamp: res.createdAt || new Date().toISOString(),
      mode: res.mode,
      confidence: res.confidence,
      liveDataAvailable: res.liveDataAvailable,
      disclosure: res.disclosure,
      steps: res.steps,
      escalation: res.escalation,
      knowledgeVersion: res.knowledgeVersion,
      reviewedAt: res.reviewedAt,
    };
  },

  async getHistory(conversationId: string, token: string): Promise<any> {
    const page = await request<any>(`/api/v1/conversations/${conversationId}/messages`, {
      method: 'GET',
      headers: {
        'X-Conversation-Token': token,
      },
    });
    return {
      messages: (page?.content || []).map((m: any) => ({
        id: m.messageId,
        role: m.role ? m.role.toLowerCase() : 'assistant',
        content: m.content,
        timestamp: m.createdAt,
        language: m.language,
        intent: m.intent,
      })),
    };
  },

  async closeSession(conversationId: string, token: string): Promise<void> {
    await request<any>(`/api/v1/conversations/${conversationId}/close`, {
      method: 'POST',
      headers: {
        'X-Conversation-Token': token,
      },
    });
  },
};
