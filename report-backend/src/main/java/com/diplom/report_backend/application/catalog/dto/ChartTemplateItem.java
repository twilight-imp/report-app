package com.diplom.report_backend.application.catalog.dto;

import java.util.UUID;

public record ChartTemplateItem(
        UUID id,
        UUID datasetId,
        String name,
        String chartType,
        String xField,
        String yField,
        String aggregation,
        boolean active
) {
}
