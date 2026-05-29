package com.diplom.report_backend.application.report.port;

import com.diplom.report_backend.domain.report.model.ReportAggregate;

public interface ReportFilePort {
    FileArtifact buildAndStore(ReportAggregate aggregate);
    FileContent load(String storageKey);

    record FileArtifact(
            String storageKey,
            String fileName,
            String mimeType,
            long fileSizeBytes
    ) {
    }

    record FileContent(byte[] bytes) {
    }
}
