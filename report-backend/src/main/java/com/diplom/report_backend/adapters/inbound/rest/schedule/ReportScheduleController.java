package com.diplom.report_backend.adapters.inbound.rest.schedule;

import com.diplom.report_backend.adapters.inbound.rest.schedule.dto.CreateReportScheduleRequest;
import com.diplom.report_backend.adapters.inbound.rest.schedule.dto.UpdateReportScheduleRequest;
import com.diplom.report_backend.application.report.dto.PagedReportViews;
import com.diplom.report_backend.application.report.dto.ReportView;
import com.diplom.report_backend.application.schedule.ReportScheduleApplicationService;
import com.diplom.report_backend.application.schedule.dto.CreateReportScheduleCommand;
import com.diplom.report_backend.application.schedule.dto.PagedReportScheduleViews;
import com.diplom.report_backend.application.schedule.dto.ReportScheduleView;
import com.diplom.report_backend.application.schedule.dto.UpdateReportScheduleCommand;
import com.diplom.report_backend.application.schedule.port.ReportSchedulePersistencePort;
import com.diplom.report_backend.config.ReportUserResolver;
import com.diplom.report_backend.domain.report.enums.ReportOutputFormat;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping("/api/report-schedules")
public class ReportScheduleController {

    private final ReportScheduleApplicationService scheduleService;
    private final ReportSchedulePersistencePort schedulePersistence;
    private final ReportUserResolver reportUserResolver;

    public ReportScheduleController(
            ReportScheduleApplicationService scheduleService,
            ReportSchedulePersistencePort schedulePersistence,
            ReportUserResolver reportUserResolver
    ) {
        this.scheduleService = scheduleService;
        this.schedulePersistence = schedulePersistence;
        this.reportUserResolver = reportUserResolver;
    }

    @GetMapping
    public PagedReportScheduleViews list(
            @RequestParam(defaultValue = "active") String scope,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "newest") String order
    ) {
        UUID ownerId = schedulePersistence.resolveOwnerUserId(
                reportUserResolver.resolveCurrentAuthor().externalId(),
                reportUserResolver.resolveCurrentAuthor().displayName()
        );
        boolean newestFirst = !"oldest".equalsIgnoreCase(order == null ? "" : order.trim());
        return scheduleService.findPage(ownerId, scope, page, size, newestFirst);
    }

    @GetMapping("/{id}")
    public ReportScheduleView getById(@PathVariable UUID id) {
        UUID ownerId = ownerUserId();
        return scheduleService.getById(id, ownerId);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ReportScheduleView create(@Valid @RequestBody CreateReportScheduleRequest request) {
        ReportUserResolver.ResolvedReportAuthor author = reportUserResolver.resolveCurrentAuthor();
        return scheduleService.create(new CreateReportScheduleCommand(
                author.externalId(),
                author.displayName(),
                request.name(),
                request.frequency(),
                request.periodOffsetAnchor(),
                request.periodOffsetDays(),
                ReportOutputFormat.parse(request.outputFormat()),
                request.datasetIds(),
                request.chartTemplateIds()
        ));
    }

    @PatchMapping("/{id}")
    public ReportScheduleView update(@PathVariable UUID id, @RequestBody UpdateReportScheduleRequest request) {
        UUID ownerId = ownerUserId();
        ReportOutputFormat format = request.outputFormat() == null
                ? null
                : ReportOutputFormat.parse(request.outputFormat());
        return scheduleService.update(
                id,
                ownerId,
                new UpdateReportScheduleCommand(
                        request.name(),
                        request.enabled(),
                        request.frequency(),
                        request.periodOffsetAnchor(),
                        request.periodOffsetDays(),
                        format,
                        request.datasetIds(),
                        request.chartTemplateIds()
                )
        );
    }

    @PostMapping("/{id}/archive")
    public ReportScheduleView archive(@PathVariable UUID id) {
        return scheduleService.archive(id, ownerUserId());
    }

    @PostMapping("/{id}/restore")
    public ReportScheduleView restore(@PathVariable UUID id) {
        return scheduleService.restore(id, ownerUserId());
    }

    @PostMapping("/{id}/run-now")
    public ReportView runNow(@PathVariable UUID id) {
        return scheduleService.runNow(id);
    }

    @GetMapping("/{id}/reports")
    public PagedReportViews scheduleReports(
            @PathVariable UUID id,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "newest") String order
    ) {
        boolean newestFirst = !"oldest".equalsIgnoreCase(order == null ? "" : order.trim());
        return scheduleService.findScheduleReports(id, ownerUserId(), page, size, newestFirst);
    }

    private UUID ownerUserId() {
        ReportUserResolver.ResolvedReportAuthor author = reportUserResolver.resolveCurrentAuthor();
        return schedulePersistence.resolveOwnerUserId(author.externalId(), author.displayName());
    }
}
