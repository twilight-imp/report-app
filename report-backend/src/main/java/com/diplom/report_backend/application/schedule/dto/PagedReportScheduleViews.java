package com.diplom.report_backend.application.schedule.dto;

import java.util.List;

public record PagedReportScheduleViews(
        List<ReportScheduleView> content,
        long totalElements,
        int totalPages,
        int page,
        int size
) {
}
