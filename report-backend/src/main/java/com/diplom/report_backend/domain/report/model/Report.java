package com.diplom.report_backend.domain.report.model;

import com.diplom.report_backend.domain.report.exception.ReportDomainException;
import com.diplom.report_backend.domain.report.value.ReportName;
import com.diplom.report_backend.domain.report.enums.ReportOutputFormat;
import com.diplom.report_backend.domain.report.value.ReportPeriod;
import com.diplom.report_backend.domain.report.enums.ReportStatus;

import java.time.Instant;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

public class Report {

    private final UUID id;
    private final ReportName reportName;
    private final ReportOutputFormat outputFormat;
    private final ReportPeriod period;
    private final String createdByDisplayName;
    private final List<UUID> datasetIds;
    private final List<UUID> chartTemplateIds;
    private final List<String> fileNames;
    private boolean archived;
    private final UUID scheduleId;
    private final String scheduleName;

    private ReportStatus status;
    private final Instant createdAt;
    private Instant startedAt;
    private Instant finishedAt;

    public Report(
            UUID id,
            String reportName,
            ReportOutputFormat outputFormat,
            LocalDate periodFrom,
            LocalDate periodTo,
            String createdByDisplayName,
            List<UUID> datasetIds,
            List<UUID> chartTemplateIds,
            List<String> fileNames,
            boolean archived,
            ReportStatus status,
            Instant createdAt,
            Instant startedAt,
            Instant finishedAt
    ) {
        this(
                id,
                reportName,
                outputFormat,
                periodFrom,
                periodTo,
                createdByDisplayName,
                datasetIds,
                chartTemplateIds,
                fileNames,
                archived,
                status,
                createdAt,
                startedAt,
                finishedAt,
                null,
                null
        );
    }

    public Report(
            UUID id,
            String reportName,
            ReportOutputFormat outputFormat,
            LocalDate periodFrom,
            LocalDate periodTo,
            String createdByDisplayName,
            List<UUID> datasetIds,
            List<UUID> chartTemplateIds,
            List<String> fileNames,
            boolean archived,
            ReportStatus status,
            Instant createdAt,
            Instant startedAt,
            Instant finishedAt,
            UUID scheduleId,
            String scheduleName
    ) {
        this.id = id;
        this.reportName = ReportName.of(reportName);
        this.outputFormat = outputFormat;
        this.period = ReportPeriod.of(periodFrom, periodTo);
        this.createdByDisplayName = createdByDisplayName;
        this.datasetIds = new ArrayList<>(datasetIds);
        this.chartTemplateIds = new ArrayList<>(chartTemplateIds);
        this.fileNames = new ArrayList<>(fileNames);
        this.archived = archived;
        this.scheduleId = scheduleId;
        this.scheduleName = scheduleName;
        this.status = status;
        this.createdAt = Objects.requireNonNullElse(createdAt, Instant.EPOCH);
        this.startedAt = startedAt;
        this.finishedAt = finishedAt;
    }

    public Report(
            UUID id,
            String reportName,
            ReportOutputFormat outputFormat,
            LocalDate periodFrom,
            LocalDate periodTo,
            String createdByDisplayName,
            List<UUID> datasetIds,
            List<UUID> chartTemplateIds,
            List<String> fileNames,
            ReportStatus status,
            Instant createdAt,
            Instant startedAt,
            Instant finishedAt
    ) {
        this(
                id,
                reportName,
                outputFormat,
                periodFrom,
                periodTo,
                createdByDisplayName,
                datasetIds,
                chartTemplateIds,
                fileNames,
                false,
                status,
                createdAt,
                startedAt,
                finishedAt
        );
    }

    public void validateForCreation() {
        if (datasetIds.isEmpty()) {
            throw new ReportDomainException("At least one dataset is required");
        }
        if (chartTemplateIds.isEmpty()) {
            throw new ReportDomainException("At least one chart template is required");
        }
    }

    public void startGeneration(Instant startedAt) {
        if (status == ReportStatus.IN_PROGRESS) {
            throw new ReportDomainException("Report is already in progress");
        }
        if (status == ReportStatus.COMPLETED) {
            throw new ReportDomainException("Completed report cannot be started again");
        }
        if (status == ReportStatus.FAILED) {this.finishedAt = null;}
        this.status = ReportStatus.IN_PROGRESS;
        this.startedAt = startedAt;
    }


    public void forceFail(Instant finishedAt) {
        if (status == ReportStatus.COMPLETED) {
            throw new ReportDomainException("Completed report cannot be failed");
        }
        this.status = ReportStatus.FAILED;
        this.finishedAt = finishedAt;
    }

    public boolean canStartGeneration() {
        return status == ReportStatus.CREATED || status == ReportStatus.FAILED;
    }

    public void completeGeneration(Instant finishedAt, String fileName) {
        if (status != ReportStatus.IN_PROGRESS) {
            throw new ReportDomainException("Only IN_PROGRESS report can be completed");
        }
        this.status = ReportStatus.COMPLETED;
        this.finishedAt = finishedAt;
        this.fileNames.add(fileName);
    }

    public void failGeneration(Instant finishedAt) {
        if (status != ReportStatus.IN_PROGRESS) {
            throw new ReportDomainException("Only IN_PROGRESS report can be failed");
        }
        this.status = ReportStatus.FAILED;
        this.finishedAt = finishedAt;
    }

    public void setArchived(boolean archived) {
        this.archived = archived;
    }

    public UUID id() { return id; }
    public String reportName() { return reportName.value(); }
    public ReportOutputFormat outputFormat() { return outputFormat; }
    public LocalDate periodFrom() { return period.from(); }
    public LocalDate periodTo() { return period.to(); }
    public String createdByDisplayName() { return createdByDisplayName; }
    public List<UUID> datasetIds() { return List.copyOf(datasetIds); }
    public List<UUID> chartTemplateIds() { return List.copyOf(chartTemplateIds); }
    public List<String> fileNames() { return List.copyOf(fileNames); }
    public boolean archived() { return archived; }
    public ReportStatus status() { return status; }
    public Instant createdAt() { return createdAt; }
    public Instant startedAt() { return startedAt; }
    public Instant finishedAt() { return finishedAt; }
    public ReportName reportNameValue() { return reportName; }
    public ReportPeriod periodValue() { return period; }
    public UUID scheduleId() { return scheduleId; }
    public String scheduleName() { return scheduleName; }
    public boolean scheduled() { return scheduleId != null; }
}
