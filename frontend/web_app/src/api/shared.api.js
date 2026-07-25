import api from './axios';

export const messageApi = {
  sendMessage: async (message) => {
    const { data } = await api.post('/api/messages', message);
    return data;
  },
  getConversation: async (userId) => {
    const { data } = await api.get(`/api/messages/conversation/${userId}`);
    return data;
  },
  getUnread: async () => {
    const { data } = await api.get('/api/messages/unread');
    return data;
  },
};

export const dashboardApi = {
  getDoctorStats: async () => {
    const { data } = await api.get('/api/dashboard/doctor/stats');
    return data;
  },
  getStudyComparison: async () => {
    const { data } = await api.get('/api/study/comparison');
    return data;
  },
};

export const reportApi = {
  generateInviteCode: async () => {
    const { data } = await api.post('/api/invites/generate');
    return data;
  },
  verifyInviteCode: async (code) => {
    const { data } = await api.get(`/api/invites/verify/${code}`);
    return data;
  },
  exportPdf: async (userId) => {
    const response = await api.get(`/api/reports/export/${userId}`, {
      responseType: 'blob',
    });
    return response.data;
  },
};
