package com.diplom.report_backend.domain.report.model;
import java.util.UUID;

public record ChartTemplate(
        UUID id,
        String name,
        String chartType,
        String xField,
        String yField,
        String aggregation,
        UUID datasetId
) {
}
