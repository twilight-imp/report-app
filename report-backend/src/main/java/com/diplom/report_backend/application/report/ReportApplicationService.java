package com.diplom.report_backend.application.report;

import com.diplom.report_backend.application.exception.ApplicationException;
import com.diplom.report_backend.application.exception.ValidationException;
import com.diplom.report_backend.application.report.dto.CreateReportCommand;
import com.diplom.report_backend.application.report.dto.PagedReportViews;
import com.diplom.report_backend.application.report.dto.ReportDownloadFile;
import com.diplom.report_backend.application.report.dto.ReportResultView;
import com.diplom.report_backend.application.report.dto.ReportView;
import com.diplom.report_backend.application.report.port.ReportPersistencePort.ReportListSlice;
import com.diplom.report_backend.application.report.port.ChartRenderPort;
import com.diplom.report_backend.application.report.port.LlmDescriptionPort;
import com.diplom.report_backend.application.report.port.ReferenceDataPort;
import com.diplom.report_backend.application.report.port.ReportFilePort;
import com.diplom.report_backend.application.report.llm.LlmCalendarPeriod;
import com.diplom.report_backend.application.report.llm.LlmPeriodComparisonSummary;
import com.diplom.report_backend.application.report.port.ReportPersistencePort;
import com.diplom.report_backend.domain.report.model.Chart;
import com.diplom.report_backend.domain.report.model.Dataset;
import com.diplom.report_backend.domain.report.model.Report;
import com.diplom.report_backend.domain.report.exception.ReportDomainException;
import com.diplom.report_backend.domain.report.service.ReportFactory;
import com.diplom.report_backend.config.ReportObservability;
import com.diplom.report_backend.domain.report.service.ReportGenerationDomainService;
import com.diplom.report_backend.domain.report.model.ReportAggregate;
import com.diplom.report_backend.domain.report.model.ChartTemplate;
import com.diplom.report_backend.domain.report.model.TextDescription;
import io.micrometer.core.instrument.Timer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.diplom.report_backend.domain.report.enums.ReportStatus;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.UUID;

@Service
public class ReportApplicationService {

    private static final Logger log = LoggerFactory.getLogger(ReportApplicationService.class);

    private final ReportFactory reportFactory;
    private final ReportGenerationDomainService generationDomainService;
    private final ReportPersistencePort reportPersistencePort;
    private final ReferenceDataPort referenceDataPort;
    private final ChartRenderPort chartRenderPort;
    private final LlmDescriptionPort llmDescriptionPort;
    private final ReportFilePort reportFilePort;
    private final ReportGenerationLifecycle generationLifecycle;
    private final ReportChartDataValidator chartDataValidator;
    private final ReportStaleRecoveryService staleRecoveryService;
    private final ApplicationEventPublisher eventPublisher;
    private final ReportObservability observability;

    @Autowired
    public ReportApplicationService(
            ReportFactory reportFactory,
            ReportGenerationDomainService generationDomainService,
            ReportPersistencePort reportPersistencePort,
            ReferenceDataPort referenceDataPort,
            ChartRenderPort chartRenderPort,
            LlmDescriptionPort llmDescriptionPort,
            ReportFilePort reportFilePort,
            ReportGenerationLifecycle generationLifecycle,
            ReportChartDataValidator chartDataValidator,
            ReportStaleRecoveryService staleRecoveryService,
            ApplicationEventPublisher eventPublisher,
            ReportObservability observability
    ) {
        this.reportFactory = reportFactory;
        this.generationDomainService = generationDomainService;
        this.reportPersistencePort = reportPersistencePort;
        this.referenceDataPort = referenceDataPort;
        this.chartRenderPort = chartRenderPort;
        this.llmDescriptionPort = llmDescriptionPort;
        this.reportFilePort = reportFilePort;
        this.generationLifecycle = generationLifecycle;
        this.chartDataValidator = chartDataValidator;
        this.staleRecoveryService = staleRecoveryService;
        this.eventPublisher = eventPublisher;
        this.observability = observability;
    }

