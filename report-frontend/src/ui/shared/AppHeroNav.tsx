import { CalendarClock, History } from "lucide-react";
import type { ReactNode } from "react";
import { CreateNavMenu } from "./CreateNavMenu";

export type AppPage = "history" | "schedules" | "scheduleReports" | "create" | "createSchedule";

type AppHeroNavProps = {
  activePage: AppPage;
  createNavActive: boolean;
  onNewReport: () => void;
  onNewSchedule: () => void;
  onSchedules: () => void;
  onHistory: () => void;
  accountSlot?: ReactNode;
};

export function AppHeroNav({
  activePage,
  createNavActive,
  onNewReport,
  onNewSchedule,
  onSchedules,
  onHistory,
  accountSlot
}: AppHeroNavProps) {
  const schedulesActive = activePage === "schedules";
  const historyActive = activePage === "history" || activePage === "scheduleReports";

  return (
    <nav className="app-hero__nav" aria-label="Разделы приложения">
      <div className="app-hero__nav-group">
        <CreateNavMenu
          active={createNavActive}
          onNewReport={onNewReport}
          onNewSchedule={onNewSchedule}
        />
        <div className="app-hero__nav-segments" role="group" aria-label="Разделы">
          <button
            type="button"
            className={`app-hero__segment${schedulesActive ? " app-hero__segment--active" : ""}`}
            aria-current={schedulesActive ? "page" : undefined}
            onClick={onSchedules}
          >
            <CalendarClock size={16} strokeWidth={1.9} aria-hidden />
            <span className="app-hero__segment-label">Периодические</span>
          </button>
          <button
            type="button"
            className={`app-hero__segment${historyActive ? " app-hero__segment--active" : ""}`}
            aria-current={historyActive ? "page" : undefined}
            onClick={onHistory}
          >
            <History size={16} strokeWidth={1.9} aria-hidden />
            <span className="app-hero__segment-label">История</span>
          </button>
        </div>
      </div>
      {accountSlot}
    </nav>
  );
}
