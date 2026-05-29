package com.diplom.report_backend.application.report.dto;

public record ReportDownloadFile(
        String fileName,
        String mimeType,
        byte[] content
) {
}
