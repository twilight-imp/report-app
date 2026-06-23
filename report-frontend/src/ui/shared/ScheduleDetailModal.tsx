import { X } from "lucide-react";
import type { ReportSchedule } from "../../model/reportSchedule";

type ScheduleDetailModalProps = {
  schedule: ReportSchedule;
  onClose: () => void;
};

export function ScheduleDetailModal({ schedule, onClose }: ScheduleDetailModalProps) {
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
        <div className="schedule-detail-modal__body">
          <p className="schedule-detail-modal__line">
            <span className="schedule-detail-modal__label">Название:</span> {schedule.name}
          </p>
          <p className="schedule-detail-modal__line">
            <span className="schedule-detail-modal__label">Формат:</span> {schedule.outputFormatRu}
          </p>
          <p className="schedule-detail-modal__line">
            <span className="schedule-detail-modal__label">Периодичность:</span> {schedule.frequencyRu}
          </p>
          <p className="schedule-detail-modal__line">
            <span className="schedule-detail-modal__label">Срок формирования:</span>{" "}
            {schedule.periodOffsetDescriptionRu}
          </p>
          <div className="schedule-detail-modal__charts-block">
            <p className="schedule-detail-modal__label">Выбранные диаграммы:</p>
            <ul className="schedule-detail-modal__charts">
              {schedule.chartTemplateNames.length > 0 ? (
                schedule.chartTemplateNames.map((name) => <li key={name}>{name}</li>)
              ) : (
                <li>—</li>
              )}
            </ul>
          </div>
        </div>
      </div>
    </div>
  );
}
