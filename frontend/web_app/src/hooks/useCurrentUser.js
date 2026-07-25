import { useQuery } from '@tanstack/react-query';
import { userApi } from '../api/user.api';
import { useAuthStore } from '../store/authStore';

export const useCurrentUser = () => {
  const { user: storedUser, token } = useAuthStore();
  
  return useQuery({
    queryKey: ['me'],
    queryFn: userApi.getMe,
    enabled: !!token,
    initialData: storedUser,
    staleTime: 60000,
  });
};
