import type { FormEvent } from "react";
import { formatRussianDaysCount, russianDayWord } from "../../lib/russianPlural";
import type { ReportOutputFormat } from "../../model";
import type { PeriodOffsetAnchor, ScheduleFrequency } from "../../model/reportSchedule";
import { CreateWizardMasthead } from "../shared/CreateWizardMasthead";
import { ReportFormatIcon } from "../shared/ReportFormatIcon";
import { WizardActionFooter } from "../shared/WizardActionFooter";

const FREQUENCIES: { value: ScheduleFrequency; label: string }[] = [
  { value: "MONTHLY", label: "ежемесячно" },
  { value: "QUARTERLY", label: "ежеквартально" },
  { value: "HALF_YEAR", label: "раз в полугодие" },
  { value: "YEARLY", label: "ежегодно" }
];

export type CreateScheduleStep1Props = {
  editing?: boolean;
  loading: boolean;
  scheduleName: string;
  outputFormat: ReportOutputFormat;
  frequency: ScheduleFrequency;
  periodOffsetDays: number;
  periodOffsetAnchor: PeriodOffsetAnchor;
  formError?: string | null;
  onScheduleNameChange: (value: string) => void;
  onOutputFormatChange: (value: ReportOutputFormat) => void;
  onFrequencyChange: (value: ScheduleFrequency) => void;
  onPeriodOffsetDaysChange: (value: number) => void;
  onPeriodOffsetAnchorChange: (value: PeriodOffsetAnchor) => void;
  onNext: () => void;
};

export function CreateScheduleStep1({
  editing = false,
  loading,
  scheduleName,
  outputFormat,
  frequency,
  periodOffsetDays,
  periodOffsetAnchor,
  formError,
  onScheduleNameChange,
  onOutputFormatChange,
  onFrequencyChange,
  onPeriodOffsetDaysChange,
  onPeriodOffsetAnchorChange,
  onNext
}: CreateScheduleStep1Props) {
  const dayWord = russianDayWord(periodOffsetDays);

  function handleSubmit(event: FormEvent) {
    event.preventDefault();
    onNext();
  }

  return (
    <section className="card card--surface create-wizard">
      <div className="create-wizard__masthead">
        <CreateWizardMasthead step={1} />
      </div>
      <div className="create-wizard__main">
        <div className="wizard-panel">
          <h2 className="wizard-panel__title">
            {editing ? "Редактирование шаблона" : "Новый периодический отчёт"}
          </h2>
          <hr className="wizard-panel__rule" />

          <form className="create-wizard__form" onSubmit={handleSubmit}>
            <div className="form-stack">
              <div className="field">
                <label htmlFor="create-schedule-name" className="field__label">
                  Название
                </label>
                <input
                  id="create-schedule-name"
                  className="field__control"
                  value={scheduleName}
                  onChange={(event) => onScheduleNameChange(event.target.value)}
                  autoComplete="off"
                  disabled={loading}
                />
              </div>

              <div className="field">
                <span id="create-schedule-format-label" className="field__label">
                  Формат
                </span>
                <div
                  className="segmented"
                  role="radiogroup"
                  aria-labelledby="create-schedule-format-label"
                >
                  {(["PDF", "DOCX"] as const).map((fmt) => (
                    <button
                      key={fmt}
                      type="button"
                      role="radio"
                      aria-checked={outputFormat === fmt}
                      className={`segmented__btn ${outputFormat === fmt ? "segmented__btn--active" : ""}`}
                      onClick={() => onOutputFormatChange(fmt)}
                      disabled={loading}
                    >
                      <ReportFormatIcon format={fmt} />
                      <span>{fmt}</span>
                    </button>
                  ))}
                </div>
              </div>

              <div className="field">
                <label htmlFor="create-schedule-frequency" className="field__label">
                  Периодичность
                </label>
                <select
                  id="create-schedule-frequency"
                  className="field__control"
                  value={frequency}
                  onChange={(event) => onFrequencyChange(event.target.value as ScheduleFrequency)}
                  disabled={loading}
                >
                  {FREQUENCIES.map((item) => (
                    <option key={item.value} value={item.value}>
                      {item.label}
                    </option>
                  ))}
                </select>
              </div>

              <div className="field">
                <span id="create-schedule-offset-label" className="field__label">
                  Срок формирования
                </span>
                <p className="field__hint" aria-live="polite">
                  Сейчас: {formatRussianDaysCount(periodOffsetDays)}{" "}
                  {periodOffsetAnchor === "AFTER_PERIOD_END" ? "после" : "до"} конца периода
                </p>
                <div
                  className="schedule-offset-inline"
                  role="group"
                  aria-labelledby="create-schedule-offset-label"
                >
                  <input
                    id="create-schedule-offset-days"
                    type="number"
                    min={0}
                    max={366}
                    className="field__control field__control--days"
                    value={periodOffsetDays}
                    onChange={(event) =>
                      onPeriodOffsetDaysChange(Number(event.target.value) || 0)
                    }
                    disabled={loading}
                    aria-label="Количество дней"
                  />
                  <span className="schedule-offset-inline__word" aria-hidden>
                    {dayWord}
                  </span>
                  <select
                    id="create-schedule-offset-anchor"
                    className="field__control schedule-offset-inline__anchor"
                    value={periodOffsetAnchor}
                    onChange={(event) =>
                      onPeriodOffsetAnchorChange(event.target.value as PeriodOffsetAnchor)
                    }
                    disabled={loading}
                    aria-label="До или после конца периода"
                  >
                    <option value="BEFORE_PERIOD_END">до</option>
                    <option value="AFTER_PERIOD_END">после</option>
                  </select>
                  <span className="schedule-offset-inline__suffix">конца периода</span>
                </div>
              </div>
            </div>

            <WizardActionFooter error={formError}>
              <div className="create-actions create-actions--wizard">
                <button type="submit" className="btn btn--primary btn--col-1" disabled={loading}>
                  Далее
                </button>
              </div>
            </WizardActionFooter>
          </form>
        </div>
      </div>
    </section>
  );
}
