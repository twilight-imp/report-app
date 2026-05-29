package com.diplom.report_backend.adapters.persistence.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "chart_templates")
public class ChartTemplateEntity extends AuditedUuidEntity {

    private DatasetEntity dataset;

    private String name;

    private String chartType;

    private String xField;

    private String yField;

    private String aggregation;

    private boolean active;

    @Column(nullable = false)
    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    @Column(name = "chart_type", nullable = false)
    public String getChartType() {
        return chartType;
    }

    public void setChartType(String chartType) {
        this.chartType = chartType;
    }

    @Column(name = "x_field", nullable = false)
    public String getXField() {
        return xField;
    }

    public void setXField(String xField) {
        this.xField = xField;
    }

    @Column(name = "y_field", nullable = false)
    public String getYField() {
        return yField;
    }

    public void setYField(String yField) {
        this.yField = yField;
    }

    @Column()
    public String getAggregation() {
        return aggregation;
    }

    public void setAggregation(String aggregation) {
        this.aggregation = aggregation;
    }

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "dataset_id", nullable = false)
    public DatasetEntity getDataset() {
        return dataset;
    }

    public void setDataset(DatasetEntity dataset) {
        this.dataset = dataset;
    }

    @Column(name = "is_active", nullable = false)
    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }
}