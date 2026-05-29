import { useEffect, useMemo, useState } from "react";
import { createReport, runReport } from "../infrastructure/api";
import { groupSelectedDiagrams } from "../lib/reportPresentation";
import { validateReportPeriodBounds } from "../lib/reportPeriodDates";
import { waitForReportTerminal } from "../lib/waitForReport";
import type { CreateReportStep2Model } from "./createReportStep2Model";
import type { CreateReportStep3LaunchPhase } from "../model/createReportWizard";
import type { ChartTemplate, Dataset, ReportOutputFormat } from "../model";
import { useAuth } from "../auth/AuthProvider";
import { authEnabled } from "../auth/authConfig";
import { CREATION_STATUS_MESSAGES } from "./workspaceUtils";

type WizardDeps = {
  datasets: Dataset[];
  chartTemplates: ChartTemplate[];
  selectedDatasetIds: string[];
  setSelectedDatasetIds: React.Dispatch<React.SetStateAction<string[]>>;
  selectedChartTemplateIds: string[];
  setSelectedChartTemplateIds: React.Dispatch<React.SetStateAction<string[]>>;
  step2Charts: CreateReportStep2Model["charts"];
  templateModal: CreateReportStep2Model["templateModal"];
  closeTemplateModal: CreateReportStep2Model extends { closeTemplateModal: infer T } ? T : () => void;
  newTemplate: CreateReportStep2Model["newTemplate"];
  wizardError: string | null;
  setWizardError: (message: string | null) => void;
  error: string | null;
  setError: (message: string | null) => void;
  loading: boolean;
  loadReports: (options?: { page?: number; silent?: boolean }) => Promise<void>;
  handleViewResult: (reportId: string) => Promise<void>;
};

