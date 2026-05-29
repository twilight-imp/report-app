package com.diplom.report_backend.domain.report.model;
import java.util.UUID;

public record Dataset(
        UUID id,
        String name,
        String sourceType,
        String sourceName,
        String dateField
) {
}
