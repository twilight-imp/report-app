package com.diplom.report_backend.application.report.port;

import com.diplom.report_backend.application.report.dto.CreateReportCommand;
import com.diplom.report_backend.application.report.dto.ReportResultView;
import com.diplom.report_backend.domain.report.model.Chart;
import com.diplom.report_backend.domain.report.model.Report;
import com.diplom.report_backend.domain.report.model.TextDescription;

import com.diplom.report_backend.domain.report.enums.ReportStatus;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ReportPersistencePort {
    Report create(CreateReportCommand command);
    Report getById(UUID reportId);

    Optional<UUID> findOwnerUserId(UUID reportId);

    List<Report> findActiveReports();

    List<Report> findArchivedReports();

    ReportListSlice findReportsPage(String scope, int page, int size, boolean newestFirst);

    ReportListSlice findReportsPage(
            String scope,
            int page,
            int size,
            boolean newestFirst,
            UUID scheduleId,
            String origin
    );

    record ReportListSlice(List<Report> content, long totalElements, int totalPages, int page, int size) {
    }
    ReportResultView getResult(UUID reportId);
    StoredFile getStoredFile(UUID reportId, UUID fileId);
    void saveStatus(Report report);
    Report setArchived(UUID reportId, boolean archived);
    void saveGenerationResult(Report report, List<Chart> charts, List<TextDescription> descriptions, ReportFilePort.FileArtifact artifact);

    List<Report> findStaleReports(ReportStatus status, Instant createdBefore);

    List<Report> findStaleInProgressReports(Instant startedBefore);

    record StoredFile(UUID fileId, String fileName, String mimeType, long fileSizeBytes, String storageKey) {}
}
