import { useState, useEffect, useCallback } from 'react';
import { alertService } from '../services/alertService';
import { AlertResponse } from '../types/alert';

export function useActiveAlerts() {
  const [alerts, setAlerts] = useState<AlertResponse[]>([]);
  const [selectedAlert, setSelectedAlert] = useState<AlertResponse | null>(null);
  const [loading, setLoading] = useState<boolean>(true);
  const [error, setError] = useState<string | null>(null);

  const fetchAlerts = useCallback(async () => {
    try {
      const active = await alertService.getActiveAlerts();
      const valid = active.filter((a) => a.status === 'ACTIVE' && !a.expired);
      setAlerts(valid);

      // Auto-select first alert if none selected or previous expired
      setSelectedAlert((prev) => {
        if (!prev) return valid[0] || null;
        const stillValid = valid.find((a) => a.id === prev.id);
        return stillValid || valid[0] || null;
      });
      setError(null);
    } catch (err: any) {
      setError('Could not fetch active alerts');
    } finally {
      setLoading(false);
    }
  }, []);

  useEffect(() => {
    fetchAlerts();
    // Poll active alerts every 30 seconds
    const interval = setInterval(fetchAlerts, 30000);
    return () => clearInterval(interval);
  }, [fetchAlerts]);

  return {
    alerts,
    selectedAlert,
    setSelectedAlert,
    loading,
    error,
    refresh: fetchAlerts,
  };
}
