import { describe, it, expect, vi, beforeEach } from 'vitest';
import { conversationService } from '../services/conversationService';

describe('conversationService', () => {
  beforeEach(() => {
    vi.restoreAllMocks();
  });

  it('starts session with alertId and preferred language', async () => {
    const mockInit = {
      conversationId: 'conv-123',
      sessionToken: 'secret-token-xyz',
      status: 'ACTIVE',
      createdAt: '2026-11-04T10:00:00Z',
    };

    const fetchSpy = vi.spyOn(global, 'fetch').mockResolvedValueOnce({
      ok: true,
      headers: new Headers({ 'content-type': 'application/json' }),
      json: async () => mockInit,
    } as Response);

    const res = await conversationService.startSession('alert-456', 'hi');
    expect(res.conversationId).toBe('conv-123');
    expect(res.ownershipToken).toBe('secret-token-xyz');
    expect(res.sessionToken).toBe('secret-token-xyz');

    const callArgs = fetchSpy.mock.calls[0];
    expect(callArgs[0]).toContain('/api/v1/conversations');
    const body = JSON.parse(callArgs[1]?.body as string);
    expect(body.alertId).toBe('alert-456');
    expect(body.preferredLanguage).toBe('hi');
  });

  it('sends message with X-Conversation-Token header', async () => {
    const mockTurn = {
      sequenceNumber: 1,
      answer: 'पानी के बहाव से दूर रहें।',
      language: 'hi',
      sources: [{ documentId: 'doc-1', documentTitle: 'बाढ़ सुरक्षा एसओपी' }],
      createdAt: '2026-11-04T10:00:05Z',
    };

    const fetchSpy = vi.spyOn(global, 'fetch').mockResolvedValueOnce({
      ok: true,
      headers: new Headers({ 'content-type': 'application/json' }),
      json: async () => mockTurn,
    } as Response);

    const res = await conversationService.sendMessage(
      'conv-123',
      'secret-token-xyz',
      'बाढ़ में क्या करें?',
      'hi'
    );

    expect(res.answer).toContain('पानी के बहाव से दूर रहें');
    const callArgs = fetchSpy.mock.calls[0];
    const headers = callArgs[1]?.headers as Headers;
    expect(headers.get('X-Conversation-Token')).toBe('secret-token-xyz');
  });
});
