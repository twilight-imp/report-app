import { useMemo, useState } from "react";
import { createReportSchedule, updateReportSchedule } from "../infrastructure/api";
import { groupSelectedDiagrams } from "../lib/reportPresentation";
import type { CreateReportStep2Model } from "./createReportStep2Model";
import type { ChartTemplate, Dataset, ReportOutputFormat } from "../model";
import type { PeriodOffsetAnchor, ReportSchedule, ScheduleFrequency } from "../model/reportSchedule";

type ScheduleWizardDeps = {
  datasets: Dataset[];
  chartTemplates: ChartTemplate[];
  selectedDatasetIds: string[];
  setSelectedDatasetIds: React.Dispatch<React.SetStateAction<string[]>>;
  selectedChartTemplateIds: string[];
  setSelectedChartTemplateIds: React.Dispatch<React.SetStateAction<string[]>>;
  step2Charts: CreateReportStep2Model["charts"];
  templateModal: CreateReportStep2Model["templateModal"];
  closeTemplateModal: () => void;
  newTemplate: CreateReportStep2Model["newTemplate"];
  wizardError: string | null;
  setWizardError: (message: string | null) => void;
  setError: (message: string | null) => void;
  loading: boolean;
  onSaved: () => void;
};

export function useCreateScheduleWizard(deps: ScheduleWizardDeps) {
  const {
    datasets,
    chartTemplates,
    selectedDatasetIds,
    setSelectedDatasetIds,
    selectedChartTemplateIds,
    setSelectedChartTemplateIds,
    step2Charts,
    templateModal,
    closeTemplateModal,
    newTemplate,
    wizardError,
    setWizardError,
    setError,
    loading,
    onSaved
  } = deps;

  const [createStep, setCreateStep] = useState<1 | 2 | 3>(1);
  const [editingScheduleId, setEditingScheduleId] = useState<string | null>(null);
  const [scheduleName, setScheduleName] = useState("");
  const [outputFormat, setOutputFormat] = useState<ReportOutputFormat>("PDF");
  const [frequency, setFrequency] = useState<ScheduleFrequency>("QUARTERLY");
  const [periodOffsetDays, setPeriodOffsetDays] = useState(2);
  const [periodOffsetAnchor, setPeriodOffsetAnchor] = useState<PeriodOffsetAnchor>("AFTER_PERIOD_END");
  const [savePhase, setSavePhase] = useState<"ready" | "saving" | "success" | "error">("ready");

  const isEditing = editingScheduleId != null;

  const datasetNameById = useMemo(
    () => Object.fromEntries(datasets.map((dataset) => [dataset.id, dataset.name])),
    [datasets]
  );

  const selectedDiagramGroups = useMemo(() => {
    const lines = selectedChartTemplateIds
      .map((templateId) => chartTemplates.find((template) => template.id === templateId))
      .filter((template): template is ChartTemplate => template != null)
      .map((template) => ({
        datasetName: datasetNameById[template.datasetId] ?? "Датасет",
        templateName: template.name
      }));
    return groupSelectedDiagrams(lines);
  }, [selectedChartTemplateIds, chartTemplates, datasetNameById]);

  function resetWizardFields() {
    setCreateStep(1);
    setEditingScheduleId(null);
    setScheduleName("");
    setOutputFormat("PDF");
    setFrequency("QUARTERLY");
    setPeriodOffsetDays(2);
    setPeriodOffsetAnchor("AFTER_PERIOD_END");
    setSavePhase("ready");
    setSelectedDatasetIds([]);
    setSelectedChartTemplateIds([]);
  }

  function startEdit(schedule: ReportSchedule) {
    setEditingScheduleId(schedule.id);
    setScheduleName(schedule.name);
    setOutputFormat(schedule.outputFormat);
    setFrequency(schedule.frequency);
    setPeriodOffsetDays(schedule.periodOffsetDays);
    setPeriodOffsetAnchor(schedule.periodOffsetAnchor);
    setSelectedDatasetIds([...schedule.datasetIds]);
    setSelectedChartTemplateIds([...schedule.chartTemplateIds]);
    setSavePhase("ready");
    setWizardError(null);
    setCreateStep(1);
  }

  function moveToStep2() {
    if (!scheduleName.trim()) {
      setWizardError("Укажите название шаблона");
      return;
    }
    if (periodOffsetDays < 0 || periodOffsetDays > 366) {
      setWizardError("Срок формирования: от 0 до 366 дней");
      return;
    }
    setWizardError(null);
    setCreateStep(2);
  }

  function moveToStep3() {
    if (selectedDatasetIds.length === 0 || selectedChartTemplateIds.length === 0) {
      setWizardError("Выберите хотя бы один набор данных и одну диаграмму");
      return;
    }
    setWizardError(null);
    setCreateStep(3);
  }

  async function saveSchedule() {
    setSavePhase("saving");
    setWizardError(null);
    const payload = {
      name: scheduleName.trim(),
      frequency,
      periodOffsetAnchor,
      periodOffsetDays,
      outputFormat,
      datasetIds: selectedDatasetIds,
      chartTemplateIds: selectedChartTemplateIds
    };
    try {
      if (isEditing && editingScheduleId) {
        await updateReportSchedule(editingScheduleId, payload);
      } else {
        await createReportSchedule(payload);
      }
      setSavePhase("success");
      setError(null);
      onSaved();
    } catch (saveError) {
      setSavePhase("error");
      setWizardError(saveError instanceof Error ? saveError.message : "Не удалось сохранить шаблон");
    }
  }

  const step2Model: CreateReportStep2Model = {
    loading,
    charts: step2Charts,
    templateModal,
    closeTemplateModal,
    newTemplate,
    wizardError,
    backToStep1: () => setCreateStep(1),
    moveToStep3
  };

  const step3Model = {
    editing: isEditing,
    scheduleName,
    outputFormat,
    frequency,
    periodOffsetDays,
    periodOffsetAnchor,
    selectedDiagramGroups,
    selectedDatasetCount: selectedDatasetIds.length,
    selectedChartTemplateCount: selectedChartTemplateIds.length,
    savePhase,
    wizardError,
    onBack: () => setCreateStep(2),
    onSave: () => void saveSchedule(),
    onDone: resetWizardFields
  };

  return {
    createStep,
    isEditing,
    scheduleName,
    setScheduleName,
    outputFormat,
    setOutputFormat,
    frequency,
    setFrequency,
    periodOffsetDays,
    setPeriodOffsetDays,
    periodOffsetAnchor,
    setPeriodOffsetAnchor,
    moveToStep2,
    resetWizardFields,
    startEdit,
    step2Model,
    step3Model,
    loading
  };
}
