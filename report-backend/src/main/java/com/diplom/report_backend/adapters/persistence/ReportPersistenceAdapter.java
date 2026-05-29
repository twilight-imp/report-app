package com.diplom.report_backend.adapters.persistence;

import com.diplom.report_backend.adapters.persistence.entity.ChartTemplateEntity;
import com.diplom.report_backend.adapters.persistence.entity.DatasetEntity;
import com.diplom.report_backend.adapters.persistence.entity.ReportChartEntity;
import com.diplom.report_backend.adapters.persistence.entity.ReportEntity;
import com.diplom.report_backend.adapters.persistence.entity.ReportFileEntity;
import com.diplom.report_backend.adapters.persistence.entity.ReportTextDescriptionEntity;
import com.diplom.report_backend.adapters.persistence.entity.UserEntity;
import com.diplom.report_backend.adapters.persistence.repository.ChartTemplateJpaRepository;
import com.diplom.report_backend.adapters.persistence.repository.DatasetJpaRepository;
import com.diplom.report_backend.adapters.persistence.repository.ReportChartJpaRepository;
import com.diplom.report_backend.adapters.persistence.repository.ReportFileJpaRepository;
import com.diplom.report_backend.adapters.persistence.repository.ReportJpaRepository;
import com.diplom.report_backend.adapters.persistence.repository.ReportScheduleJpaRepository;
import com.diplom.report_backend.adapters.persistence.repository.ReportTextDescriptionJpaRepository;
import com.diplom.report_backend.adapters.persistence.repository.UserJpaRepository;
import com.diplom.report_backend.application.report.dto.CreateReportCommand;
import com.diplom.report_backend.application.report.dto.ReportResultView;
import com.diplom.report_backend.application.report.port.ReportFilePort;
import com.diplom.report_backend.application.report.port.ReportPersistencePort;
import com.diplom.report_backend.domain.report.model.Chart;
import com.diplom.report_backend.domain.report.model.Report;
import com.diplom.report_backend.application.exception.NotFoundException;
import com.diplom.report_backend.application.exception.ValidationException;
import com.diplom.report_backend.domain.report.enums.ReportStatus;
import com.diplom.report_backend.domain.report.model.TextDescription;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.UUID;

@Component
public class ReportPersistenceAdapter implements ReportPersistencePort {
    private static final int MAX_REPORT_CHART_TITLE_LENGTH = 255;

    private final ReportJpaRepository reportRepository;
    private final ReportScheduleJpaRepository scheduleRepository;
    private final UserJpaRepository userRepository;
    private final DatasetJpaRepository datasetRepository;
    private final ChartTemplateJpaRepository chartTemplateRepository;
    private final ReportChartJpaRepository reportChartRepository;
    private final ReportTextDescriptionJpaRepository reportTextDescriptionRepository;
    private final ReportFileJpaRepository reportFileRepository;

    public ReportPersistenceAdapter(
            ReportJpaRepository reportRepository,
            ReportScheduleJpaRepository scheduleRepository,
            UserJpaRepository userRepository,
            DatasetJpaRepository datasetRepository,
            ChartTemplateJpaRepository chartTemplateRepository,
            ReportChartJpaRepository reportChartRepository,
            ReportTextDescriptionJpaRepository reportTextDescriptionRepository,
            ReportFileJpaRepository reportFileRepository
    ) {
        this.reportRepository = reportRepository;
        this.scheduleRepository = scheduleRepository;
        this.userRepository = userRepository;
        this.datasetRepository = datasetRepository;
        this.chartTemplateRepository = chartTemplateRepository;
        this.reportChartRepository = reportChartRepository;
        this.reportTextDescriptionRepository = reportTextDescriptionRepository;
        this.reportFileRepository = reportFileRepository;
    }

    @Override
    @Transactional
    public Report create(CreateReportCommand command) {
        UserEntity user = userRepository.findByExternalId(command.createdByExternalId())
                .orElseGet(() -> createUser(command.createdByExternalId(), command.createdByDisplayName()));
        List<DatasetEntity> datasets = datasetRepository.findAllById(command.datasetIds());
        if (datasets.size() != command.datasetIds().size()) {
            throw new ValidationException("One or more datasets not found");
        }
        List<ChartTemplateEntity> chartTemplates = chartTemplateRepository.findAllById(command.chartTemplateIds());
        if (chartTemplates.size() != command.chartTemplateIds().size()) {
            throw new ValidationException("One or more chart templates not found");
        }
        ReportEntity entity = new ReportEntity();
        entity.setId(UUID.randomUUID());
        entity.setCreatedBy(user);
        entity.setReportName(command.reportName().trim());
        entity.setOutputFormat(command.outputFormat());
        entity.setPeriodFrom(command.periodFrom());
        entity.setPeriodTo(command.periodTo());
        entity.setStatus(ReportStatus.CREATED);
        entity.setArchived(false);
        entity.setCreatedAt(Instant.now());
        entity.getDatasets().addAll(datasets);
        entity.getChartTemplates().addAll(chartTemplates);
        if (command.scheduleId() != null) {
            entity.setSchedule(scheduleRepository.findById(command.scheduleId())
                    .orElseThrow(() -> new ValidationException("Report schedule not found")));
        }
        return toDomain(reportRepository.save(entity));
    }

