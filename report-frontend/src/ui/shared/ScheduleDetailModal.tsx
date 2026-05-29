import { Pencil, X } from "lucide-react";
import type { ReportSchedule } from "../../model/reportSchedule";

type ScheduleDetailModalProps = {
  schedule: ReportSchedule;
  onClose: () => void;
  onViewReports: () => void;
  onEdit?: (schedule: ReportSchedule) => void;
};

export function ScheduleDetailModal({
  schedule,
  onClose,
  onViewReports,
  onEdit
}: ScheduleDetailModalProps) {
  return (
    <div className="modal-backdrop" role="presentation" onClick={onClose}>
      <div
        className="modal-card schedule-detail-modal"
        role="dialog"
        aria-labelledby="schedule-detail-title"
        onClick={(event) => event.stopPropagation()}
      >
        <header className="modal-card__head">
          <h2 id="schedule-detail-title">Подробная информация</h2>
          <button type="button" className="icon-btn" onClick={onClose} aria-label="Закрыть">
            <X size={20} aria-hidden />
          </button>
        </header>
        <dl className="schedule-detail-modal__body">
          <div>
            <dt>Название</dt>
            <dd>{schedule.name}</dd>
          </div>
          <div>
            <dt>Формат</dt>
            <dd>{schedule.outputFormatRu}</dd>
          </div>
          <div>
            <dt>Периодичность</dt>
            <dd>{schedule.frequencyRu}</dd>
          </div>
          <div>
            <dt>Срок формирования</dt>
            <dd>{schedule.periodOffsetDescriptionRu}</dd>
          </div>
          <div>
            <dt>Выбранные диаграммы</dt>
            <dd>
              <ul>
                {schedule.chartTemplateNames.length > 0 ? (
                  schedule.chartTemplateNames.map((name) => <li key={name}>{name}</li>)
                ) : (
                  <li>—</li>
                )}
              </ul>
            </dd>
          </div>
        </dl>
        <footer className="schedule-detail-modal__footer schedule-detail-modal__footer--actions">
          {!schedule.archived && onEdit && (
            <button
              type="button"
              className="btn btn--ghost schedule-detail-modal__edit-btn"
              onClick={() => {
                onClose();
                onEdit(schedule);
              }}
            >
              <Pencil size={16} aria-hidden />
              Редактировать
            </button>
          )}
          <button type="button" className="btn btn--primary" onClick={onViewReports}>
            Созданные отчёты
          </button>
        </footer>
      </div>
    </div>
  );
}