    @Transactional
    public ReportView create(CreateReportCommand command) {
        try {
            reportFactory.createDraft(
                    command.reportName(),
                    command.outputFormat(),
                    command.periodFrom(),
                    command.periodTo(),
                    command.createdByDisplayName(),
                    command.datasetIds(),
                    command.chartTemplateIds()
            );
            return toView(reportPersistencePort.create(command));
        } catch (ReportDomainException exception) {
            throw new ValidationException(exception.getMessage());
        }
    }



    public ReportView run(UUID reportId) {
        staleRecoveryService.recoverStaleReports();
        log.info("Report run accepted: id={}", reportId);
        generationLifecycle.begin(reportId);
        eventPublisher.publishEvent(new ReportGenerationRequested(reportId));
        return toView(reportPersistencePort.getById(reportId));
    }

    public void executeGeneration(UUID reportId) {
        log.info("Report generation executing: id={}", reportId);
        Timer.Sample sample = observability.startGeneration();
        long startedNanos = System.nanoTime();
        Report report = reportPersistencePort.getById(reportId);
        try {
            List<Dataset> datasets = referenceDataPort.findDatasetsByIds(report.datasetIds());
            List<ChartTemplate> templates = referenceDataPort.findReportTemplatesByIds(report.chartTemplateIds());

            List<Chart> charts = templates.stream()
                    .map(template -> chartRenderPort.render(
                            generationDomainService.findDatasetForTemplate(datasets, template),
                            template,
                            report.periodFrom(),
                            report.periodTo()
                    ))
                    .toList();

            chartDataValidator.ensurePeriodHasChartData(charts, templates);

            LlmCalendarPeriod calendarPeriod = com.diplom.report_backend.application.report.llm.LlmCalendarPeriodResolver
                    .resolve(report.periodFrom(), report.periodTo());

            List<TextDescription> descriptions = new ArrayList<>();
            for (int i = 0; i < templates.size(); i++) {
                ChartTemplate template = templates.get(i);
                Dataset dataset = generationDomainService.findDatasetForTemplate(datasets, template);
                Chart chart = generationDomainService.findChartForTemplate(charts, template);
                String comparisonHint = buildPeriodComparisonHint(
                        chartRenderPort,
                        template,
                        dataset,
                        chart,
                        calendarPeriod);
                descriptions.add(llmDescriptionPort.describe(
                        template,
                        chart,
                        dataset,
                        report.periodFrom(),
                        report.periodTo(),
                        i + 1,
                        comparisonHint
                ));
            }

            ReportFilePort.FileArtifact artifact = reportFilePort.buildAndStore(
                    new ReportAggregate(
                            report.id(),
                            report.reportName(),
                            report.outputFormat(),
                            report.periodFrom(),
                            report.periodTo(),
                            report.status(),
                            datasets,
                            templates,
                            charts,
                            descriptions
                    )
            );
            generationLifecycle.complete(report, charts, descriptions, artifact);
            observability.recordGenerationSuccess(sample);
            log.info(
                    "Report generation completed: id={}, durationMs={}",
                    reportId,
                    (System.nanoTime() - startedNanos) / 1_000_000
            );
        } catch (ApplicationException exception) {
            observability.recordGenerationFailure(sample);
            markGenerationFailed(reportId);
            log.warn(
                    "Report generation failed (application): id={}, durationMs={}, message={}",
                    reportId,
                    (System.nanoTime() - startedNanos) / 1_000_000,
                    exception.getMessage()
            );
        } catch (Exception exception) {
            observability.recordGenerationFailure(sample);
            markGenerationFailed(reportId);
            log.error(
                    "Report generation failed: id={}, durationMs={}",
                    reportId,
                    (System.nanoTime() - startedNanos) / 1_000_000,
                    exception
            );
        }
    }

