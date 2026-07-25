import axios from 'axios';
import { useAuthStore } from '../store/authStore';
import * as mocks from './mockData';
import { getDynamicIntensity } from '../utils/algorithmUtils';

const api = axios.create({
  baseURL: import.meta.env.VITE_API_BASE_URL || '/',
  headers: { 'Content-Type': 'application/json' },
});

// Dynamic mock users store to support registering and logging in with custom details
const getMockUsers = () => {
  try {
    const stored = localStorage.getItem('oral-rehab-mock-users');
    return stored ? JSON.parse(stored) : {};
  } catch (e) {
    return {};
  }
};

const saveMockUser = (user) => {
  try {
    const users = getMockUsers();
    users[user.email.toLowerCase()] = user;
    localStorage.setItem('oral-rehab-mock-users', JSON.stringify(users));
  } catch (e) {}
};

// Mock Interceptor
api.interceptors.request.use(async (config) => {
  const useMocks = import.meta.env.VITE_USE_MOCKS === 'true';
  
  if (useMocks) {
    console.log(`[Mock API] ${config.method.toUpperCase()} ${config.url}`);
    
    // Simulate network delay
    await new Promise(resolve => setTimeout(resolve, 500));

    let data = null;

    let body = {};
    try {
      body = typeof config.data === 'string' ? JSON.parse(config.data) : (config.data || {});
    } catch (e) {}

    if (config.url.includes('/api/auth/register')) {
      const uid = 'u-' + Math.random().toString(36).substr(2, 9);
      const newUser = {
        id: uid,
        uid: uid,
        name: body.name || 'Test User',
        email: body.email,
        role: body.role || 'patient',
        gender: body.gender || 'male',
        dob: body.dob || '2000-01-01',
        isOnboarded: body.role !== 'patient', // Patients must onboard, doctors/caretakers don't
        recoveryDay: 0,
        algorithmMode: 'dynamic',
        assignedReps: 10,
        assignedSets: 2,
        assignedHoldSec: 5,
        surgeryDate: body.role === 'patient' ? new Date().toISOString().split('T')[0] : null,
      };
      saveMockUser(newUser);
      data = { token: 'mock-token', user: newUser };
    } else if (config.url.includes('/api/auth/login')) {
      const email = (body.email || 'patient@example.com').toLowerCase();
      const users = getMockUsers();
      let matchedUser = users[email];
      
      if (!matchedUser) {
        const role = email.includes('doctor') ? 'doctor' : email.includes('caretaker') ? 'caretaker' : 'patient';
        matchedUser = mocks.MOCK_USERS[role];
      }
      data = { token: 'mock-token', user: matchedUser };
    } else if (config.url.includes('/api/users/me')) {
      const currentUser = useAuthStore.getState().user || mocks.MOCK_USERS.patient;
      if (config.method.toLowerCase() === 'patch') {
        const updated = { ...currentUser, ...body };
        if (currentUser.email) {
          saveMockUser(updated);
        }
        data = updated;
      } else {
        data = currentUser;
      }
    } else if (config.url.includes('/api/users/patients')) {
      data = mocks.MOCK_PATIENTS;
    } else if (config.url.includes('/override-intensity')) {
      data = { success: true };
    } else if (config.url.includes('/api/users/link-doctor')) {
      const currentUser = useAuthStore.getState().user || mocks.MOCK_USERS.patient;
      const updated = { ...currentUser, linkedDoctorId: 'd1' };
      if (currentUser.email) saveMockUser(updated);
      data = updated;
    } else if (config.url.includes('/api/users/link-caretaker')) {
      const currentUser = useAuthStore.getState().user || mocks.MOCK_USERS.patient;
      const updated = { ...currentUser, linkedCaretakerId: 'c1' };
      if (currentUser.email) saveMockUser(updated);
      data = updated;
    } else if (/\/api\/users\/[a-zA-Z0-9_-]+$/.test(config.url)) {
      const matches = config.url.match(/\/api\/users\/([a-zA-Z0-9_-]+)$/);
      const userId = matches ? matches[1] : 'p1';
      if (userId === 'me') {
        data = useAuthStore.getState().user || mocks.MOCK_USERS.patient;
      } else if (userId === 'd1') {
        data = mocks.MOCK_USERS.doctor;
      } else if (userId === 'c1') {
        data = mocks.MOCK_USERS.caretaker;
      } else {
        const users = getMockUsers();
        const matched = Object.values(users).find(u => u.uid === userId || u.id === userId);
        if (matched) {
          data = matched;
        } else {
          data = { ...mocks.MOCK_USERS.patient, ...mocks.MOCK_PATIENTS.find(p => p.uid === userId || p.id === userId) };
        }
      }
    } else if (config.url.includes('/api/exercises')) {
      data = mocks.MOCK_EXERCISES;
    } else if (config.url.includes('/latest')) {
      data = mocks.MOCK_LOGS[0];
    } else if (config.url.includes('/api/logs/user/')) {
      data = mocks.MOCK_LOGS;
    } else if (config.url.includes('/api/logs')) {
      const currentUser = useAuthStore.getState().user || mocks.MOCK_USERS.patient;
      const newLog = { 
        id: mocks.MOCK_LOGS.length + 1, 
        ...body, 
        date: new Date().toISOString().split('T')[0],
        overallStatus: body.completed ? 'completed' : 'partial',
        reportedBy: 'self'
      };
      
      if (currentUser.algorithmMode === 'dynamic') {
        const reps = body.repsCompleted || 10;
        const assignedReps = body.assignedReps || 10;
        const completionPct = Math.min(100.0, (reps / assignedReps) * 100);
        let trend = 'stable';
        if (mocks.MOCK_LOGS.length > 0) {
          const prevPain = mocks.MOCK_LOGS[0].painLevel;
          if (body.painLevel < prevPain) trend = 'improving';
          else if (body.painLevel > prevPain) trend = 'worsening';
        }
        const recoveryDay = currentUser.recoveryDay || 1;
        const nextIntensity = getDynamicIntensity(body.painLevel || 3, completionPct, trend, recoveryDay);
        
        currentUser.assignedIntensityLevel = nextIntensity.level;
        currentUser.assignedReps = nextIntensity.reps;
        currentUser.assignedSets = nextIntensity.sets;
        currentUser.assignedHoldSec = nextIntensity.holdSec;
        if (currentUser.email) saveMockUser(currentUser);

        const patientMatch = mocks.MOCK_PATIENTS.find(p => p.uid === currentUser.uid);
        if (patientMatch) {
          patientMatch.assignedIntensityLevel = nextIntensity.level;
          patientMatch.assignedReps = nextIntensity.reps;
          patientMatch.assignedSets = nextIntensity.sets;
          patientMatch.assignedHoldSec = nextIntensity.holdSec;
        }
      }

      mocks.MOCK_LOGS.unshift(newLog);
      data = newLog;
    } else if (config.url.includes('/api/messages/conversation/')) {
      data = [
        { id: 1, senderId: 'd1', receiverId: 'p1', content: "Hello! Make sure to complete your exercises today.", timestamp: '2026-05-10T10:00:00Z', isRead: true },
        { id: 2, senderId: 'p1', receiverId: 'd1', content: "Sure doctor, I'll do them shortly.", timestamp: '2026-05-10T10:05:00Z', isRead: true }
      ];
    } else if (config.url.includes('/api/messages/unread')) {
      data = { count: 1 };
    } else if (config.url.includes('/api/messages')) {
      data = { id: 99, ...body, timestamp: new Date().toISOString(), isRead: false };
    } else if (config.url.includes('/api/dashboard/doctor/stats')) {
      data = { 
        activePatients: 4, 
        averageAdherence: 81, 
        averagePainToday: 3.5, 
        needsAttentionCount: 1,
        alerts: [
          { name: 'Michael Chen', description: 'High pain level reported: 7', isHigh: true, patientId: 'p2' }
        ],
        recentActivity: [
          { title: 'James Rodriguez', desc: 'Completed daily log', time: 'Today', isAlert: false },
          { title: 'Michael Chen', desc: 'Completed daily log (High Pain)', time: 'Today', isAlert: true }
        ]
      };
    } else if (config.url.includes('/api/study/comparison')) {
      data = {};
    } else if (config.url.includes('/api/invites/generate')) {
      const currentUser = useAuthStore.getState().user;
      const str = (currentUser?.email || currentUser?.uid || 'doctor@simats.com').toLowerCase();
      let hash = 0;
      for (let i = 0; i < str.length; i++) {
        hash = (hash << 5) - hash + str.charCodeAt(i);
        hash |= 0;
      }
      const code = (Math.abs(hash) % 900000 + 100000).toString();
      data = { code, inviteCode: code };
    } else if (config.url.includes('/api/invites/verify/')) {
      data = { uid: 'd1', name: 'Dr. Sarah Wilson', email: 'doctor@simats.com' };
    }
 else if (config.url.includes('/api/reports/export/')) {
      data = new Blob(["%PDF-1.4 mock pdf content"], { type: 'application/pdf' });
    }

    if (data) {
      config.adapter = () => Promise.resolve({
        data,
        status: 200,
        statusText: 'OK',
        headers: {},
        config,
      });
    }
  }

  const token = useAuthStore.getState().token;
  if (token) {
    config.headers.Authorization = `Bearer ${token}`;
  }
  return config;
});

api.interceptors.response.use(
  (res) => res,
  (err) => {
    if (err.response?.status === 401) {
      useAuthStore.getState().logout();
      if (!window.location.pathname.includes('/login')) {
        window.location.href = '/login';
      }
    }
    return Promise.reject(err);
  }
);

export default api;
