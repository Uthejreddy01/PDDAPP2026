import api from './axios';

export const userApi = {
  getMe: async () => {
    const { data } = await api.get('/api/users/me');
    return data;
  },
  getUser: async (id) => {
    const { data } = await api.get(`/api/users/${id}`);
    return data;
  },
  updateProfile: async (updates) => {
    const { data } = await api.patch('/api/users/me', updates);
    return data;
  },
  getAllPatients: async () => {
    const { data } = await api.get('/api/users/patients');
    return data;
  },
  getPatientsByDoctor: async (doctorId) => {
    const { data } = await api.get(`/api/users/doctor/${doctorId}`);
    return data;
  },
  linkDoctor: async (doctorId, code) => {
    const { data } = await api.post(`/api/users/link-doctor/${doctorId}?code=${code}`);
    return data;
  },
  linkCaretaker: async (caretakerId) => {
    const { data } = await api.post(`/api/users/link-caretaker/${caretakerId}`);
    return data;
  },
  overrideIntensity: async (userId, params) => {
    // reps, sets, holdSec as query params
    const { data } = await api.post(`/api/users/${userId}/override-intensity`, null, { params });
    return data;
  },
};
