package com.diplom.report_backend.application.report;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

@Component
public class ReportGenerationAsyncListener {

    private static final Logger log = LoggerFactory.getLogger(ReportGenerationAsyncListener.class);

    private final ReportApplicationService reportApplicationService;

    public ReportGenerationAsyncListener(ReportApplicationService reportApplicationService) {
        this.reportApplicationService = reportApplicationService;
    }

    @Async("reportGenerationExecutor")
    @EventListener
    public void onReportGenerationRequested(ReportGenerationRequested event) {
        log.debug("Background generation started: id={}", event.reportId());
        try {
            reportApplicationService.executeGeneration(event.reportId());
        } catch (Exception exception) {
            log.error("Unexpected error in background report generation: id={}", event.reportId(), exception);
        }
    }
}


