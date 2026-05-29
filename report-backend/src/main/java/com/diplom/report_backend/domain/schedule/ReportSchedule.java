package com.diplom.report_backend.domain.schedule;

import com.diplom.report_backend.domain.report.enums.ReportOutputFormat;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public class ReportSchedule {

    private final UUID id;
    private final String name;
    private final boolean enabled;
    private final boolean archived;
    private final ScheduleFrequency frequency;
    private final int periodOffsetDays;
    private final PeriodOffsetAnchor periodOffsetAnchor;
    private final ReportOutputFormat outputFormat;
    private final UUID ownerUserId;
    private final String createdByExternalId;
    private final String createdByDisplayName;
    private final List<UUID> datasetIds;
    private final List<String> datasetNames;
    private final List<UUID> chartTemplateIds;
    private final List<String> chartTemplateNames;
    private final Instant lastRunAt;
    private final Instant nextRunAt;
    private final Instant createdAt;
    private final Instant updatedAt;

    public ReportSchedule(
            UUID id,
            String name,
            boolean enabled,
            boolean archived,
            ScheduleFrequency frequency,
            int periodOffsetDays,
            PeriodOffsetAnchor periodOffsetAnchor,
            ReportOutputFormat outputFormat,
            UUID ownerUserId,
            String createdByExternalId,
            String createdByDisplayName,
            List<UUID> datasetIds,
            List<String> datasetNames,
            List<UUID> chartTemplateIds,
            List<String> chartTemplateNames,
            Instant lastRunAt,
            Instant nextRunAt,
            Instant createdAt,
            Instant updatedAt
    ) {
        this.id = id;
        this.name = name;
        this.enabled = enabled;
        this.archived = archived;
        this.frequency = frequency;
        this.periodOffsetDays = periodOffsetDays;
        this.periodOffsetAnchor = periodOffsetAnchor;
        this.outputFormat = outputFormat;
        this.ownerUserId = ownerUserId;
        this.createdByExternalId = createdByExternalId;
        this.createdByDisplayName = createdByDisplayName;
        this.datasetIds = List.copyOf(datasetIds);
        this.datasetNames = List.copyOf(datasetNames);
        this.chartTemplateIds = List.copyOf(chartTemplateIds);
        this.chartTemplateNames = List.copyOf(chartTemplateNames);
        this.lastRunAt = lastRunAt;
        this.nextRunAt = nextRunAt;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    public boolean canRun() {
        return enabled && !archived;
    }

    public void ensureCanRun() {
        if (!canRun()) {
            throw new IllegalStateException("Report schedule is disabled or archived");
        }
    }

    public UUID id() {
        return id;
    }

    public String name() {
        return name;
    }

    public boolean enabled() {
        return enabled;
    }

    public boolean archived() {
        return archived;
    }

    public ScheduleFrequency frequency() {
        return frequency;
    }

    public int periodOffsetDays() {
        return periodOffsetDays;
    }

    public PeriodOffsetAnchor periodOffsetAnchor() {
        return periodOffsetAnchor;
    }

    public ReportOutputFormat outputFormat() {
        return outputFormat;
    }

    public UUID ownerUserId() {
        return ownerUserId;
    }

    public String createdByExternalId() {
        return createdByExternalId;
    }

    public String createdByDisplayName() {
        return createdByDisplayName;
    }

    public List<UUID> datasetIds() {
        return datasetIds;
    }

    public List<String> datasetNames() {
        return datasetNames;
    }

    public List<UUID> chartTemplateIds() {
        return chartTemplateIds;
    }

    public List<String> chartTemplateNames() {
        return chartTemplateNames;
    }

    public Instant lastRunAt() {
        return lastRunAt;
    }

    public Instant nextRunAt() {
        return nextRunAt;
    }

    public Instant createdAt() {
        return createdAt;
    }

    public Instant updatedAt() {
        return updatedAt;
    }
}
