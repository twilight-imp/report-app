import { LogOut } from "lucide-react";
import { useEffect } from "react";
import { useAuth } from "./auth/AuthProvider";
import { authEnabled } from "./auth/authConfig";
import { reportTerminalTracker } from "./lib/reportTerminalTracker";
import { useNotifications } from "./state/useNotifications";
import { useReportWorkspace } from "./state/useReportWorkspace";
import { NotificationBell } from "./ui/shared/NotificationBell";
import { AppHeroNav } from "./ui/shared/AppHeroNav";
import { ScheduleDetailModal } from "./ui/shared/ScheduleDetailModal";
import { CreateReportStep1 } from "./ui/pages/CreateReportStep1";
import { CreateReportStep2 } from "./ui/pages/CreateReportStep2";
import { CreateReportStep3 } from "./ui/pages/CreateReportStep3";
import { CreateScheduleStep1 } from "./ui/pages/CreateScheduleStep1";
import { CreateScheduleStep3 } from "./ui/pages/CreateScheduleStep3";
import { PeriodicSchedulesPage } from "./ui/pages/PeriodicSchedulesPage";
import { ReportHistorySection } from "./ui/pages/ReportHistorySection";
import "./styles/global.css";

function userInitials(displayName: string): string {
  const parts = displayName.trim().split(/\s+/).filter(Boolean);
  if (parts.length >= 2) {
    return (parts[0].charAt(0) + parts[1].charAt(0)).toUpperCase();
  }
  if (parts.length === 1) {
    return parts[0].slice(0, 2).toUpperCase();
  }
  return "?";
}

