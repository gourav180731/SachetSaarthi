import { describe, it, expect, vi, beforeEach } from 'vitest';
import { adminService } from '../services/adminService';

describe('adminService', () => {
  beforeEach(() => {
    vi.restoreAllMocks();
  });

  it('authenticates with credentials and receives token', async () => {
    const mockSession = {
      authenticated: true,
      token: 'admin-token-789',
      username: 'admin',
      role: 'SUPER_ADMIN',
      expiresAt: '2026-11-04T14:00:00Z',
    };

    vi.spyOn(global, 'fetch').mockResolvedValueOnce({
      ok: true,
      headers: new Headers({ 'content-type': 'application/json' }),
      json: async () => mockSession,
    } as Response);

    const res = await adminService.login({ username: 'admin', password: 'test-admin-key' });
    expect(res.authenticated).toBe(true);
    expect(res.token).toBe('admin-token-789');
    expect(res.role).toBe('SUPER_ADMIN');
  });

  it('injects both X-Admin-Session-Token and X-Admin-Api-Key headers', async () => {
    const mockMetrics = {
      activeAlerts: 2,
      approvedKnowledgeDocuments: 10,
      pendingKnowledgeReview: 1,
      safetyViolationsIntercepted: 0,
      activePushSubscribers: 15,
      systemHealthStatus: 'ONLINE',
    };

    const fetchSpy = vi.spyOn(global, 'fetch').mockResolvedValueOnce({
      ok: true,
      headers: new Headers({ 'content-type': 'application/json' }),
      json: async () => mockMetrics,
    } as Response);

    const metrics = await adminService.getMetrics('admin-token-789');
    expect(metrics.activeAlerts).toBe(2);

    const callArgs = fetchSpy.mock.calls[0];
    const headers = callArgs[1]?.headers as Headers;
    expect(headers.get('X-Admin-Session-Token')).toBe('admin-token-789');
    expect(headers.get('X-Admin-Api-Key')).toBe('admin-token-789');
  });
});
