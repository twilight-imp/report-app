export type NotificationKind = "REPORT_COMPLETED" | "REPORT_FAILED";

export type AppNotification = {
  id: string;
  reportId: string;
  kind: NotificationKind;
  title: string;
  message: string | null;
  read: boolean;
  createdAt: string;
};

export type UnreadNotificationsCount = {
  count: number;
};
