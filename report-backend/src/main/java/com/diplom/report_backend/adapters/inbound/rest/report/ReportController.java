package com.diplom.report_backend.adapters.inbound.rest.report;

import com.diplom.report_backend.adapters.inbound.rest.report.dto.CreateReportRequest;
import com.diplom.report_backend.config.ReportUserResolver;
import com.diplom.report_backend.application.report.ReportApplicationService;
import com.diplom.report_backend.application.report.dto.CreateReportCommand;
import com.diplom.report_backend.application.report.dto.PagedReportViews;
import com.diplom.report_backend.application.report.dto.ReportDownloadFile;
import com.diplom.report_backend.application.report.dto.ReportResultView;
import com.diplom.report_backend.application.report.dto.ReportView;
import com.diplom.report_backend.domain.report.enums.ReportOutputFormat;
import jakarta.validation.Valid;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ContentDisposition;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;
import java.nio.charset.StandardCharsets;

@RestController
@RequestMapping("/api/reports")
public class ReportController {

    private final ReportApplicationService reportService;
    private final ReportUserResolver reportUserResolver;

    public ReportController(ReportApplicationService reportService, ReportUserResolver reportUserResolver) {
        this.reportService = reportService;
        this.reportUserResolver = reportUserResolver;
    }

    @GetMapping
    public PagedReportViews getReports(
            @RequestParam(defaultValue = "active") String scope,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "newest") String order,
            @RequestParam(required = false) UUID scheduleId,
            @RequestParam(required = false) String origin
    ) {
        boolean newestFirst = !"oldest".equalsIgnoreCase(order == null ? "" : order.trim());
        return reportService.findReportsPage(scope, page, size, newestFirst, scheduleId, origin);
    }

    @GetMapping("/{id}")
    public ReportView getById(@PathVariable UUID id) {
        return reportService.findById(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ReportView create(@Valid @RequestBody CreateReportRequest request) {
        var author = reportUserResolver.resolveForCreate(request);
        return reportService.create(new CreateReportCommand(
                author.externalId(),
                author.displayName(),
                request.reportName(),
                ReportOutputFormat.parse(request.outputFormat()),
                request.periodFrom(),
                request.periodTo(),
                request.datasetIds(),
                request.chartTemplateIds()
        ));
    }

    @PostMapping("/{id}/run")
    public ReportView run(@PathVariable UUID id) {
        return reportService.run(id);
    }

    @PostMapping("/{id}/archive")
    public ReportView archive(@PathVariable UUID id) {
        return reportService.archive(id);
    }

    @PostMapping("/{id}/restore")
    public ReportView restore(@PathVariable UUID id) {
        return reportService.restore(id);
    }

    @GetMapping("/{id}/result")
    public ReportResultView result(@PathVariable UUID id) {
        return reportService.getResult(id);
    }

    @GetMapping("/{id}/files/{fileId}")
    public ResponseEntity<byte[]> download(@PathVariable UUID id, @PathVariable UUID fileId) {
        ReportDownloadFile file = reportService.downloadFile(id, fileId);
        MediaType mediaType = MediaType.parseMediaType(file.mimeType());
        String contentDisposition = ContentDisposition.attachment()
                .filename(file.fileName(), StandardCharsets.UTF_8)
                .build()
                .toString();
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, contentDisposition)
                .contentType(mediaType)
                .body(file.content());
    }

}
