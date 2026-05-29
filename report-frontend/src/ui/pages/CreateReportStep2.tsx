import { useEffect, useState } from "react";
import { Archive, ChevronDown, ChevronUp, ClipboardList, Pencil, Plus, RotateCcw } from "lucide-react";
import type { CreateReportStep2Model } from "../../state/createReportStep2Model";
import { ChartTemplateFormFields } from "../shared/ChartTemplateFormFields";
import { ChartTemplateModal } from "../shared/ChartTemplateModal";
import { CreateWizardMasthead } from "../shared/CreateWizardMasthead";
import { WizardActionFooter } from "../shared/WizardActionFooter";
import { yFieldSeriesLabels } from "../../lib/chartTemplateForm";

export function CreateReportStep2({ model }: { model: CreateReportStep2Model }) {
  const {
    loading,
    charts,
    newTemplate,
    backToStep1,
    moveToStep3,
    templateModal,
    closeTemplateModal,
    wizardError
  } = model;
  const canGoNext = charts.selectedDatasetIds.length > 0 && charts.selectedChartTemplateIds.length > 0;
  const [expandedByDataset, setExpandedByDataset] = useState<Record<string, boolean>>({});

  useEffect(() => {
    setExpandedByDataset((previous) => {
      const next = { ...previous };
      for (const dataset of charts.datasets) {
        if (next[dataset.id] === undefined) {
          next[dataset.id] =
            charts.selectedDatasetIds.includes(dataset.id) ||
            (charts.templatesByDataset[dataset.id] ?? []).some((template) =>
              charts.selectedChartTemplateIds.includes(template.id)
            );
        }
      }
      return next;
    });
  }, [charts.datasets, charts.selectedDatasetIds, charts.selectedChartTemplateIds, charts.templatesByDataset]);

  const modalDatasetName =
    charts.datasets.find((dataset) => dataset.id === templateModal.datasetId)?.name ?? "Датасет";

  function toggleExpanded(datasetId: string) {
    setExpandedByDataset((previous) => ({
      ...previous,
      [datasetId]: !previous[datasetId]
    }));
  }

  return (
    <>
      <section className="card card--surface create-wizard">
        <div className="create-wizard__masthead">
          <CreateWizardMasthead step={2} />
        </div>

        <div className="create-wizard__main">
            <div className="wizard-panel">
              <header className="create-wizard__step2-toolbar">
                <h2 className="wizard-panel__title wizard-panel__title--inline">Датасеты и диаграммы</h2>
                <div className="tabs tabs--segmented tabs--compact" role="tablist" aria-label="Каталог диаграмм">
                  <button
                    type="button"
                    role="tab"
                    aria-selected={charts.scope === "active"}
                    className={`tab-btn ${charts.scope === "active" ? "active" : ""}`}
                    onClick={() => charts.setScope("active")}
                    disabled={loading}
                  >
                    <ClipboardList size={14} aria-hidden />
                    Активные
                  </button>
                  <button
                    type="button"
                    role="tab"
                    aria-selected={charts.scope === "archived"}
                    className={`tab-btn ${charts.scope === "archived" ? "active" : ""}`}
                    onClick={() => charts.setScope("archived")}
                    disabled={loading}
                  >
                    <Archive size={14} aria-hidden />
                    Архив
                  </button>
                </div>
              </header>

              <div className="dataset-accordion-list">
                {charts.datasets.map((dataset) => {
                  const datasetTemplates = charts.templatesByDataset[dataset.id] ?? [];
                  const isSelected = charts.selectedDatasetIds.includes(dataset.id);
                  const isExpanded = expandedByDataset[dataset.id] ?? false;

                  return (
                    <article key={dataset.id} className={`dataset-accordion ${isExpanded ? "dataset-accordion--open" : ""}`}>
                      <div className="dataset-accordion__head">
                        <label className="checkbox-row dataset-accordion__check">
                          <input
                            type="checkbox"
                            checked={isSelected}
                            onChange={() => charts.toggleDataset(dataset.id)}
                            disabled={loading}
                          />
                          <span>{dataset.name}</span>
                        </label>
                        <button
                          type="button"
                          className="dataset-accordion__toggle icon-plain"
                          aria-expanded={isExpanded}
                          aria-label={isExpanded ? "Свернуть" : "Развернуть"}
                          onClick={() => toggleExpanded(dataset.id)}
                          disabled={loading}
                        >
                          {isExpanded ? <ChevronUp size={18} /> : <ChevronDown size={18} />}
                        </button>
                      </div>

                      {isExpanded && (
                        <div className="dataset-accordion__body">
                          <div className="dataset-templates">
                            {!datasetTemplates.length && <small>Для этого датасета пока нет диаграмм.</small>}
                            {datasetTemplates.map((template) => {
                              const seriesLabels = template.yField
                                ? yFieldSeriesLabels(template.yField)
                                : [];
                              return (
                              <div key={template.id} className="template-row">
                                <label className="template-row__main checkbox-row">
                                  <input
                                    type="checkbox"
                                    checked={charts.selectedChartTemplateIds.includes(template.id)}
                                    onChange={() => charts.toggleChartTemplate(template.id)}
                                    disabled={!isSelected || !template.active}
                                  />
                                  <span className="template-row__name">{template.name}</span>
                                  {seriesLabels.length > 0 && (
                                    <small className="series-badge">
                                      Серии: {seriesLabels.join(" • ")}
                                    </small>
                                  )}
                                </label>
                                <div className="template-row__actions">
                                  <button
                                    type="button"
                                    className="icon-plain"
                                    title="Редактировать диаграмму"
                                    aria-label="Редактировать диаграмму"
                                    onClick={(event) => {
                                      event.preventDefault();
                                      charts.openEditTemplate(template);
                                    }}
                                    disabled={loading}
                                  >
                                    <Pencil size={18} aria-hidden />
                                  </button>
                                  {template.active ? (
                                    <button
                                      type="button"
                                      className="icon-plain"
                                      title="В архив"
                                      aria-label="В архив"
                                      onClick={(event) => {
                                        event.preventDefault();
                                        void charts.archiveTemplate(template.id);
                                      }}
                                      disabled={loading}
                                    >
                                      <Archive size={18} aria-hidden />
                                    </button>
                                  ) : (
                                    <button
                                      type="button"
                                      className="icon-plain"
                                      title="Восстановить"
                                      aria-label="Восстановить"
                                      onClick={(event) => {
                                        event.preventDefault();
                                        void charts.restoreTemplate(template.id);
                                      }}
                                      disabled={loading}
                                    >
                                      <RotateCcw size={18} aria-hidden />
                                    </button>
                                  )}
                                </div>
                              </div>
                              );
                            })}
                          </div>

                          <button
                            type="button"
                            className="dataset-accordion__add-link"
                            onClick={() => charts.openTemplateForm(dataset.id)}
                            disabled={loading}
                          >
                            <Plus size={14} strokeWidth={2} aria-hidden />
                            добавить новую диаграмму
                          </button>
                        </div>
                      )}
                    </article>
                  );
                })}
              </div>

              <WizardActionFooter error={wizardError} split>
                <div className="create-actions create-actions--wizard create-actions--split">
                  <button
                    type="button"
                    className="btn btn--ghost btn--col-1"
                    onClick={backToStep1}
                    disabled={loading}
                  >
                    Назад
                  </button>
                  <button
                    type="button"
                    className="btn btn--primary btn--col-1"
                    disabled={loading || !canGoNext}
                    onClick={() => moveToStep3()}
                  >
                    Далее
                  </button>
                </div>
              </WizardActionFooter>
            </div>
          </div>
      </section>

      <ChartTemplateModal
        open={templateModal.open}
        loading={loading}
        title={templateModal.editingId ? "Редактирование диаграммы" : "Новая диаграмма"}
        subtitle={modalDatasetName}
        submitLabel="Сохранить"
        formError={templateModal.formError}
        onClose={closeTemplateModal}
        onSubmit={newTemplate.submit}
      >
        <ChartTemplateFormFields newTemplate={newTemplate} />
      </ChartTemplateModal>
    </>
  );
}
