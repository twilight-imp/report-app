package com.diplom.report_backend.application.report.dto;

import java.util.List;

public record PagedReportViews(
        List<ReportView> content,
        long totalElements,
        int totalPages,
        int page,
        int size
) {
}
