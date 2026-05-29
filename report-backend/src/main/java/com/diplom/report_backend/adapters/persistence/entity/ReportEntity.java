package com.diplom.report_backend.adapters.persistence.entity;

import com.diplom.report_backend.domain.report.enums.ReportOutputFormat;
import com.diplom.report_backend.domain.report.enums.ReportStatus;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderColumn;
import jakarta.persistence.Table;

import java.time.Instant;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "reports")
public class ReportEntity extends AuditedUuidEntity {

    private UserEntity createdBy;

    private String reportName;

    private ReportOutputFormat outputFormat;

    private LocalDate periodFrom;

    private LocalDate periodTo;

    private ReportStatus status;

    private Instant startedAt;

    private Instant finishedAt;

    private boolean archived;

    private ReportScheduleEntity schedule;

    private List<DatasetEntity> datasets = new ArrayList<>();

    private List<ChartTemplateEntity> chartTemplates = new ArrayList<>();

    private List<ReportFileEntity> files = new ArrayList<>();

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "created_by", nullable = false)
    public UserEntity getCreatedBy() {
        return createdBy;
    }

    public void setCreatedBy(UserEntity createdBy) {
        this.createdBy = createdBy;
    }

    @Column(name = "report_name", nullable = false)
    public String getReportName() {
        return reportName;
    }

    public void setReportName(String reportName) {
        this.reportName = reportName;
    }

    @Enumerated(EnumType.STRING)
    @Column(name = "output_format", nullable = false, length = 16)
    public ReportOutputFormat getOutputFormat() {
        return outputFormat;
    }

    public void setOutputFormat(ReportOutputFormat outputFormat) {
        this.outputFormat = outputFormat;
    }

    @Column(name = "period_from", nullable = false)
    public LocalDate getPeriodFrom() {
        return periodFrom;
    }

    public void setPeriodFrom(LocalDate periodFrom) {
        this.periodFrom = periodFrom;
    }

    @Column(name = "period_to", nullable = false)
    public LocalDate getPeriodTo() {
        return periodTo;
    }

    public void setPeriodTo(LocalDate periodTo) {
        this.periodTo = periodTo;
    }

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 64)
    public ReportStatus getStatus() {
        return status;
    }

    public void setStatus(ReportStatus status) {
        this.status = status;
    }

    @Column(name = "started_at")
    public Instant getStartedAt() {
        return startedAt;
    }

    public void setStartedAt(Instant startedAt) {
        this.startedAt = startedAt;
    }

    @Column(name = "finished_at")
    public Instant getFinishedAt() {
        return finishedAt;
    }

    public void setFinishedAt(Instant finishedAt) {
        this.finishedAt = finishedAt;
    }

    @ManyToMany
    @JoinTable(
            name = "report_dataset",
            joinColumns = @JoinColumn(name = "report_id"),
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
            name = "report_chart_template",
            joinColumns = @JoinColumn(name = "report_id"),
            inverseJoinColumns = @JoinColumn(name = "chart_template_id")
    )
    @OrderColumn(name = "sort_order")
    public List<ChartTemplateEntity> getChartTemplates() {
        return chartTemplates;
    }

    public void setChartTemplates(List<ChartTemplateEntity> chartTemplates) {
        this.chartTemplates = chartTemplates != null ? chartTemplates : new ArrayList<>();
    }

    @OneToMany(mappedBy = "report", cascade = CascadeType.ALL, orphanRemoval = true)
    public List<ReportFileEntity> getFiles() {
        return files;
    }

    public void setFiles(List<ReportFileEntity> files) {
        this.files = files != null ? files : new ArrayList<>();
    }

    @Column(name = "is_archived", nullable = false)
    public boolean isArchived() {
        return archived;
    }

    public void setArchived(boolean archived) {
        this.archived = archived;
    }

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "schedule_id")
    public ReportScheduleEntity getSchedule() {
        return schedule;
    }

    public void setSchedule(ReportScheduleEntity schedule) {
        this.schedule = schedule;
    }
}
