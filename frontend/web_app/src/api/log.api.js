import api from './axios';

const OFFLINE_LOGS_KEY = 'oral-rehab-offline-logs';

export const logApi = {
  createLog: async (logRequest) => {
    try {
      const { data } = await api.post('/api/logs', logRequest);
      // On success, attempt to flush any pending offline logs
      logApi.syncOfflineLogs();
      return data;
    } catch (err) {
      console.warn('[Offline Mode] Saving log to offline queue:', logRequest);
      const pending = JSON.parse(localStorage.getItem(OFFLINE_LOGS_KEY) || '[]');
      const offlineEntry = { ...logRequest, id: 'offline-' + Date.now(), isOffline: true };
      pending.push(offlineEntry);
      localStorage.setItem(OFFLINE_LOGS_KEY, JSON.stringify(pending));
      return offlineEntry;
    }
  },
  getLogsForUser: async (userId) => {
    try {
      const { data } = await api.get(`/api/logs/user/${userId}`);
      const pending = JSON.parse(localStorage.getItem(OFFLINE_LOGS_KEY) || '[]');
      const userPending = pending.filter(l => l.userId === userId);
      return [...userPending, ...data];
    } catch (err) {
      const pending = JSON.parse(localStorage.getItem(OFFLINE_LOGS_KEY) || '[]');
      return pending.filter(l => l.userId === userId);
    }
  },
  getLatestLog: async (userId) => {
    const { data } = await api.get(`/api/logs/user/${userId}/latest`);
    return data;
  },
  syncOfflineLogs: async () => {
    const pending = JSON.parse(localStorage.getItem(OFFLINE_LOGS_KEY) || '[]');
    if (pending.length === 0) return;
    console.log(`[Offline Sync] Flushing ${pending.length} offline logs...`);
    const remaining = [];
    for (const log of pending) {
      try {
        await api.post('/api/logs', log);
      } catch (e) {
        remaining.push(log);
      }
    }
    localStorage.setItem(OFFLINE_LOGS_KEY, JSON.stringify(remaining));
  }
};

