import { Download, Loader2 } from "lucide-react";
import { formatReportDate } from "../../lib/reportPresentation";
import type { SelectedDiagramGroup } from "../../lib/reportPresentation";
import type { ReportOutputFormat } from "../../model";
import type { CreateReportStep3LaunchPhase } from "../../model/createReportWizard";
import { CreateWizardMasthead } from "../shared/CreateWizardMasthead";
import { ReportFormatIcon } from "../shared/ReportFormatIcon";
import { WizardActionFooter } from "../shared/WizardActionFooter";

export type CreateReportStep3Props = {
  summary: {
    reportName: string;
    outputFormat: ReportOutputFormat;
    periodFrom: string;
    periodTo: string;
  };
  selectedDiagramGroups: SelectedDiagramGroup[];
  selectedDatasetCount: number;
  selectedChartCount: number;
  launchPhase: CreateReportStep3LaunchPhase;
  creationMessage: string;
  errorMessage: string | null;
  completionMessage: string | null;
  onBack: () => void;
  onCancel: () => void;
  onLaunch: () => void;
  onDownload: () => void;
  createdReportId: string | null;
};

export function CreateReportStep3({
  summary,
  selectedDiagramGroups,
  selectedDatasetCount,
  selectedChartCount,
  launchPhase,
  creationMessage,
  errorMessage,
  completionMessage,
  onBack,
  onCancel,
  onLaunch,
  onDownload,
  createdReportId
}: CreateReportStep3Props) {
  const busy = launchPhase === "running";
  const success = launchPhase === "success";
  const failed = launchPhase === "error";

  const panelTitle = success ? "Итоги генерации" : failed ? "Ошибка генерации" : "Генерация отчета";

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
                <dd>{summary.reportName}</dd>
              </div>
              <div className="wizard-summary__row">
                <dt>Формат</dt>
                <dd className="wizard-summary__format">
                  <ReportFormatIcon format={summary.outputFormat} />
                  <span>{summary.outputFormat}</span>
                </dd>
              </div>
              <div className="wizard-summary__row">
                <dt>Период</dt>
                <dd>
                  {formatReportDate(summary.periodFrom)} – {formatReportDate(summary.periodTo)}
                </dd>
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
                      {selectedDatasetCount} датасетов, {selectedChartCount} диаграмм
                    </span>
                  )}
                </dd>
              </div>
            </dl>

            <WizardActionFooter
              error={
                errorMessage && launchPhase !== "running" && launchPhase !== "success" ? errorMessage : null
              }
            >
            {launchPhase === "ready" && (
              <div className="create-wizard__step3-actions">
                <button type="button" className="btn btn--ghost" onClick={onBack} disabled={busy}>
                  Назад
                </button>
                <button
                  type="button"
                  className="btn btn--primary create-wizard__launch-btn"
                  onClick={() => void onLaunch()}
                  disabled={busy}
                >
                  Запустить формирование
                </button>
              </div>
            )}

            {launchPhase === "running" && (
              <div className="create-wizard__run-panel" role="status" aria-live="polite">
                <Loader2 className="spin create-wizard__run-spinner" size={28} aria-hidden />
                <p className="create-wizard__run-title">Формируем отчет</p>
                <p className="create-wizard__run-message">{creationMessage}</p>
                <p className="create-wizard__run-hint">
                  Вы можете закрыть страницу и позже проверить статус в истории отчетов
                </p>
                <button type="button" className="btn btn--ghost" onClick={onCancel}>
                  Отменить
                </button>
              </div>
            )}

            {success && completionMessage && (
              <>
                <p
                  className="generation-status generation-status--success generation-status--with-action"
                  role="status"
                >
                  {completionMessage}
                </p>
                <div className="create-wizard__step3-actions create-wizard__step3-actions--start">
                  <button
                    type="button"
                    className="btn btn--primary create-wizard__download-btn"
                    disabled={!createdReportId}
                    onClick={() => void onDownload()}
                  >
                    <Download size={16} aria-hidden />
                    Скачать полученный отчет
                  </button>
                </div>
              </>
            )}

            {failed && (
              <div className="create-wizard__step3-actions create-wizard__step3-actions--error">
                <button type="button" className="btn btn--ghost" onClick={onBack}>
                  Назад
                </button>
                <button type="button" className="btn btn--primary" onClick={() => void onLaunch()}>
                  Повторить
                </button>
              </div>
            )}
            </WizardActionFooter>

          </div>
        </div>
    </section>
  );
}
