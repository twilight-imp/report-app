package com.diplom.report_backend.application.catalog.dto;

public record UpdateChartTemplateCommand(
        String name,
        String chartType,
        String xField,
        String yField,
        String aggregationMode,
        String aggregation
) {
}
