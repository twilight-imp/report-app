import {
  Archive,
  ArrowLeft,
  CheckCircle2,
  ClipboardList,
  Clock3,
  Download,
  Loader2,
  Play,
  RefreshCw,
  RotateCcw,
  SortAsc,
  SortDesc,
  XCircle
} from "lucide-react";
import type { ReportOriginFilter } from "../../infrastructure/api";
import {
  formatInstantAsLocalDate,
  formatReportDate,
  reportFormatLabel,
  canRetryReportGeneration,
  reportStatusLabel
} from "../../lib/reportPresentation";
import type { Report, ReportStatus } from "../../model";
import { PaginationBar } from "../shared/PaginationBar";
import { ReportFormatIcon } from "../shared/ReportFormatIcon";
import { ReportOriginFilterPopover } from "../shared/ReportOriginFilterPopover";

export type ReportHistorySectionProps = {
  historyError?: string | null;
  onDismissHistoryError?: () => void;
  reports: Report[];
  reportListScope: "active" | "archived";
  reportSortOrder: "newest" | "oldest";
  reportOriginFilter?: ReportOriginFilter;
  onOriginFilterChange?: (origin: ReportOriginFilter) => void;
  title?: string;
  onBack?: () => void;
  hideOriginFilter?: boolean;
  loading: boolean;
  reportPage: number;
  reportPageSize: number;
  reportsTotalElements: number;
  reportsTotalPages: number;
  onScopeChange: (scope: "active" | "archived") => void;
  onToggleSortOrder: () => void;
  onPageChange: (page: number) => void;
  onPageSizeChange: (size: number) => void;
  onRefresh: () => void;
  onDownload: (reportId: string) => void;
  onRetry: (reportId: string) => void;
  onArchiveToggle: (reportId: string, archived: boolean) => void;
  highlightReportId?: string | null;
};

function ReportStatusBadge({ status }: { status: ReportStatus }) {
  if (status === "COMPLETED") {
    return <CheckCircle2 size={16} className="report-card__status-icon report-card__status-icon--ok" aria-hidden />;
  }
  if (status === "FAILED") {
    return <XCircle size={15} className="report-card__status-icon report-card__status-icon--fail" aria-hidden />;
  }
  if (status === "IN_PROGRESS") {
    return <Loader2 size={15} className="report-card__status-icon spin" aria-hidden />;
  }
  return <Clock3 size={15} className="report-card__status-icon" aria-hidden />;
}

