package com.diplom.report_backend.application.report.llm;

public record  LlmCategorySlice(
        String token,
        String originalLabel,
        double value,
        double percentOfTotal
) {
}
