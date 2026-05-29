package com.diplom.report_backend.adapters.persistence.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "report_text_descriptions")
public class ReportTextDescriptionEntity extends AuditedUuidEntity {

    private ReportEntity report;

    private ChartTemplateEntity chartTemplate;

    private String llmModel;

    private String content;

    public void setReport(ReportEntity report) {
        this.report = report;
    }

    public void setChartTemplate(ChartTemplateEntity chartTemplate) {
        this.chartTemplate = chartTemplate;
    }

    public void setLlmModel(String llmModel) {
        this.llmModel = llmModel;
    }

    public void setContent(String content) {
        this.content = content;
    }

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "chart_template_id", nullable = false)
    public ChartTemplateEntity getChartTemplate() {
        return chartTemplate;
    }

    @Column(name = "llm_model", nullable = false)
    public String getLlmModel() {
        return llmModel;
    }

    @Column(nullable = false, columnDefinition = "text")
    public String getContent() {
        return content;
    }

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "report_id", nullable = false)
    public ReportEntity getReport() {
        return report;
    }
}