    @Override
    @Transactional(readOnly = true)
    public Report getById(UUID reportId) {
        return toDomain(load(reportId));
    }

    @Override
    @Transactional(readOnly = true)
    public List<Report> findActiveReports() {
        return reportRepository.findByArchivedIsFalse().stream().map(this::toDomain).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<Report> findArchivedReports() {
        return reportRepository.findByArchivedIsTrue().stream().map(this::toDomain).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public ReportListSlice findReportsPage(String scope, int page, int size, boolean newestFirst) {
        return findReportsPage(scope, page, size, newestFirst, null, null);
    }

    @Override
    @Transactional(readOnly = true)
    public ReportListSlice findReportsPage(
            String scope,
            int page,
            int size,
            boolean newestFirst,
            UUID scheduleId,
            String origin
    ) {
        String normalized = scope == null || scope.isBlank() ? "active" : scope.trim().toLowerCase(Locale.ROOT);
        String normalizedOrigin = origin == null || origin.isBlank() ? "all" : origin.trim().toLowerCase(Locale.ROOT);
        Sort.Direction direction = newestFirst ? Sort.Direction.DESC : Sort.Direction.ASC;
        Pageable pageable = PageRequest.of(
                page,
                size,
                Sort.by(direction, "createdAt").and(Sort.by(direction, "id"))
        );
        Page<ReportEntity> result;
        if (scheduleId != null) {
            result = reportRepository.findByArchivedIsFalseAndScheduleId(scheduleId, pageable);
        } else {
            result = switch (normalized) {
                case "archived" -> switch (normalizedOrigin) {
                    case "manual" -> reportRepository.findByArchivedIsTrueAndScheduleIsNull(pageable);
                    case "scheduled" -> reportRepository.findByArchivedIsTrueAndScheduleIsNotNull(pageable);
                    default -> reportRepository.findByArchivedIsTrue(pageable);
                };
                case "all" -> reportRepository.findAll(pageable);
                default -> switch (normalizedOrigin) {
                    case "manual" -> reportRepository.findByArchivedIsFalseAndScheduleIsNull(pageable);
                    case "scheduled" -> reportRepository.findByArchivedIsFalseAndScheduleIsNotNull(pageable);
                    default -> reportRepository.findByArchivedIsFalse(pageable);
                };
            };
        }
        return new ReportPersistencePort.ReportListSlice(
                result.getContent().stream().map(this::toDomain).toList(),
                result.getTotalElements(),
                result.getTotalPages(),
                result.getNumber(),
                result.getSize()
        );
    }

    @Override
    @Transactional(readOnly = true)
    public ReportResultView getResult(UUID reportId) {
        load(reportId);
        return new ReportResultView(
                reportId,
                reportChartRepository.findByReport_Id(reportId).stream()
                        .map(item -> new ReportResultView.ChartItem(
                                item.getChartTemplate().getId(),
                                item.getTitle(),
                                item.getDataRef(),
                                item.getCreatedAt()
                        ))
                        .toList(),
                reportTextDescriptionRepository.findByReport_Id(reportId).stream()
                        .map(item -> new ReportResultView.TextItem(
                                item.getChartTemplate().getId(),
                                item.getLlmModel(),
                                item.getContent(),
                                item.getCreatedAt()
                        ))
                        .toList(),
                reportFileRepository.findByReport_Id(reportId).stream()
                        .map(item -> new ReportResultView.FileItem(
                                item.getId(),
                                item.getFileName(),
                                item.getMimeType(),
                                item.getFileSizeBytes(),
                                item.getCreatedAt()
                        ))
                        .toList()
        );
    }

    @Override
    @Transactional(readOnly = true)
    public StoredFile getStoredFile(UUID reportId, UUID fileId) {
        ReportFileEntity file = reportFileRepository.findByIdAndReport_Id(fileId, reportId)
                .orElseThrow(() -> new NotFoundException("File not found"));
        return new StoredFile(
                file.getId(),
                file.getFileName(),
                file.getMimeType(),
                file.getFileSizeBytes(),
                file.getStorageKey()
        );
    }

    @Override
    @Transactional
    public void saveStatus(Report report) {
        ReportEntity entity = load(report.id());
        entity.setStatus(report.status());
        entity.setStartedAt(report.startedAt());
        entity.setFinishedAt(report.finishedAt());
        entity.setArchived(report.archived());
        reportRepository.save(entity);
    }

    @Override
    @Transactional
    public Report setArchived(UUID reportId, boolean archived) {
        ReportEntity entity = load(reportId);
        entity.setArchived(archived);
        return toDomain(reportRepository.save(entity));
    }

    @Override
    @Transactional
    public void saveGenerationResult(
            Report report,
            List<Chart> charts,
            List<TextDescription> descriptions,
            ReportFilePort.FileArtifact artifact
    ) {
        ReportEntity entity = load(report.id());
        entity.setStatus(report.status());
        entity.setStartedAt(report.startedAt());
        entity.setFinishedAt(report.finishedAt());

        for (Chart chart : charts) {
            ChartTemplateEntity template = entity.getChartTemplates().stream()
                    .filter(item -> item.getId().equals(chart.templateId()))
                    .findFirst()
                    .orElseThrow(() -> new ValidationException("Chart template not found in report"));
            ReportChartEntity chartEntity = new ReportChartEntity();
            chartEntity.setId(UUID.randomUUID());
            chartEntity.setReport(entity);
            chartEntity.setChartTemplate(template);
            chartEntity.setTitle(trimToMax(chart.title(), MAX_REPORT_CHART_TITLE_LENGTH));
            chartEntity.setDataRef(chart.dataRef());
            chartEntity.setCreatedAt(Instant.now());
            reportChartRepository.save(chartEntity);
        }

        for (TextDescription description : descriptions) {
            ChartTemplateEntity template = entity.getChartTemplates().stream()
                    .filter(item -> item.getId().equals(description.chartTemplateId()))
                    .findFirst()
                    .orElseThrow(() -> new ValidationException("Description template not found in report"));
            ReportTextDescriptionEntity descriptionEntity = new ReportTextDescriptionEntity();
            descriptionEntity.setId(UUID.randomUUID());
            descriptionEntity.setReport(entity);
            descriptionEntity.setChartTemplate(template);
            descriptionEntity.setLlmModel(description.llmModel());
            descriptionEntity.setContent(description.content());
            descriptionEntity.setCreatedAt(Instant.now());
            reportTextDescriptionRepository.save(descriptionEntity);
        }

        ReportFileEntity fileEntity = new ReportFileEntity();
        fileEntity.setId(UUID.randomUUID());
        fileEntity.setReport(entity);
        fileEntity.setStorageKey(artifact.storageKey());
        fileEntity.setFileName(artifact.fileName());
        fileEntity.setMimeType(artifact.mimeType());
        fileEntity.setFileSizeBytes(artifact.fileSizeBytes());
        fileEntity.setCreatedAt(Instant.now());
        entity.getFiles().add(fileEntity);
        reportRepository.save(entity);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Report> findStaleReports(ReportStatus status, Instant createdBefore) {
        return reportRepository.findByStatusAndArchivedIsFalseAndCreatedAtBefore(status, createdBefore).stream()
                .map(this::toDomain)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<Report> findStaleInProgressReports(Instant startedBefore) {
        return reportRepository.findStaleInProgress(startedBefore).stream()
                .map(this::toDomain)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<UUID> findOwnerUserId(UUID reportId) {
        return reportRepository.findOwnerUserIdByReportId(reportId);
    }

    private UserEntity createUser(String externalId, String displayName) {
        UserEntity user = new UserEntity();
        user.setId(UUID.randomUUID());
        user.setExternalId(externalId);
        user.setDisplayName(displayName);
        return userRepository.save(user);
    }

    private ReportEntity load(UUID reportId) {
        return reportRepository.findById(reportId)
                .orElseThrow(() -> new NotFoundException("Report not found"));
    }

    private Report toDomain(ReportEntity entity) {
        UUID scheduleId = entity.getSchedule() != null ? entity.getSchedule().getId() : null;
        String scheduleName = entity.getSchedule() != null ? entity.getSchedule().getName() : null;
        return new Report(
                entity.getId(),
                entity.getReportName(),
                entity.getOutputFormat(),
                entity.getPeriodFrom(),
                entity.getPeriodTo(),
                entity.getCreatedBy().getDisplayName(),
                entity.getDatasets().stream().map(DatasetEntity::getId).toList(),
                entity.getChartTemplates().stream().map(ChartTemplateEntity::getId).toList(),
                entity.getFiles().stream().map(ReportFileEntity::getFileName).toList(),
                entity.isArchived(),
                entity.getStatus(),
                entity.getCreatedAt(),
                entity.getStartedAt(),
                entity.getFinishedAt(),
                scheduleId,
                scheduleName
        );
    }

    private String trimToMax(String value, int maxLength) {
        if (value == null) {
            return "";
        }
        if (value.length() <= maxLength) {
            return value;
        }
        if (maxLength <= 3) {
            return value.substring(0, maxLength);
        }
        return value.substring(0, maxLength - 3) + "...";
    }
}
