package com.diplom.report_backend.application.catalog.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.util.UUID;

public record CreateChartTemplateCommand(
        @NotNull UUID datasetId,
        @NotBlank String name,
        @NotBlank String chartType,
        @NotBlank String xField,
        String yField,
        String aggregationMode,
        String aggregation
) {
}
