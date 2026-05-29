import { Loader2 } from "lucide-react";
import { formatScheduleOffsetLabel } from "../../lib/scheduleOffsetLabel";
import type { SelectedDiagramGroup } from "../../lib/reportPresentation";
import type { ReportOutputFormat } from "../../model";
import type { PeriodOffsetAnchor, ScheduleFrequency } from "../../model/reportSchedule";
import { CreateWizardMasthead } from "../shared/CreateWizardMasthead";
import { ReportFormatIcon } from "../shared/ReportFormatIcon";
import { WizardActionFooter } from "../shared/WizardActionFooter";

const FREQUENCY_LABELS: Record<ScheduleFrequency, string> = {
  MONTHLY: "ежемесячно",
  QUARTERLY: "ежеквартально",
  HALF_YEAR: "раз в полугодие",
  YEARLY: "ежегодно"
};

export type CreateScheduleStep3Props = {
  editing: boolean;
  scheduleName: string;
  outputFormat: ReportOutputFormat;
  frequency: ScheduleFrequency;
  periodOffsetDays: number;
  periodOffsetAnchor: PeriodOffsetAnchor;
  selectedDiagramGroups: SelectedDiagramGroup[];
  selectedDatasetCount: number;
  selectedChartTemplateCount: number;
  savePhase: "ready" | "saving" | "success" | "error";
  wizardError: string | null;
  onBack: () => void;
  onSave: () => void;
  onDone: () => void;
};

export function CreateScheduleStep3({
  editing,
  scheduleName,
  outputFormat,
  frequency,
  periodOffsetDays,
  periodOffsetAnchor,
  selectedDiagramGroups,
  selectedDatasetCount,
  selectedChartTemplateCount,
  savePhase,
  wizardError,
  onBack,
  onSave,
  onDone
}: CreateScheduleStep3Props) {
  const busy = savePhase === "saving";
  const success = savePhase === "success";
  const offsetLabel = formatScheduleOffsetLabel(periodOffsetDays, periodOffsetAnchor);
  const panelTitle = success
    ? editing
      ? "Изменения сохранены"
      : "Шаблон сохранён"
    : editing
      ? "Сохранение изменений"
      : "Сохранение шаблона";

  return (
    <section className="card card--surface create-wizard">
      <div className="create-wizard__masthead">
        <CreateWizardMasthead step={3} complete={success} />
      </div>
      <div className="create-wizard__main">
        <div className="wizard-panel">
          <h2 className="wizard-panel__title">{panelTitle}</h2>
          <hr className="wizard-panel__rule" />

          <dl className="wizard-summary wizard-summary--step3">
            <div className="wizard-summary__row">
              <dt>Название</dt>
              <dd>{scheduleName}</dd>
            </div>
            <div className="wizard-summary__row">
              <dt>Формат</dt>
              <dd className="wizard-summary__format">
                <ReportFormatIcon format={outputFormat} />
                <span>{outputFormat}</span>
              </dd>
            </div>
            <div className="wizard-summary__row">
              <dt>Периодичность</dt>
              <dd>{FREQUENCY_LABELS[frequency]}</dd>
            </div>
            <div className="wizard-summary__row">
              <dt>Срок формирования</dt>
              <dd>{offsetLabel}</dd>
            </div>
            <div className="wizard-summary__row wizard-summary__row--diagrams">
              <dt>Диаграммы</dt>
              <dd>
                {selectedDiagramGroups.length > 0 ? (
                  <ul className="wizard-summary__diagram-list">
                    {selectedDiagramGroups.map((group) => (
                      <li key={group.datasetName}>
                        {group.datasetName} – {group.templateNames.join(", ")}
                      </li>
                    ))}
                  </ul>
                ) : (
                  <span>
                    {selectedDatasetCount} датасетов, {selectedChartTemplateCount} диаграмм
                  </span>
                )}
              </dd>
            </div>
          </dl>

          {success && (
            <p className="wizard-panel__hint generation-status generation-status--success">
              {editing
                ? "Шаблон обновлён. Новые настройки будут применяться к следующим запускам."
                : "Шаблон сохранён. Первый отчёт за прошедший период уже запускается; дальше — по расписанию. Откройте «Периодические» → список отчётов по шаблону."}
            </p>
          )}

          <WizardActionFooter error={wizardError}>
            {success ? (
              <div className="create-wizard__step3-actions create-wizard__step3-actions--end">
                <button type="button" className="btn btn--primary" onClick={onDone}>
                  Готово
                </button>
              </div>
            ) : (
              <div className="create-wizard__step3-actions">
                <button type="button" className="btn btn--ghost" onClick={onBack} disabled={busy}>
                  Назад
                </button>
                <button type="button" className="btn btn--primary" onClick={onSave} disabled={busy}>
                  {busy ? (
                    <>
                      <Loader2 size={16} className="spin" aria-hidden />
                      Сохранение…
                    </>
                  ) : editing ? (
                    "Сохранить изменения"
                  ) : (
                    "Сохранить шаблон"
                  )}
                </button>
              </div>
            )}
          </WizardActionFooter>
        </div>
      </div>
    </section>
  );
}
