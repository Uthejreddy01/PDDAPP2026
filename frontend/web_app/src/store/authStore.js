import { create } from 'zustand';
import { persist, createJSONStorage } from 'zustand/middleware';

const normalizeUser = (user) => {
  if (!user) return null;
  const uid = user.uid || user.id || '';
  const id = user.id || user.uid || '';
  const doctorId = user.doctorId || user.linkedDoctorId || '';
  const linkedDoctorId = user.doctorId || user.linkedDoctorId || '';
  const caretakerId = user.caretakerId || user.linkedCaretakerId || '';
  const linkedCaretakerId = user.caretakerId || user.linkedCaretakerId || '';
  const patientId = user.patientId || user.linkedPatientId || '';
  const linkedPatientId = user.linkedPatientId || user.patientId || '';
  const isOnboarded = user.isOnboarded ?? true;

  return {
    ...user,
    uid,
    id,
    doctorId,
    linkedDoctorId,
    caretakerId,
    linkedCaretakerId,
    patientId,
    linkedPatientId,
    isOnboarded,
  };
};

export const useAuthStore = create(
  persist(
    (set) => ({
      user: null,
      token: null,
      setAuth: (user, token) => set({ user: normalizeUser(user), token }),
      updateUser: (updates) => set((s) => ({
        user: normalizeUser(s.user ? { ...s.user, ...updates, isOnboarded: s.user.isOnboarded || updates?.isOnboarded || true } : null)
      })),
      logout: () => set({ user: null, token: null }),
    }),
    {
      name: 'oral-rehab-auth',
      storage: createJSONStorage(() => localStorage),
    }
  )
);
