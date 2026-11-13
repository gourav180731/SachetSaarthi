import { describe, it, expect, vi, beforeEach } from 'vitest';
import { alertService } from '../services/alertService';

describe('alertService', () => {
  beforeEach(() => {
    vi.restoreAllMocks();
  });

  it('fetches active alerts from /api/v1/alerts/active', async () => {
    const mockAlerts = [
      {
        id: 'alert-1',
        identifier: 'NDMA-FLOOD-01',
        event: 'Flood',
        severity: 'SEVERE',
        headline: 'Flood Warning in Riverbank',
        description: 'Evacuate low lying areas immediately.',
        status: 'ACTIVE',
        expired: false,
      },
    ];

    vi.spyOn(global, 'fetch').mockResolvedValueOnce({
      ok: true,
      headers: new Headers({ 'content-type': 'application/json' }),
      json: async () => mockAlerts,
    } as Response);

    const alerts = await alertService.getActiveAlerts();
    expect(alerts).toHaveLength(1);
    expect(alerts[0].event).toBe('Flood');
    expect(alerts[0].severity).toBe('SEVERE');
  });

  it('falls back to /api/v1/alerts?status=ACTIVE if active endpoint fails', async () => {
    const mockPage = {
      content: [
        {
          id: 'alert-2',
          identifier: 'NDMA-CYCLONE-02',
          event: 'Cyclone',
          severity: 'EXTREME',
          headline: 'Severe Cyclone Alert',
          status: 'ACTIVE',
          expired: false,
        },
      ],
    };

    vi.spyOn(global, 'fetch')
      .mockRejectedValueOnce(new Error('Network error'))
      .mockResolvedValueOnce({
        ok: true,
        headers: new Headers({ 'content-type': 'application/json' }),
        json: async () => mockPage,
      } as Response);

    const alerts = await alertService.getActiveAlerts();
    expect(alerts).toHaveLength(1);
    expect(alerts[0].event).toBe('Cyclone');
  });
});
