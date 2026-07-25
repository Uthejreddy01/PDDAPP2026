import { useQuery } from '@tanstack/react-query';
import { dashboardApi } from '../api/shared.api';
import { logApi } from '../api/log.api';
import { messageApi } from '../api/shared.api';

export const useDoctorStats = () =>
  useQuery({
    queryKey: ['doctor-stats'],
    queryFn: dashboardApi.getDoctorStats,
    refetchInterval: 60000,
  });

export const usePatientLogs = (userId) =>
  useQuery({
    queryKey: ['logs', userId],
    queryFn: () => logApi.getLogsForUser(userId),
    enabled: !!userId,
  });

export const useUnreadMessages = () =>
  useQuery({
    queryKey: ['messages-unread'],
    queryFn: messageApi.getUnread,
    refetchInterval: 15000,
  });

export const useConversation = (userId) =>
  useQuery({
    queryKey: ['conversation', userId],
    queryFn: () => messageApi.getConversation(userId),
    enabled: !!userId,
    refetchInterval: 10000,
  });
