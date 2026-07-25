import api from './axios';

export const exerciseApi = {
  getAll: async () => {
    const { data } = await api.get('/api/exercises');
    return data;
  },
  create: async (exercise) => {
    const { data } = await api.post('/api/exercises', exercise);
    return data;
  },
};