export function ReportHistorySection({
  historyError,
  onDismissHistoryError,
  reports = [],
  reportListScope,
  reportSortOrder,
  reportOriginFilter = "all",
  onOriginFilterChange,
  title = "История отчетов",
  onBack,
  hideOriginFilter = false,
  loading,
  reportPage,
  reportPageSize,
  reportsTotalElements = 0,
  reportsTotalPages = 0,
  onScopeChange,
  onToggleSortOrder,
  onPageChange,
  onPageSizeChange,
  onRefresh,
  onDownload,
  onRetry,
  onArchiveToggle,
  highlightReportId = null
}: ReportHistorySectionProps) {
  return (
    <section className="card card--surface history-panel">
      <header className={`history-panel__head${onBack ? " history-panel__head--with-back" : ""}`}>
        <div className="history-panel__title-block">
          {onBack && (
            <button
              type="button"
              className="icon-plain history-panel__back"
              title="Назад к шаблонам"
              aria-label="Назад к периодическим шаблонам"
              onClick={onBack}
            >
              <ArrowLeft size={20} aria-hidden />
            </button>
          )}
          <h2 className="section-title">{title}</h2>
        </div>
        <div className="tabs tabs--segmented tabs--compact" role="tablist" aria-label="Состав списка">
          <button
            type="button"
            role="tab"
            aria-selected={reportListScope === "active"}
            className={`tab-btn ${reportListScope === "active" ? "active" : ""}`}
            onClick={() => onScopeChange("active")}
            disabled={loading}
          >
            <ClipboardList size={14} aria-hidden />
            Активные
          </button>
          <button
            type="button"
            role="tab"
            aria-selected={reportListScope === "archived"}
            className={`tab-btn ${reportListScope === "archived" ? "active" : ""}`}
            onClick={() => onScopeChange("archived")}
            disabled={loading}
          >
            <Archive size={14} aria-hidden />
            Архив
          </button>
        </div>
      </header>

      {historyError && (
        <p className="error history-panel__error" role="alert">
          {historyError}
          {onDismissHistoryError && (
            <button type="button" className="history-panel__error-dismiss" onClick={onDismissHistoryError}>
              Закрыть
            </button>
          )}
        </p>
      )}

      <div className="history-panel__toolbar">
        <div className="history-panel__toolbar-start">
          <button
            type="button"
            className="icon-plain"
            title="Обновить список"
            aria-label="Обновить список"
            disabled={loading}
            onClick={() => void onRefresh()}
          >
            <RefreshCw size={18} className={loading ? "spin" : ""} aria-hidden />
          </button>
        </div>
        <div className="history-panel__toolbar-end">
          <button
            type="button"
            className="icon-plain icon-plain--active"
            title={
              reportSortOrder === "newest"
                ? "Сначала новые (нажмите для старых)"
                : "Сначала старые (нажмите для новых)"
            }
            aria-label={
              reportSortOrder === "newest" ? "Сортировка: сначала новые" : "Сортировка: сначала старые"
            }
            onClick={onToggleSortOrder}
            disabled={loading}
          >
            {reportSortOrder === "newest" ? (
              <SortDesc size={18} aria-hidden />
            ) : (
              <SortAsc size={18} aria-hidden />
            )}
          </button>
          {!hideOriginFilter && onOriginFilterChange && (
            <ReportOriginFilterPopover
              value={reportOriginFilter}
              disabled={loading}
              onChange={onOriginFilterChange}
            />
          )}
        </div>
      </div>

      <div className={`report-list-wrap ${loading ? "report-list-wrap--loading" : ""}`}>
        {!reports.length && !loading && (
          <div className="empty-state">
            <p className="empty-state__title">Пока нет отчетов</p>
            <p className="empty-state__hint">Создайте первый отчет – кнопка «Новый отчет» в шапке</p>
          </div>
        )}

        <ul className="report-list">
          {reports.map((report) => {
            const createdLabel = report.createdAt
              ? formatInstantAsLocalDate(report.createdAt)
              : report.startedAt
                ? formatInstantAsLocalDate(report.startedAt)
                : null;

            return (
              <li
                key={report.id}
                className={`report-card report-card--history${
                  highlightReportId === report.id ? " report-card--highlight" : ""
                }`}
              >
                <div className="report-card__top">
                  <h3 className="report-card__title">
                    {report.reportName}
                    {report.scheduled && <span className="report-card__badge">Авто</span>}
                  </h3>
                  <span className="report-card__status">
                    <span>{reportStatusLabel(report)}</span>
                    <ReportStatusBadge status={report.status} />
                  </span>
                </div>
                <div className="report-card__body">
                  {createdLabel && <span className="report-card__detail">Дата создания: {createdLabel}</span>}
                  <span className="report-card__detail">
                    Период: {formatReportDate(report.periodFrom)} – {formatReportDate(report.periodTo)}
                  </span>
                  <span className="report-card__format">
                    <ReportFormatIcon format={report.outputFormat} />
                    <span>{reportFormatLabel(report.outputFormat)}</span>
                  </span>
                  <div className="report-card__actions">
                    {canRetryReportGeneration(report.status) && (
                      <button
                        type="button"
                        className="icon-plain"
                        title="Запустить формирование"
                        aria-label="Запустить формирование"
                        onClick={() => void onRetry(report.id)}
                        disabled={loading}
                      >
                        <Play size={18} aria-hidden />
                      </button>
                    )}
                    <button
                      type="button"
                      className="icon-plain"
                      title="Скачать"
                      aria-label="Скачать"
                      onClick={() => void onDownload(report.id)}
                      disabled={loading || report.status !== "COMPLETED"}
                    >
                      <Download size={18} aria-hidden />
                    </button>
                    <button
                      type="button"
                      className="icon-plain"
                      title={reportListScope === "archived" ? "Восстановить" : "В архив"}
                      aria-label={reportListScope === "archived" ? "Восстановить" : "В архив"}
                      onClick={() => void onArchiveToggle(report.id, report.archived)}
                      disabled={loading}
                    >
                      {reportListScope === "archived" ? (
                        <RotateCcw size={18} aria-hidden />
                      ) : (
                        <Archive size={18} aria-hidden />
                      )}
                    </button>
                  </div>
                </div>
              </li>
            );
          })}
        </ul>
      </div>

      <PaginationBar
        page={reportPage}
        totalPages={reportsTotalPages}
        totalElements={reportsTotalElements}
        pageSize={reportPageSize}
        loading={loading}
        onPageChange={onPageChange}
        onPageSizeChange={onPageSizeChange}
      />
    </section>
  );
}
