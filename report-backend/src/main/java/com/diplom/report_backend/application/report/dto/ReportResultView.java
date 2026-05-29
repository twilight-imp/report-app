package com.diplom.report_backend.application.report.dto;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public record ReportResultView(
        UUID reportId,
        List<ChartItem> charts,
        List<TextItem> descriptions,
        List<FileItem> files
) {
    public record ChartItem(UUID templateId, String title, String dataRef, Instant createdAt) {}
    public record TextItem(UUID templateId, String llmModel, String content, Instant createdAt) {}
    public record FileItem(UUID fileId, String fileName, String mimeType, long fileSizeBytes, Instant createdAt) {}
}
