import { useEffect, useState } from "react";
import { useAuth } from "../auth/AuthProvider";
import { authEnabled } from "../auth/authConfig";
import { useChartTemplates } from "./useChartTemplates";
import { useCreateReportWizard } from "./useCreateReportWizard";
import { useCreateScheduleWizard } from "./useCreateScheduleWizard";
import { usePeriodicSchedules } from "./usePeriodicSchedules";
import type { ReportSchedule } from "../model/reportSchedule";
import { useReportCatalog } from "./useReportCatalog";
import { useReportHistory } from "./useReportHistory";

export type WorkspacePage =
  | "history"
  | "create"
  | "createSchedule"
  | "schedules"
  | "scheduleReports";

export function useReportWorkspace() {
  const auth = useAuth();
  const [activePage, setActivePageState] = useState<WorkspacePage>("history");
  const [scheduleReportsFilterId, setScheduleReportsFilterId] = useState<string | null>(null);
  const [highlightReportId, setHighlightReportId] = useState<string | null>(null);
  const [error, setError] = useState<string | null>(null);
  const [wizardError, setWizardError] = useState<string | null>(null);

  const catalog = useReportCatalog(setError);

  const history = useReportHistory({
    activePage,
    scheduleReportsFilterId,
    setError
  });

  const schedules = usePeriodicSchedules(activePage);

  const [selectedDatasetIds, setSelectedDatasetIds] = useState<string[]>([]);
  const [selectedChartTemplateIds, setSelectedChartTemplateIds] = useState<string[]>([]);

  const templates = useChartTemplates({
    datasets: catalog.datasets,
    chartTemplates: catalog.chartTemplates,
    setChartTemplates: catalog.setChartTemplates,
    selectedDatasetIds,
    setSelectedDatasetIds,
    selectedChartTemplateIds,
    setSelectedChartTemplateIds,
    setError,
    setWizardError,
    setLoading: history.setLoading
  });

  const wizard = useCreateReportWizard({
    datasets: catalog.datasets,
    chartTemplates: catalog.chartTemplates,
    selectedDatasetIds,
    setSelectedDatasetIds,
    selectedChartTemplateIds,
    setSelectedChartTemplateIds,
    step2Charts: templates.chartsBlock,
    templateModal: templates.templateModalBlock,
    closeTemplateModal: templates.closeTemplateModal,
    newTemplate: templates.newTemplateBlock,
    wizardError,
    setWizardError,
    error,
    setError,
    loading: history.loading,
    loadReports: history.loadReports,
    handleViewResult: history.handleViewResult
  });

  const scheduleWizard = useCreateScheduleWizard({
    datasets: catalog.datasets,
    chartTemplates: catalog.chartTemplates,
    selectedDatasetIds,
    setSelectedDatasetIds,
    selectedChartTemplateIds,
    setSelectedChartTemplateIds,
    step2Charts: templates.chartsBlock,
    templateModal: templates.templateModalBlock,
    closeTemplateModal: templates.closeTemplateModal,
    newTemplate: templates.newTemplateBlock,
    wizardError,
    setWizardError,
    setError,
    loading: history.loading,
    onSaved: () => {
      void schedules.loadSchedules();
      setActivePage("schedules");
    }
  });

  useEffect(() => {
    if (authEnabled && (!auth.ready || !auth.authenticated)) {
      return;
    }
    void (async () => {
      const result = await catalog.loadCatalog();
      if (result) {
        templates.initDefaultSelection(result.datasetItems, result.chartTemplateItems);
      }
    })();
  }, [auth.ready, auth.authenticated]);

  function setActivePage(next: WorkspacePage) {
    setError(null);
    setWizardError(null);
    if (next !== "scheduleReports") {
      setScheduleReportsFilterId(null);
    }
    setActivePageState(next);
  }

  function openCreatePage() {
    setActivePage("create");
    wizard.resetWizardFields();
  }

  function openCreateSchedulePage() {
    setActivePage("createSchedule");
    scheduleWizard.resetWizardFields();
  }

  function openEditSchedulePage(schedule: ReportSchedule) {
    setActivePage("createSchedule");
    scheduleWizard.startEdit(schedule);
  }

  function openScheduleReports(scheduleId: string) {
    setScheduleReportsFilterId(scheduleId);
    setHighlightReportId(null);
    setActivePage("scheduleReports");
    history.setReportPage(0);
    void history.loadReports({ page: 0, scheduleId });
  }

  function openReportInHistory(reportId: string) {
    setScheduleReportsFilterId(null);
    setHighlightReportId(reportId);
    setActivePage("history");
    history.setReportPage(0);
    void history.loadReports({ page: 0 });
  }

  const createNavActive =
    activePage === "create" || activePage === "createSchedule";

  return {
    error,
    wizardError,
    loading: history.loading,
    activePage,
    setActivePage,
    createNavActive,
    scheduleReportsFilterId,
    openCreatePage,
    openCreateSchedulePage,
    openEditSchedulePage,
    openScheduleReports,
    openReportInHistory,
    highlightReportId,
    clearHighlightReportId: () => setHighlightReportId(null),
    createStep: wizard.createStep,
    scheduleCreateStep: scheduleWizard.createStep,
    reportName: wizard.reportName,
    setReportName: wizard.setReportName,
    outputFormat: wizard.outputFormat,
    setOutputFormat: wizard.setOutputFormat,
    periodFrom: wizard.periodFrom,
    setPeriodFrom: wizard.setPeriodFrom,
    periodTo: wizard.periodTo,
    setPeriodTo: wizard.setPeriodTo,
    moveToStep2: wizard.moveToStep2,
    scheduleWizard,
    reports: history.reports,
    reportListScope: history.reportListScope,
    setReportListScope: history.setReportListScope,
    reportOriginFilter: history.reportOriginFilter,
    setReportOriginFilter: history.setReportOriginFilter,
    reportPage: history.reportPage,
    setReportPage: history.setReportPage,
    reportPageSize: history.reportPageSize,
    setReportPageSize: history.setReportPageSize,
    reportsTotalElements: history.reportsTotalElements,
    reportsTotalPages: history.reportsTotalPages,
    reportSortOrder: history.reportSortOrder,
    toggleReportSortOrder: history.toggleReportSortOrder,
    loadReports: history.loadReports,
    historyError: history.historyError,
    clearHistoryError: history.clearHistoryError,
    handleViewResult: history.handleViewResult,
    handleRetryReport: history.handleRetryReport,
    toggleReportArchive: history.toggleReportArchive,
    step2Model: wizard.step2Model,
    step3Model: wizard.step3Model,
    schedules
  };
}