export function useCreateReportWizard(deps: WizardDeps) {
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
    error,
    setError,
    loading,
    loadReports,
    handleViewResult
  } = deps;

  const auth = useAuth();

  const [createStep, setCreateStep] = useState<1 | 2 | 3>(1);
  const [reportName, setReportName] = useState("");
  const [outputFormat, setOutputFormat] = useState<ReportOutputFormat>("PDF");
  const [periodFrom, setPeriodFrom] = useState("");
  const [periodTo, setPeriodTo] = useState("");
  const [completionMessage, setCompletionMessage] = useState<string | null>(null);
  const [launchPhase, setLaunchPhase] = useState<CreateReportStep3LaunchPhase>("ready");
  const [creationTick, setCreationTick] = useState(0);
  const [createdReportId, setCreatedReportId] = useState<string | null>(null);

  useEffect(() => {
    if (launchPhase !== "running") {
      return;
    }
    const timer = window.setInterval(() => {
      setCreationTick((value) => value + 1);
    }, 2200);
    return () => window.clearInterval(timer);
  }, [launchPhase]);

  function resetWizardFields() {
    setCreateStep(1);
    setLaunchPhase("ready");
    setCreatedReportId(null);
    setCompletionMessage(null);
    setCreationTick(0);
    setReportName("");
    setPeriodFrom("");
    setPeriodTo("");
    setOutputFormat("PDF");
    setSelectedDatasetIds([]);
    setSelectedChartTemplateIds([]);
  }

  function moveToStep2() {
    if (!reportName.trim() || !periodFrom || !periodTo) {
      setWizardError("Сначала заполните название и период отчета");
      return;
    }
    const periodError = validateReportPeriodBounds(periodFrom, periodTo);
    if (periodError) {
      setWizardError(periodError);
      return;
    }
    setWizardError(null);
    setCreateStep(2);
  }

  function moveToStep3() {
    if (selectedDatasetIds.length === 0 || selectedChartTemplateIds.length === 0) {
      setWizardError("Выберите минимум один датасет и одну диаграмму");
      return;
    }
    setWizardError(null);
    setLaunchPhase("ready");
    setCreatedReportId(null);
    setCreationTick(0);
    setCreateStep(3);
  }

  async function handleLaunchReport() {
    if (
      !reportName.trim() ||
      !periodFrom ||
      !periodTo ||
      selectedDatasetIds.length === 0 ||
      selectedChartTemplateIds.length === 0
    ) {
      setError("Заполните название, период и выберите минимум один датасет и диаграмму");
      return;
    }
    const periodError = validateReportPeriodBounds(periodFrom, periodTo);
    if (periodError) {
      setError(periodError);
      return;
    }

    setLaunchPhase("running");
    setCreationTick(0);
    setCreatedReportId(null);
    setError(null);
    try {
      const created = await createReport({
        createdByExternalId: authEnabled && auth.user ? auth.user.externalId : "analyst-demo",
        createdByDisplayName: authEnabled && auth.user ? auth.user.displayName : "Аналитик",
        reportName,
        outputFormat,
        periodFrom,
        periodTo,
        datasetIds: selectedDatasetIds,
        chartTemplateIds: selectedChartTemplateIds
      });
      setCreatedReportId(created.id);
      await runReport(created.id);
      const finished = await waitForReportTerminal(created.id, { intervalMs: 2000 });
      if (finished.status === "FAILED") {
        setLaunchPhase("error");
        setCompletionMessage(null);
        setError(
          finished.statusRu?.trim() ||
            "Не удалось сформировать отчет. Проверьте период, состав диаграмм и доступность сервисов"
        );
        return;
      }
      setLaunchPhase("success");
      setCompletionMessage("Отчет успешно сформирован. Скачайте файл по кнопке ниже");
      setError(null);
      void loadReports({ page: 0, silent: true });
    } catch (createError) {
      setLaunchPhase("error");
      setCompletionMessage(null);
      setError((createError as Error).message);
    }
  }

  const creationMessage = CREATION_STATUS_MESSAGES[creationTick % CREATION_STATUS_MESSAGES.length];

  const datasetNameById = useMemo(
    () => Object.fromEntries(datasets.map((dataset) => [dataset.id, dataset.name])),
    [datasets]
  );

  const selectedDiagramLines = useMemo(
    () =>
      selectedChartTemplateIds
        .map((templateId) => chartTemplates.find((template) => template.id === templateId))
        .filter((template): template is ChartTemplate => template != null)
        .map((template) => ({
          datasetName: datasetNameById[template.datasetId] ?? "Датасет",
          templateName: template.name
        })),
    [selectedChartTemplateIds, chartTemplates, datasetNameById]
  );

  const step2Model: CreateReportStep2Model = {
    loading,
    charts: step2Charts,
    templateModal,
    closeTemplateModal,
    newTemplate,
    wizardError,
    backToStep1: () => {
      setWizardError(null);
      setCreateStep(1);
    },
    moveToStep3
  };

  const step3Model = {
    summary: {
      reportName,
      outputFormat,
      periodFrom,
      periodTo
    },
    selectedDiagramGroups: groupSelectedDiagrams(selectedDiagramLines),
    selectedDatasetCount: selectedDatasetIds.length,
    selectedChartCount: selectedChartTemplateIds.length,
    launchPhase,
    creationMessage,
    errorMessage: error,
    completionMessage,
    createdReportId,
    onBack: () => {
      setLaunchPhase("ready");
      setCompletionMessage(null);
      setError(null);
      setCreateStep(2);
    },
    onCancel: () => {
      setLaunchPhase("ready");
      setCompletionMessage(null);
      setError(null);
    },
    onLaunch: () => void handleLaunchReport(),
    onDownload: async () => {
      if (createdReportId) {
        await handleViewResult(createdReportId);
      }
    }
  };

  return {
    createStep,
    reportName,
    setReportName: (value: string) => {
      setWizardError(null);
      setReportName(value);
    },
    outputFormat,
    setOutputFormat: (value: ReportOutputFormat) => {
      setWizardError(null);
      setOutputFormat(value);
    },
    periodFrom,
    setPeriodFrom: (value: string) => {
      setWizardError(null);
      setPeriodFrom(value);
    },
    periodTo,
    setPeriodTo: (value: string) => {
      setWizardError(null);
      setPeriodTo(value);
    },
    moveToStep2,
    resetWizardFields,
    step2Model,
    step3Model,
    selectedDatasetIds,
    setSelectedDatasetIds,
    selectedChartTemplateIds,
    setSelectedChartTemplateIds
  };
}
