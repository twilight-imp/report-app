import type { FormEvent } from "react";
import { todayLocalDateInputString } from "../../lib/reportPeriodDates";
import type { ReportOutputFormat } from "../../model";
import { CreateWizardMasthead } from "../shared/CreateWizardMasthead";
import { ReportFormatIcon } from "../shared/ReportFormatIcon";
import { WizardActionFooter } from "../shared/WizardActionFooter";

export type CreateReportStep1Props = {
  loading: boolean;
  reportName: string;
  outputFormat: ReportOutputFormat;
  periodFrom: string;
  periodTo: string;
  onReportNameChange: (value: string) => void;
  onOutputFormatChange: (value: ReportOutputFormat) => void;
  onPeriodFromChange: (value: string) => void;
  onPeriodToChange: (value: string) => void;
  formError?: string | null;
  onNext: () => void;
};

export function CreateReportStep1({
  loading,
  reportName,
  outputFormat,
  periodFrom,
  periodTo,
  onReportNameChange,
  onOutputFormatChange,
  onPeriodFromChange,
  onPeriodToChange,
  formError,
  onNext
}: CreateReportStep1Props) {
  const todayMax = todayLocalDateInputString();

  function handleFormSubmit(event: FormEvent) {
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
            <h2 className="wizard-panel__title">Новый отчет</h2>
            <hr className="wizard-panel__rule" />

            <form className="create-wizard__form" onSubmit={handleFormSubmit}>
              <div className="form-stack">
                <div className="field">
                  <label htmlFor="create-report-name" className="field__label">
                    Название
                  </label>
                  <input
                    id="create-report-name"
                    className="field__control"
                    value={reportName}
                    onChange={(event) => onReportNameChange(event.target.value)}
                    autoComplete="off"
                    disabled={loading}
                  />
                </div>

                <div className="field">
                  <span id="create-format-label" className="field__label">
                    Формат
                  </span>
                  <div className="segmented" role="radiogroup" aria-labelledby="create-format-label">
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
                  <span id="create-period-label" className="field__label">
                    Период выборки данных
                  </span>
                  <div className="date-fields" role="group" aria-labelledby="create-period-label">
                    <div className="date-fields__item">
                      <label htmlFor="create-period-from" className="date-fields__label">
                        Начало
                      </label>
                      <input
                        id="create-period-from"
                        className="field__control field__control--date"
                        type="date"
                        max={todayMax}
                        value={periodFrom}
                        onChange={(event) => onPeriodFromChange(event.target.value)}
                        disabled={loading}
                      />
                    </div>
                    <div className="date-fields__item">
                      <label htmlFor="create-period-to" className="date-fields__label">
                        Конец
                      </label>
                      <input
                        id="create-period-to"
                        className="field__control field__control--date"
                        type="date"
                        max={todayMax}
                        min={periodFrom || undefined}
                        value={periodTo}
                        onChange={(event) => onPeriodToChange(event.target.value)}
                        disabled={loading}
                      />
                    </div>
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
