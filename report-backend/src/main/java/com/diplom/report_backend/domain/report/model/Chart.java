package com.diplom.report_backend.domain.report.model;
import java.util.UUID;

public record Chart(
        UUID templateId,
        String title,
        String chartType,
        String dataRef
) {
}