function App() {
  const auth = useAuth();
  const notifications = useNotifications();
  const workspace = useReportWorkspace();

  useEffect(() => {
    reportTerminalTracker.setListener(() => {
      notifications.boostPolling();
      void workspace.loadReports({ page: 0, silent: true });
    });
    reportTerminalTracker.resumePending();
    return () => reportTerminalTracker.setListener(null);
  }, [notifications.boostPolling, workspace.loadReports]);
  const scheduleForReports = workspace.schedules.schedules.find(
    (item) => item.id === workspace.scheduleReportsFilterId
  );
  const showGlobalError =
    workspace.error &&
    workspace.activePage !== "create" &&
    workspace.activePage !== "createSchedule";

  const notificationBell = (
    <NotificationBell
      items={notifications.items}
      unreadCount={notifications.unreadCount}
      loading={notifications.loading}
      open={notifications.open}
      onOpenChange={notifications.setOpen}
      onRefresh={() => void notifications.refresh()}
      onMarkRead={(id) => void notifications.markRead(id)}
      onMarkAllRead={() => void notifications.markAllRead()}
      onOpenReport={workspace.openReportInHistory}
    />
  );

  return (
    <main className="app-shell">
      <div className="app-hero-band">
        <div className="app-layout">
          <header className="app-hero">
            <div className="app-hero__row">
              <div className="app-hero__text">
                <h1 className="app-hero__title">Генерация отчетов</h1>
                <p className="app-hero__subtitle">
                  Автоматическое создание отчетной документации по заданным параметрам
                </p>
              </div>
              <AppHeroNav
                activePage={workspace.activePage}
                createNavActive={workspace.createNavActive}
                onNewReport={workspace.openCreatePage}
                onNewSchedule={workspace.openCreateSchedulePage}
                onSchedules={() => workspace.setActivePage("schedules")}
                onHistory={() => workspace.setActivePage("history")}
                accountSlot={
                  authEnabled && auth.user ? (
                    <div
                      className="app-hero__account"
                      aria-label={`Пользователь: ${auth.user.displayName}`}
                    >
                      <span
                        className="app-hero__account-avatar"
                        title={`${auth.user.displayName} (${auth.user.username})`}
                      >
                        {userInitials(auth.user.displayName)}
                      </span>
                      {notificationBell}
                      <button
                        type="button"
                        className="app-hero__logout-btn"
                        aria-label="Выйти"
                        title="Выйти"
                        onClick={() => auth.logout()}
                      >
                        <LogOut size={18} strokeWidth={1.9} aria-hidden />
                      </button>
                    </div>
                  ) : (
                    notificationBell
                  )
                }
              />
            </div>
          </header>
        </div>
      </div>

      <div className="app-layout">
        <div className="container">
          {showGlobalError && <p className="error">{workspace.error}</p>}

          {workspace.activePage === "create" && workspace.createStep === 1 && (
            <CreateReportStep1
              loading={workspace.loading}
              reportName={workspace.reportName}
              outputFormat={workspace.outputFormat}
              periodFrom={workspace.periodFrom}
              periodTo={workspace.periodTo}
              formError={workspace.wizardError}
              onReportNameChange={workspace.setReportName}
              onOutputFormatChange={workspace.setOutputFormat}
              onPeriodFromChange={workspace.setPeriodFrom}
              onPeriodToChange={workspace.setPeriodTo}
              onNext={workspace.moveToStep2}
            />
          )}

          {workspace.activePage === "createSchedule" && workspace.scheduleCreateStep === 1 && (
            <CreateScheduleStep1
              editing={workspace.scheduleWizard.isEditing}
              loading={workspace.loading}
              scheduleName={workspace.scheduleWizard.scheduleName}
              outputFormat={workspace.scheduleWizard.outputFormat}
              frequency={workspace.scheduleWizard.frequency}
              periodOffsetDays={workspace.scheduleWizard.periodOffsetDays}
              periodOffsetAnchor={workspace.scheduleWizard.periodOffsetAnchor}
              formError={workspace.wizardError}
              onScheduleNameChange={workspace.scheduleWizard.setScheduleName}
              onOutputFormatChange={workspace.scheduleWizard.setOutputFormat}
              onFrequencyChange={workspace.scheduleWizard.setFrequency}
              onPeriodOffsetDaysChange={workspace.scheduleWizard.setPeriodOffsetDays}
              onPeriodOffsetAnchorChange={workspace.scheduleWizard.setPeriodOffsetAnchor}
              onNext={workspace.scheduleWizard.moveToStep2}
            />
          )}

          {workspace.activePage === "schedules" && (
            <PeriodicSchedulesPage
              schedules={workspace.schedules.schedules}
              scope={workspace.schedules.scope}
              loading={workspace.schedules.loading}
              error={workspace.schedules.error}
              page={workspace.schedules.page}
              pageSize={workspace.schedules.pageSize}
              totalElements={workspace.schedules.totalElements}
              totalPages={workspace.schedules.totalPages}
              onScopeChange={workspace.schedules.setScope}
              onRefresh={() => void workspace.schedules.loadSchedules()}
              sortOrder={workspace.schedules.sortOrder}
              onToggleSort={workspace.schedules.toggleSortOrder}
              onPageChange={workspace.schedules.setPage}
              onPageSizeChange={workspace.schedules.setPageSize}
              onOpenDetail={(id) => void workspace.schedules.openDetail(id)}
              onArchiveToggle={(schedule) => void workspace.schedules.toggleArchive(schedule)}
              onViewReports={workspace.openScheduleReports}
              onEdit={workspace.openEditSchedulePage}
            />
          )}

          {workspace.schedules.detailSchedule && (
            <ScheduleDetailModal
              schedule={workspace.schedules.detailSchedule}
              onClose={() => workspace.schedules.setDetailSchedule(null)}
              onViewReports={() => {
                workspace.schedules.setDetailSchedule(null);
                workspace.openScheduleReports(workspace.schedules.detailSchedule!.id);
              }}
              onEdit={(schedule) => {
                workspace.schedules.setDetailSchedule(null);
                workspace.openEditSchedulePage(schedule);
              }}
            />
          )}

          {workspace.activePage === "history" && (
            <ReportHistorySection
              historyError={workspace.historyError}
              onDismissHistoryError={workspace.clearHistoryError}
              reports={workspace.reports}
              reportListScope={workspace.reportListScope}
              reportSortOrder={workspace.reportSortOrder}
              reportOriginFilter={workspace.reportOriginFilter}
              onOriginFilterChange={workspace.setReportOriginFilter}
              loading={workspace.loading}
              reportPage={workspace.reportPage}
              reportPageSize={workspace.reportPageSize}
              reportsTotalElements={workspace.reportsTotalElements}
              reportsTotalPages={workspace.reportsTotalPages}
              onScopeChange={workspace.setReportListScope}
              onToggleSortOrder={workspace.toggleReportSortOrder}
              onPageChange={workspace.setReportPage}
              onPageSizeChange={workspace.setReportPageSize}
              onRefresh={() => void workspace.loadReports()}
              onDownload={workspace.handleViewResult}
              onRetry={workspace.handleRetryReport}
              onArchiveToggle={workspace.toggleReportArchive}
              highlightReportId={workspace.highlightReportId}
            />
          )}

          {workspace.activePage === "scheduleReports" && (
            <ReportHistorySection
              title={scheduleForReports ? `Отчёты: ${scheduleForReports.name}` : "Созданные отчёты по шаблону"}
              onBack={() => workspace.setActivePage("schedules")}
              hideOriginFilter
              historyError={workspace.historyError}
              onDismissHistoryError={workspace.clearHistoryError}
              reports={workspace.reports}
              reportListScope={workspace.reportListScope}
              reportSortOrder={workspace.reportSortOrder}
              loading={workspace.loading}
              reportPage={workspace.reportPage}
              reportPageSize={workspace.reportPageSize}
              reportsTotalElements={workspace.reportsTotalElements}
              reportsTotalPages={workspace.reportsTotalPages}
              onScopeChange={workspace.setReportListScope}
              onToggleSortOrder={workspace.toggleReportSortOrder}
              onPageChange={workspace.setReportPage}
              onPageSizeChange={workspace.setReportPageSize}
              onRefresh={() => void workspace.loadReports()}
              onDownload={workspace.handleViewResult}
              onRetry={workspace.handleRetryReport}
              onArchiveToggle={workspace.toggleReportArchive}
            />
          )}

          {workspace.activePage === "create" && workspace.createStep === 2 && (
            <CreateReportStep2 model={workspace.step2Model} />
          )}

          {workspace.activePage === "createSchedule" && workspace.scheduleCreateStep === 2 && (
            <CreateReportStep2 model={workspace.scheduleWizard.step2Model} />
          )}

          {workspace.activePage === "create" && workspace.createStep === 3 && (
            <CreateReportStep3
              summary={workspace.step3Model.summary}
              selectedDiagramGroups={workspace.step3Model.selectedDiagramGroups}
              selectedDatasetCount={workspace.step3Model.selectedDatasetCount}
              selectedChartCount={workspace.step3Model.selectedChartCount}
              launchPhase={workspace.step3Model.launchPhase}
              creationMessage={workspace.step3Model.creationMessage}
              errorMessage={workspace.step3Model.errorMessage}
              completionMessage={workspace.step3Model.completionMessage}
              onBack={workspace.step3Model.onBack}
              onCancel={workspace.step3Model.onCancel}
              onLaunch={workspace.step3Model.onLaunch}
              onDownload={workspace.step3Model.onDownload}
              createdReportId={workspace.step3Model.createdReportId}
            />
          )}

          {workspace.activePage === "createSchedule" && workspace.scheduleCreateStep === 3 && (
            <CreateScheduleStep3
              editing={workspace.scheduleWizard.step3Model.editing}
              scheduleName={workspace.scheduleWizard.step3Model.scheduleName}
              outputFormat={workspace.scheduleWizard.step3Model.outputFormat}
              frequency={workspace.scheduleWizard.step3Model.frequency}
              periodOffsetDays={workspace.scheduleWizard.step3Model.periodOffsetDays}
              periodOffsetAnchor={workspace.scheduleWizard.step3Model.periodOffsetAnchor}
              selectedDiagramGroups={workspace.scheduleWizard.step3Model.selectedDiagramGroups}
              selectedDatasetCount={workspace.scheduleWizard.step3Model.selectedDatasetCount}
              selectedChartTemplateCount={workspace.scheduleWizard.step3Model.selectedChartTemplateCount}
              savePhase={workspace.scheduleWizard.step3Model.savePhase}
              wizardError={workspace.scheduleWizard.step3Model.wizardError}
              onBack={workspace.scheduleWizard.step3Model.onBack}
              onSave={workspace.scheduleWizard.step3Model.onSave}
              onDone={() => {
                workspace.scheduleWizard.step3Model.onDone();
                workspace.setActivePage("schedules");
              }}
            />
          )}
        </div>
      </div>
    </main>
  );
}

export default App;
