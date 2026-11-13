import { request } from './api';
import { DistressReportPayload } from './rescueCaseService';

export interface OfflineDistressItem {
  id: string; // client local UUID
  idempotencyKey: string;
  payload: DistressReportPayload;
  createdAt: string;
  syncStatus: 'WAITING_TO_SYNC' | 'SYNCING' | 'SYNCED' | 'FAILED';
  serverAssignedId?: string;
  errorMessage?: string;
}

const DB_NAME = 'sachetsaarthi_offline';
const DB_VERSION = 1;
const STORE_NAME = 'distress_queue';

function openDatabase(): Promise<IDBDatabase> {
  return new Promise((resolve, reject) => {
    if (!('indexedDB' in window)) {
      reject(new Error('IndexedDB not supported in this browser'));
      return;
    }

    const req = indexedDB.open(DB_NAME, DB_VERSION);
    req.onupgradeneeded = () => {
      const db = req.result;
      if (!db.objectStoreNames.contains(STORE_NAME)) {
        db.createObjectStore(STORE_NAME, { keyPath: 'idempotencyKey' });
      }
    };
    req.onsuccess = () => resolve(req.result);
    req.onerror = () => reject(req.error);
  });
}

export const offlineDistressSync = {
  async queueDistressReport(payload: DistressReportPayload): Promise<OfflineDistressItem> {
    const item: OfflineDistressItem = {
      id: crypto.randomUUID(),
      idempotencyKey: `DEV-${navigator.userAgent.slice(0, 10).replace(/[^a-zA-Z0-9]/g, '')}-${Date.now()}-${Math.floor(Math.random() * 10000)}`,
      payload,
      createdAt: new Date().toISOString(),
      syncStatus: 'WAITING_TO_SYNC',
    };

    try {
      const db = await openDatabase();
      await new Promise<void>((resolve, reject) => {
        const tx = db.transaction(STORE_NAME, 'readwrite');
        const store = tx.objectStore(STORE_NAME);
        store.put(item);
        tx.oncomplete = () => resolve();
        tx.onerror = () => reject(tx.error);
      });
    } catch (e) {
      console.warn('Could not store in IndexedDB, keeping in localStorage', e);
      localStorage.setItem(`offline_distress_${item.idempotencyKey}`, JSON.stringify(item));
    }

    return item;
  },

  async getPendingReports(): Promise<OfflineDistressItem[]> {
    try {
      const db = await openDatabase();
      return new Promise<OfflineDistressItem[]>((resolve, reject) => {
        const tx = db.transaction(STORE_NAME, 'readonly');
        const store = tx.objectStore(STORE_NAME);
        const req = store.getAll();
        req.onsuccess = () => resolve(req.result || []);
        req.onerror = () => reject(req.error);
      });
    } catch {
      // Fallback to localStorage
      const items: OfflineDistressItem[] = [];
      for (let i = 0; i < localStorage.length; i++) {
        const key = localStorage.key(i);
        if (key?.startsWith('offline_distress_')) {
          try {
            items.push(JSON.parse(localStorage.getItem(key) || ''));
          } catch {}
        }
      }
      return items;
    }
  },

  async syncAllPending(onProgress?: (synced: number, total: number) => void): Promise<{ successful: number; failed: number }> {
    const pending = await this.getPendingReports();
    const waiting = pending.filter((p) => p.syncStatus !== 'SYNCED');

    let successful = 0;
    let failed = 0;

    for (let i = 0; i < waiting.length; i++) {
      const item = waiting[i];
      try {
        const res = await request<{ status: string; serverAssignedId: string; message: string }>('/api/v1/sync/distress', {
          method: 'POST',
          body: JSON.stringify({
            clientDeviceId: 'PWA-BROWSER',
            idempotencyKey: item.idempotencyKey,
            clientCreatedAt: item.createdAt,
            incidentId: item.payload.incidentId,
            category: item.payload.category,
            priority: item.payload.priority,
            citizenName: item.payload.citizenName,
            citizenPhone: item.payload.citizenPhone,
            latitude: item.payload.latitude,
            longitude: item.payload.longitude,
            locationDescription: item.payload.locationDescription,
            landmark: item.payload.landmark,
            adminArea: item.payload.adminArea,
            affectedPeopleCount: item.payload.affectedPeopleCount,
            vulnerablePeopleDetails: item.payload.vulnerablePeopleDetails,
            situationDescription: item.payload.situationDescription,
          }),
        });

        item.syncStatus = 'SYNCED';
        item.serverAssignedId = res.serverAssignedId;
        successful++;
      } catch (err: any) {
        item.syncStatus = 'FAILED';
        item.errorMessage = err.message || 'Network error during sync';
        failed++;
      }

      // Update in storage
      try {
        const db = await openDatabase();
        const tx = db.transaction(STORE_NAME, 'readwrite');
        tx.objectStore(STORE_NAME).put(item);
      } catch {
        localStorage.setItem(`offline_distress_${item.idempotencyKey}`, JSON.stringify(item));
      }

      if (onProgress) {
        onProgress(i + 1, waiting.length);
      }
    }

    return { successful, failed };
  },
};
