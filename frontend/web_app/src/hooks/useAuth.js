import { useMutation, useQuery } from '@tanstack/react-query';
import { authApi } from '../api/auth.api';
import { userApi } from '../api/user.api';
import { useAuthStore } from '../store/authStore';
import { useNavigate } from 'react-router-dom';

export const useLogin = () => {
  const setAuth = useAuthStore((state) => state.setAuth);
  const navigate = useNavigate();

  return useMutation({
    mutationFn: authApi.login,
    onSuccess: (data) => {
      setAuth(data.user, data.token);
      if (data.user.role === 'patient' && !data.user.isOnboarded) {
        navigate('/onboarding/details');
      } else {
        navigate(`/${data.user.role}/dashboard`);
      }
    },
  });
};

export const useRegister = () => {
  const setAuth = useAuthStore((state) => state.setAuth);
  const navigate = useNavigate();

  return useMutation({
    mutationFn: authApi.register,
    onSuccess: (data) => {
      setAuth(data.user, data.token);
      if (data.user.role === 'patient') {
        navigate('/onboarding/details');
      } else {
        navigate(`/${data.user.role}/dashboard`);
      }
    },
  });
};

export const useSyncProfile = () => {
  const token = useAuthStore((state) => state.token);
  const updateUser = useAuthStore((state) => state.updateUser);

  return useQuery({
    queryKey: ['user-me'],
    queryFn: async () => {
      try {
        const freshUser = await userApi.getMe();
        if (freshUser) {
          updateUser(freshUser);
        }
        return freshUser;
      } catch (err) {
        return null;
      }
    },
    enabled: !!token,
    refetchInterval: 10000,
    staleTime: 5000,
  });
};
