import { Bell, CheckCheck, Loader2 } from "lucide-react";
import { useEffect, useRef } from "react";
import type { AppNotification } from "../../model/notification";

type NotificationBellProps = {
  items: AppNotification[];
  unreadCount: number;
  loading: boolean;
  open: boolean;
  onOpenChange: (open: boolean) => void;
  onRefresh: () => void;
  onMarkRead: (notificationId: string) => void;
  onMarkAllRead: () => void;
  onOpenReport: (reportId: string) => void;
};

function formatWhen(iso: string): string {
  const date = new Date(iso);
  if (Number.isNaN(date.getTime())) {
    return "";
  }
  return date.toLocaleString("ru-RU", {
    day: "2-digit",
    month: "2-digit",
    hour: "2-digit",
    minute: "2-digit"
  });
}

export function NotificationBell({
  items,
  unreadCount,
  loading,
  open,
  onOpenChange,
  onRefresh,
  onMarkRead,
  onMarkAllRead,
  onOpenReport
}: NotificationBellProps) {
  const rootRef = useRef<HTMLDivElement>(null);

  useEffect(() => {
    function handleClickOutside(event: MouseEvent) {
      if (rootRef.current && !rootRef.current.contains(event.target as Node)) {
        onOpenChange(false);
      }
    }
    document.addEventListener("mousedown", handleClickOutside);
    return () => document.removeEventListener("mousedown", handleClickOutside);
  }, [onOpenChange]);

  async function handleItemClick(notification: AppNotification) {
    await onMarkRead(notification.id);
    onOpenChange(false);
    onOpenReport(notification.reportId);
  }

  return (
    <div className="notification-bell" ref={rootRef}>
      <button
        type="button"
        className="notification-bell__trigger"
        aria-label="Уведомления"
        aria-expanded={open}
        aria-haspopup="menu"
        onClick={() => {
          const next = !open;
          onOpenChange(next);
          if (next) {
            void onRefresh();
          }
        }}
      >
        <Bell size={18} strokeWidth={1.9} aria-hidden />
        {unreadCount > 0 && (
          <span className="notification-bell__badge" aria-hidden>
            {unreadCount > 99 ? "99+" : unreadCount}
          </span>
        )}
      </button>

      {open && (
        <div className="notification-bell__panel" role="menu" aria-label="Уведомления">
          <div className="notification-bell__head">
            <span className="notification-bell__title">Уведомления</span>
            {items.length > 0 && (
              <button
                type="button"
                className="notification-bell__mark-all"
                onClick={() => void onMarkAllRead()}
              >
                <CheckCheck size={14} aria-hidden />
                Прочитать все
              </button>
            )}
          </div>

          {loading && items.length === 0 && (
            <p className="notification-bell__empty">
              <Loader2 size={16} className="spin" aria-hidden /> Загрузка…
            </p>
          )}

          {!loading && items.length === 0 && (
            <p className="notification-bell__empty">Нет новых уведомлений</p>
          )}

          <ul className="notification-bell__list">
            {items.map((item) => (
              <li key={item.id}>
                <button
                  type="button"
                  role="menuitem"
                  className={`notification-bell__item notification-bell__item--${item.kind === "REPORT_FAILED" ? "fail" : "ok"}`}
                  onClick={() => void handleItemClick(item)}
                >
                  <span className="notification-bell__item-title">{item.title}</span>
                  {item.message && (
                    <span className="notification-bell__item-message">{item.message}</span>
                  )}
                  <span className="notification-bell__item-time">{formatWhen(item.createdAt)}</span>
                </button>
              </li>
            ))}
          </ul>
        </div>
      )}
    </div>
  );
}
