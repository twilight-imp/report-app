import { useCallback, useEffect, useRef, useState } from "react";
import { authEnabled } from "../auth/authConfig";
import { useAuth } from "../auth/AuthProvider";
import {
  fetchUnreadNotifications,
  fetchUnreadNotificationsCount,
  markAllNotificationsRead,
  markNotificationRead
} from "../infrastructure/api";
import type { AppNotification } from "../model/notification";

const POLL_INTERVAL_MS = 25_000;
const FAST_POLL_INTERVAL_MS = 5_000;
const FAST_POLL_DURATION_MS = 3 * 60_000;

export function useNotifications() {
  const auth = useAuth();
  const [items, setItems] = useState<AppNotification[]>([]);
  const [unreadCount, setUnreadCount] = useState(0);
  const [loading, setLoading] = useState(false);
  const [open, setOpen] = useState(false);
  const mountedRef = useRef(true);
  const fastPollUntilRef = useRef(0);

  const canLoad = !authEnabled || (auth.ready && auth.authenticated);

  const refresh = useCallback(async () => {
    if (!canLoad) {
      return;
    }
    try {
      const [list, countPayload] = await Promise.all([
        fetchUnreadNotifications(20),
        fetchUnreadNotificationsCount()
      ]);
      if (!mountedRef.current) {
        return;
      }
      setItems(list);
      setUnreadCount(countPayload.count);
    } catch (error) {
      if (import.meta.env.DEV) {
        console.warn("Не удалось загрузить уведомления", error);
      }
    }
  }, [canLoad]);

  const refreshWithSpinner = useCallback(async () => {
    if (!canLoad) {
      return;
    }
    setLoading(true);
    try {
      await refresh();
    } finally {
      if (mountedRef.current) {
        setLoading(false);
      }
    }
  }, [canLoad, refresh]);

  useEffect(() => {
    mountedRef.current = true;
    return () => {
      mountedRef.current = false;
    };
  }, []);

  useEffect(() => {
    if (!canLoad) {
      return;
    }
    void refreshWithSpinner();
  }, [canLoad, refreshWithSpinner]);

  useEffect(() => {
    if (!canLoad || typeof document === "undefined") {
      return;
    }
    function onVisibility() {
      if (document.visibilityState === "visible") {
        void refresh();
      }
    }
    document.addEventListener("visibilitychange", onVisibility);
    const slowTimer = window.setInterval(() => {
      if (document.visibilityState === "visible" && Date.now() >= fastPollUntilRef.current) {
        void refresh();
      }
    }, POLL_INTERVAL_MS);
    return () => {
      document.removeEventListener("visibilitychange", onVisibility);
      window.clearInterval(slowTimer);
    };
  }, [canLoad, refresh]);

  const markRead = useCallback(
    async (notificationId: string) => {
      await markNotificationRead(notificationId);
      setItems((prev) => prev.filter((item) => item.id !== notificationId));
      setUnreadCount((prev) => Math.max(0, prev - 1));
    },
    []
  );

  const markAllRead = useCallback(async () => {
    await markAllNotificationsRead();
    setItems([]);
    setUnreadCount(0);
  }, []);

  const boostPolling = useCallback(() => {
    fastPollUntilRef.current = Date.now() + FAST_POLL_DURATION_MS;
    void refresh();
    window.setTimeout(() => {
      if (mountedRef.current) {
        void refresh();
      }
    }, 1200);
    window.setTimeout(() => {
      if (mountedRef.current) {
        void refresh();
      }
    }, 3500);
  }, [refresh]);

  useEffect(() => {
    if (!canLoad || typeof document === "undefined") {
      return;
    }
    const timer = window.setInterval(() => {
      if (document.visibilityState !== "visible") {
        return;
      }
      if (Date.now() < fastPollUntilRef.current) {
        void refresh();
      }
    }, FAST_POLL_INTERVAL_MS);
    return () => window.clearInterval(timer);
  }, [canLoad, refresh]);

  return {
    items,
    unreadCount,
    loading,
    open,
    setOpen,
    refresh,
    boostPolling,
    markRead,
    markAllRead
  };
}
