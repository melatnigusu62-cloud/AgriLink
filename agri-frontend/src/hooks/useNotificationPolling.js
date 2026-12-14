import { useCallback, useEffect, useState } from 'react';
import { notificationApi } from '../api/otherApis';
import { useAuth } from '../context/AuthContext';

export function useNotificationPolling(intervalMs = 30000) {
  const { token, isAuthenticated } = useAuth();
  const [unreadCount, setUnreadCount] = useState(0);
  const [offline, setOffline] = useState(false);

  const refresh = useCallback(async (signal) => {
    if (!token) return;
    try {
      const data = await notificationApi.unreadCount(token, signal);
      setUnreadCount(data?.unreadCount ?? 0);
      setOffline(false);
    } catch (err) {
      if (err?.code !== 'REQUEST_ABORTED') setOffline(true);
    }
  }, [token]);

  useEffect(() => {
    if (!isAuthenticated) {
      setUnreadCount(0);
      return;
    }
    const controller = new AbortController();
    refresh(controller.signal);
    const id = setInterval(() => refresh(), intervalMs);
    return () => {
      controller.abort();
      clearInterval(id);
    };
  }, [isAuthenticated, intervalMs, refresh]);

  return { unreadCount, offline, refreshUnread: () => refresh() };
}
