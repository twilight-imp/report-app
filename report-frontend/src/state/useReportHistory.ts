import { useCallback, useEffect, useRef, useState } from "react";
import { useAuth } from "../auth/AuthProvider";
import { authEnabled } from "../auth/authConfig";
import {
  archiveReport,
  downloadReportFile,
  fetchReportResult,
  fetchReportsPage,
  restoreReport,
  runReport,
  type ReportOriginFilter
} from "../infrastructure/api";
import { waitForReportTerminal } from "../lib/waitForReport";
import type { Report } from "../model";
import { isAbortError } from "./workspaceUtils";

export function useReportHistory(options: {
  activePage: string;
  scheduleReportsFilterId: string | null;
  setError: (message: string | null) => void;
}) {
  const { activePage, scheduleReportsFilterId, setError } = options;
  const auth = useAuth();
  const reportsFetchSeq = useRef(0);
  const reportsAbortRef = useRef<AbortController | null>(null);

  const [reports, setReports] = useState<Report[]>([]);
  const [reportListScope, setReportListScopeState] = useState<"active" | "archived">("active");
  const [reportPage, setReportPage] = useState(0);
  const [reportPageSize, setReportPageSizeState] = useState(10);
  const [reportsTotalElements, setReportsTotalElements] = useState(0);
  const [reportsTotalPages, setReportsTotalPages] = useState(0);
  const [reportSortOrder, setReportSortOrderState] = useState<"newest" | "oldest">("newest");
  const [reportOriginFilter, setReportOriginFilterState] = useState<ReportOriginFilter>("all");
  const [loading, setLoading] = useState(false);
  const [historyError, setHistoryError] = useState<string | null>(null);

  function setReportListScope(next: "active" | "archived") {
    setReportListScopeState(next);
    setReportPage(0);
    setHistoryError(null);
  }

  function setReportPageSize(next: number) {
    setReportPageSizeState(next);
    setReportPage(0);
  }

  const loadReports = useCallback(
    async (fetchOptions?: {
      page?: number;
      sort?: "newest" | "oldest";
      silent?: boolean;
      scheduleId?: string;
      origin?: ReportOriginFilter;
    }) => {
      reportsAbortRef.current?.abort();
      const controller = new AbortController();
      reportsAbortRef.current = controller;

      const requestId = ++reportsFetchSeq.current;
      const page = fetchOptions?.page ?? reportPage;
      const size = reportPageSize;
      const sort = fetchOptions?.sort ?? reportSortOrder;
      const silent = fetchOptions?.silent === true;
      if (!silent) {
        setLoading(true);
      }
      try {
        const scheduleId = fetchOptions?.scheduleId ?? scheduleReportsFilterId ?? undefined;
        const origin = fetchOptions?.origin ?? (scheduleId ? "all" : reportOriginFilter);
        const data = await fetchReportsPage(reportListScope, page, size, sort, {
          signal: controller.signal,
          origin: scheduleId ? undefined : origin,
          scheduleId
        });
        if (requestId !== reportsFetchSeq.current) {
          return;
        }
        setReports(Array.isArray(data.content) ? data.content : []);
        setReportsTotalElements(Number.isFinite(data.totalElements) ? data.totalElements : 0);
        setReportsTotalPages(Number.isFinite(data.totalPages) ? data.totalPages : 0);
        if (fetchOptions?.page !== undefined) {
          setReportPage(fetchOptions.page);
        }
        if (!silent) {
          setError(null);
          setHistoryError(null);
        }
      } catch (loadError) {
        if (isAbortError(loadError)) {
          return;
        }
        if (requestId === reportsFetchSeq.current) {
          setError((loadError as Error).message);
        }
      } finally {
        if (requestId === reportsFetchSeq.current && !silent) {
          setLoading(false);
        }
      }
    },
    [reportListScope, reportPage, reportPageSize, reportSortOrder, reportOriginFilter, scheduleReportsFilterId, setError]
  );

  function setReportOriginFilter(next: ReportOriginFilter) {
    setReportOriginFilterState(next);
    setReportPage(0);
  }

  function toggleReportSortOrder() {
    const next = reportSortOrder === "newest" ? "oldest" : "newest";
    setReportSortOrderState(next);
    setReportPage(0);
    void loadReports({ page: 0, sort: next });
  }

  useEffect(() => {
    return () => {
      reportsAbortRef.current?.abort();
    };
  }, []);

  useEffect(() => {
    if (authEnabled && (!auth.ready || !auth.authenticated)) {
      return;
    }
    if (activePage !== "history" && activePage !== "scheduleReports") {
      return;
    }
    void loadReports();
  }, [
    loadReports,
    auth.ready,
    auth.authenticated,
    activePage,
    reportListScope,
    reportPage,
    reportPageSize,
    reportSortOrder,
    reportOriginFilter,
    scheduleReportsFilterId
  ]);

  useEffect(() => {
    const hasPending = reports.some(
      (report) => report.status === "IN_PROGRESS" || report.status === "CREATED"
    );
    if (!hasPending) {
      return;
    }
    const timer = window.setInterval(() => {
      void loadReports({ silent: true });
    }, 5000);
    return () => window.clearInterval(timer);
  }, [reports, activePage, loadReports]);

  async function handleRetryReport(reportId: string) {
    setLoading(true);
    setHistoryError(null);
    try {
      await runReport(reportId);
      const finished = await waitForReportTerminal(reportId, { intervalMs: 2000 });
      await loadReports({ silent: true });
      if (finished.status === "FAILED") {
        setHistoryError(
          finished.statusRu?.trim() ||
            "Не удалось сформировать отчет. Проверьте период, диаграммы и доступность сервисов"
        );
        return;
      }
      setHistoryError(null);
    } catch (retryError) {
      setHistoryError((retryError as Error).message);
    } finally {
      setLoading(false);
    }
  }

  async function handleViewResult(reportId: string) {
    setLoading(true);
    setHistoryError(null);
    try {
      const result = await fetchReportResult(reportId);
      if (!result.files.length) {
        setHistoryError(
          "Файл отчета пока не готов. Дождитесь завершения генерации или запустите формирование снова"
        );
        return;
      }
      const latest = [...result.files].sort(
        (a, b) => new Date(b.createdAt).getTime() - new Date(a.createdAt).getTime()
      )[0];
      await downloadReportFile(reportId, latest.fileId, latest.fileName);
      setHistoryError(null);
    } catch (resultError) {
      setHistoryError((resultError as Error).message);
    } finally {
      setLoading(false);
    }
  }

  async function toggleReportArchive(reportId: string, archived: boolean) {
    setLoading(true);
    setError(null);
    try {
      if (archived) {
        await restoreReport(reportId);
      } else {
        await archiveReport(reportId);
      }
      await loadReports();
    } catch (archiveError) {
      setError((archiveError as Error).message);
    } finally {
      setLoading(false);
    }
  }

  return {
    reports,
    reportListScope,
    setReportListScope,
    reportPage,
    setReportPage,
    reportPageSize,
    setReportPageSize,
    reportsTotalElements,
    reportsTotalPages,
    reportSortOrder,
    toggleReportSortOrder,
    reportOriginFilter,
    setReportOriginFilter,
    loadReports,
    loading,
    setLoading,
    historyError,
    clearHistoryError: () => setHistoryError(null),
    handleRetryReport,
    handleViewResult,
    toggleReportArchive
  };
}
