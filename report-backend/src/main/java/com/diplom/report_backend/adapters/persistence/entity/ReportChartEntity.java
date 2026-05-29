package com.diplom.report_backend.adapters.persistence.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.Lob;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "report_charts")
public class ReportChartEntity extends AuditedUuidEntity {

    private ReportEntity report;

    private ChartTemplateEntity chartTemplate;

    private String title;

    private String dataRef;

    public void setReport(ReportEntity report) {
        this.report = report;
    }

    public void setChartTemplate(ChartTemplateEntity chartTemplate) {
        this.chartTemplate = chartTemplate;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public void setDataRef(String dataRef) {
        this.dataRef = dataRef;
    }

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "chart_template_id", nullable = false)
    public ChartTemplateEntity getChartTemplate() {
        return chartTemplate;
    }

    @Column(nullable = false)
    public String getTitle() {
        return title;
    }

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "report_id", nullable = false)
    public ReportEntity getReport() {
        return report;
    }

    @Column(name = "data_ref", nullable = false, columnDefinition = "text")
    public String getDataRef() {
        return dataRef;
    }
}
