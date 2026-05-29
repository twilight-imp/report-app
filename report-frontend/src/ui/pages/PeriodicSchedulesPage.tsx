import {

  Archive,

  ClipboardList,

  Info,

  List,
  Pencil,

  RefreshCw,

  RotateCcw,

  SortAsc,

  SortDesc

} from "lucide-react";

import type { ReportSchedule } from "../../model/reportSchedule";

import { PaginationBar } from "../shared/PaginationBar";

import { ReportFormatIcon } from "../shared/ReportFormatIcon";



export type PeriodicSchedulesPageProps = {

  schedules: ReportSchedule[];

  scope: "active" | "archived";

  loading: boolean;

  error: string | null;

  page: number;

  pageSize: number;

  totalElements: number;

  totalPages: number;

  sortOrder?: "newest" | "oldest";

  onScopeChange: (scope: "active" | "archived") => void;

  onRefresh: () => void;

  onToggleSort: () => void;

  onPageChange: (page: number) => void;

  onPageSizeChange: (size: number) => void;

  onOpenDetail: (scheduleId: string) => void;

  onArchiveToggle: (schedule: ReportSchedule) => void;

  onViewReports: (scheduleId: string) => void;

  onEdit?: (schedule: ReportSchedule) => void;

};



function formatDate(iso: string | null | undefined): string {

  if (!iso) {

    return "—";

  }

  const date = new Date(iso);

  if (Number.isNaN(date.getTime())) {

    return "—";

  }

  return date.toLocaleDateString("ru-RU");

}



export function PeriodicSchedulesPage({

  schedules,

  scope,

  loading,

  error,

  page,

  pageSize,

  totalElements,

  totalPages,

  sortOrder = "newest",

  onScopeChange,

  onRefresh,

  onToggleSort,

  onPageChange,

  onPageSizeChange,

  onOpenDetail,

  onArchiveToggle,

  onViewReports,

  onEdit

}: PeriodicSchedulesPageProps) {

  return (

    <section className="card card--surface history-panel">

      <header className="history-panel__head">

        <h2 className="section-title">Настроенные периодические отчёты</h2>

        <div className="tabs tabs--segmented tabs--compact" role="tablist" aria-label="Состав списка">

          <button

            type="button"

            role="tab"

            aria-selected={scope === "active"}

            className={`tab-btn ${scope === "active" ? "active" : ""}`}

            onClick={() => onScopeChange("active")}

            disabled={loading}

          >

            <ClipboardList size={14} aria-hidden />

            Активные

          </button>

          <button

            type="button"

            role="tab"

            aria-selected={scope === "archived"}

            className={`tab-btn ${scope === "archived" ? "active" : ""}`}

            onClick={() => onScopeChange("archived")}

            disabled={loading}

          >

            <Archive size={14} aria-hidden />

            Архив

          </button>

        </div>

      </header>



      <div className="history-panel__toolbar">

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

        <button

          type="button"

          className="icon-plain icon-plain--active"

          title={sortOrder === "newest" ? "Сначала новые" : "Сначала старые"}

          aria-label={sortOrder === "newest" ? "Сортировка: сначала новые" : "Сортировка: сначала старые"}

          onClick={onToggleSort}

          disabled={loading}

        >

          {sortOrder === "newest" ? <SortDesc size={18} aria-hidden /> : <SortAsc size={18} aria-hidden />}

        </button>

      </div>



      {error && <p className="error">{error}</p>}



      <div className={`report-list-wrap ${loading ? "report-list-wrap--loading" : ""}`}>

        {!schedules.length && !loading && (

          <p className="history-panel__empty">Нет шаблонов в этом разделе.</p>

        )}



        <ul className="report-list">

          {schedules.map((schedule) => (

            <li key={schedule.id} className="report-card report-card--history">

              <div className="report-card__top">

                <h3 className="report-card__title">{schedule.name}</h3>

                <button

                  type="button"

                  className="icon-plain"

                  title="Подробнее"

                  aria-label="Подробнее"

                  onClick={() => onOpenDetail(schedule.id)}

                >

                  <Info size={18} aria-hidden />

                </button>

              </div>

              <div className="report-card__body">

                <span className="report-card__detail">

                  Дата создания: {formatDate(schedule.createdAt)}

                </span>

                <span className="report-card__detail">Периодичность: {schedule.frequencyRu}</span>

                <span className="report-card__format">

                  <ReportFormatIcon format={schedule.outputFormat} />

                  <span>{schedule.outputFormat}</span>

                </span>

                <div className="report-card__actions">

                  {scope === "active" && onEdit && (
                    <button
                      type="button"
                      className="icon-plain"
                      title="Редактировать шаблон"
                      aria-label="Редактировать шаблон"
                      onClick={() => onEdit(schedule)}
                      disabled={loading}
                    >
                      <Pencil size={18} aria-hidden />
                    </button>
                  )}

                  <button

                    type="button"

                    className="icon-plain"

                    title="Отчёты по шаблону"

                    aria-label="Отчёты по шаблону"

                    onClick={() => onViewReports(schedule.id)}

                    disabled={loading}

                  >

                    <List size={18} aria-hidden />

                  </button>

                  <button

                    type="button"

                    className="icon-plain"

                    title={scope === "archived" ? "Восстановить" : "В архив"}

                    aria-label={scope === "archived" ? "Восстановить" : "В архив"}

                    onClick={() => onArchiveToggle(schedule)}

                    disabled={loading}

                  >

                    {scope === "archived" ? (

                      <RotateCcw size={18} aria-hidden />

                    ) : (

                      <Archive size={18} aria-hidden />

                    )}

                  </button>

                </div>

              </div>

            </li>

          ))}

        </ul>

      </div>



      <PaginationBar

        page={page}

        pageSize={pageSize}

        totalPages={totalPages}

        totalElements={totalElements}

        loading={loading}

        onPageChange={onPageChange}

        onPageSizeChange={onPageSizeChange}

      />

    </section>

  );

}