    private void markGenerationFailed(UUID reportId) {
        try {
            Report current = reportPersistencePort.getById(reportId);
            if (current.status() == ReportStatus.IN_PROGRESS) {
                generationLifecycle.fail(current);
            }
        } catch (Exception exception) {
            log.error("Could not mark report as FAILED: id={}", reportId, exception);
        }
    }

    @Transactional
    public PagedReportViews findReportsPage(String scope, int page, int size, boolean newestFirst) {
        return findReportsPage(scope, page, size, newestFirst, null, null);
    }

    @Transactional(readOnly = true)
    public PagedReportViews findReportsPage(
            String scope,
            int page,
            int size,
            boolean newestFirst,
            UUID scheduleId,
            String origin
    ) {
        staleRecoveryService.recoverStaleReports();
        String normalized = scope == null || scope.isBlank() ? "active" : scope.trim().toLowerCase(Locale.ROOT);
        int safeSize = Math.min(Math.max(size, 1), 50);
        int safePage = Math.max(page, 0);
        ReportListSlice slice = reportPersistencePort.findReportsPage(
                normalized,
                safePage,
                safeSize,
                newestFirst,
                scheduleId,
                origin
        );
        return new PagedReportViews(
                slice.content().stream().map(this::toView).toList(),
                slice.totalElements(),
                slice.totalPages(),
                slice.page(),
                slice.size()
        );
    }

    @Transactional(readOnly = true)
    public ReportView findById(UUID reportId) {
        return toView(reportPersistencePort.getById(reportId));
    }

    @Transactional
    public ReportView archive(UUID reportId) {
        return toView(reportPersistencePort.setArchived(reportId, true));
    }

    @Transactional
    public ReportView restore(UUID reportId) {
        return toView(reportPersistencePort.setArchived(reportId, false));
    }

    @Transactional(readOnly = true)
    public ReportResultView getResult(UUID reportId) {
        return reportPersistencePort.getResult(reportId);
    }

    @Transactional(readOnly = true)
    public ReportDownloadFile downloadFile(UUID reportId, UUID fileId) {
        ReportPersistencePort.StoredFile file = reportPersistencePort.getStoredFile(reportId, fileId);
        ReportFilePort.FileContent content = reportFilePort.load(file.storageKey());
        return new ReportDownloadFile(file.fileName(), file.mimeType(), content.bytes());
    }

    private String buildPeriodComparisonHint(
            ChartRenderPort chartRenderPort,
            ChartTemplate template,
            Dataset dataset,
            Chart currentChart,
            LlmCalendarPeriod calendarPeriod
    ) {
        if (!calendarPeriod.comparable()) {
            return null;
        }
        try {
            Chart previousChart = chartRenderPort.render(
                    dataset,
                    template,
                    calendarPeriod.previousFrom(),
                    calendarPeriod.previousTo());
            if (!ReportChartDataInspector.hasRenderableData(previousChart)) {
                return null;
            }
            return LlmPeriodComparisonSummary.build(currentChart, previousChart, calendarPeriod).orElse(null);
        } catch (RuntimeException exception) {
            log.debug(
                    "Period comparison skipped for template {}: {}",
                    template.id(),
                    exception.getMessage());
            return null;
        }
    }

    private ReportView toView(Report report) {
        return new ReportView(
                report.id(),
                report.reportName(),
                report.outputFormat(),
                report.outputFormat().displayNameRu(),
                report.status(),
                report.status().displayNameRu(),
                report.periodFrom(),
                report.periodTo(),
                report.createdByDisplayName(),
                report.datasetIds(),
                report.chartTemplateIds(),
                report.fileNames(),
                report.archived(),
                report.createdAt(),
                report.startedAt(),
                report.finishedAt(),
                report.scheduleId(),
                report.scheduleName(),
                report.scheduled()
        );
    }
}
