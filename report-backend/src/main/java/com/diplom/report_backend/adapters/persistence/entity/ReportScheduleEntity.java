package com.diplom.report_backend.adapters.persistence.entity;

import com.diplom.report_backend.domain.schedule.PeriodOffsetAnchor;
import com.diplom.report_backend.domain.schedule.ScheduleFrequency;
import com.diplom.report_backend.domain.report.enums.ReportOutputFormat;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OrderColumn;
import jakarta.persistence.Table;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "report_schedules")
public class ReportScheduleEntity extends AuditedUuidEntity {

    private String name;
    private boolean enabled = true;
    private boolean archived;
    private ScheduleFrequency frequency;
    private int periodOffsetDays;
    private PeriodOffsetAnchor periodOffsetAnchor;
    private ReportOutputFormat outputFormat;
    private UserEntity createdBy;
    private Instant lastRunAt;
    private Instant nextRunAt;
    private Instant updatedAt;
    private List<DatasetEntity> datasets = new ArrayList<>();
    private List<ChartTemplateEntity> chartTemplates = new ArrayList<>();

    @Column(nullable = false)
    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    @Column(nullable = false)
    public boolean isEnabled() {
        return enabled;
    }

    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }

    @Column(name = "archived", nullable = false)
    public boolean isArchived() {
        return archived;
    }

    public void setArchived(boolean archived) {
        this.archived = archived;
    }

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 32)
    public ScheduleFrequency getFrequency() {
        return frequency;
    }

    public void setFrequency(ScheduleFrequency frequency) {
        this.frequency = frequency;
    }

    @Column(name = "period_offset_days", nullable = false)
    public int getPeriodOffsetDays() {
        return periodOffsetDays;
    }

    public void setPeriodOffsetDays(int periodOffsetDays) {
        this.periodOffsetDays = periodOffsetDays;
    }

    @Enumerated(EnumType.STRING)
    @Column(name = "period_offset_anchor", nullable = false, length = 32)
    public PeriodOffsetAnchor getPeriodOffsetAnchor() {
        return periodOffsetAnchor;
    }

    public void setPeriodOffsetAnchor(PeriodOffsetAnchor periodOffsetAnchor) {
        this.periodOffsetAnchor = periodOffsetAnchor;
    }

    @Enumerated(EnumType.STRING)
    @Column(name = "output_format", nullable = false, length = 16)
    public ReportOutputFormat getOutputFormat() {
        return outputFormat;
    }

    public void setOutputFormat(ReportOutputFormat outputFormat) {
        this.outputFormat = outputFormat;
    }

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "created_by", nullable = false)
    public UserEntity getCreatedBy() {
        return createdBy;
    }

    public void setCreatedBy(UserEntity createdBy) {
        this.createdBy = createdBy;
    }

    @Column(name = "last_run_at")
    public Instant getLastRunAt() {
        return lastRunAt;
    }

    public void setLastRunAt(Instant lastRunAt) {
        this.lastRunAt = lastRunAt;
    }

    @Column(name = "next_run_at")
    public Instant getNextRunAt() {
        return nextRunAt;
    }

    public void setNextRunAt(Instant nextRunAt) {
        this.nextRunAt = nextRunAt;
    }

    @Column(name = "updated_at", nullable = false)
    public Instant getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(Instant updatedAt) {
        this.updatedAt = updatedAt;
    }

    @ManyToMany
    @JoinTable(
            name = "report_schedule_dataset",
            joinColumns = @JoinColumn(name = "schedule_id"),
            inverseJoinColumns = @JoinColumn(name = "dataset_id")
    )
    public List<DatasetEntity> getDatasets() {
        return datasets;
    }

    public void setDatasets(List<DatasetEntity> datasets) {
        this.datasets = datasets != null ? datasets : new ArrayList<>();
    }

    @ManyToMany
    @JoinTable(
            name = "report_schedule_chart_template",
            joinColumns = @JoinColumn(name = "schedule_id"),
            inverseJoinColumns = @JoinColumn(name = "chart_template_id")
    )
    @OrderColumn(name = "sort_order")
    public List<ChartTemplateEntity> getChartTemplates() {
        return chartTemplates;
    }

    public void setChartTemplates(List<ChartTemplateEntity> chartTemplates) {
        this.chartTemplates = chartTemplates != null ? chartTemplates : new ArrayList<>();
    }
}
