import { useCallback, useEffect, useRef, useState } from "react";
import {
  archiveReportSchedule,
  fetchReportSchedule,
  fetchReportSchedulesPage,
  restoreReportSchedule
} from "../infrastructure/api";
import type { ReportSchedule } from "../model/reportSchedule";
import { isAbortError } from "./workspaceUtils";

export function usePeriodicSchedules(activePage: string) {
  const [schedules, setSchedules] = useState<ReportSchedule[]>([]);
  const [scope, setScope] = useState<"active" | "archived">("active");
  const [page, setPage] = useState(0);
  const [pageSize, setPageSize] = useState(5);
  const [totalElements, setTotalElements] = useState(0);
  const [totalPages, setTotalPages] = useState(0);
  const [sortOrder, setSortOrder] = useState<"newest" | "oldest">("newest");
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState<string | null>(null);
  const [detailSchedule, setDetailSchedule] = useState<ReportSchedule | null>(null);
  const fetchSeq = useRef(0);

  const loadSchedules = useCallback(
    async (options?: { page?: number; silent?: boolean }) => {
      const requestId = ++fetchSeq.current;
      const targetPage = options?.page ?? page;
      if (!options?.silent) {
        setLoading(true);
      }
      try {
        const data = await fetchReportSchedulesPage(scope, targetPage, pageSize, sortOrder);
        if (requestId !== fetchSeq.current) {
          return;
        }
        setSchedules(data.content);
        setTotalElements(data.totalElements);
        setTotalPages(data.totalPages);
        if (options?.page !== undefined) {
          setPage(options.page);
        }
        setError(null);
      } catch (loadError) {
        if (isAbortError(loadError)) {
          return;
        }
        setError(loadError instanceof Error ? loadError.message : "Не удалось загрузить шаблоны");
      } finally {
        if (requestId === fetchSeq.current && !options?.silent) {
          setLoading(false);
        }
      }
    },
    [page, pageSize, scope, sortOrder]
  );

  useEffect(() => {
    if (activePage !== "schedules") {
      return;
    }
    void loadSchedules();
  }, [activePage, loadSchedules]);

  async function openDetail(scheduleId: string) {
    try {
      const detail = await fetchReportSchedule(scheduleId);
      setDetailSchedule(detail);
    } catch (detailError) {
      setError(detailError instanceof Error ? detailError.message : "Не удалось открыть карточку");
    }
  }

  async function toggleArchive(schedule: ReportSchedule) {
    try {
      if (schedule.archived) {
        await restoreReportSchedule(schedule.id);
      } else {
        await archiveReportSchedule(schedule.id);
      }
      await loadSchedules({ silent: true });
    } catch (archiveError) {
      setError(archiveError instanceof Error ? archiveError.message : "Не удалось изменить архив");
    }
  }

  function setScopeAndReset(next: "active" | "archived") {
    setScope(next);
    setPage(0);
  }

  function toggleSortOrder() {
    setSortOrder((current) => (current === "newest" ? "oldest" : "newest"));
    setPage(0);
  }

  return {
    schedules,
    scope,
    setScope: setScopeAndReset,
    page,
    setPage,
    pageSize,
    setPageSize,
    totalElements,
    totalPages,
    sortOrder,
    toggleSortOrder,
    loading,
    error,
    setError,
    loadSchedules,
    detailSchedule,
    setDetailSchedule,
    openDetail,
    toggleArchive
  };
}
