package com.diplom.report_backend.adapters.inbound.schedule;

import com.diplom.report_backend.application.schedule.port.ReportScheduleTriggerPort;
import com.diplom.report_backend.config.ReportScheduleProperties;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class ReportSchedulePollingAdapter {
    private static final Logger log = LoggerFactory.getLogger(ReportSchedulePollingAdapter.class);
    private final ReportScheduleProperties properties;
    private final ReportScheduleTriggerPort scheduleTrigger;

    public ReportSchedulePollingAdapter(ReportScheduleProperties properties, ReportScheduleTriggerPort scheduleTrigger){
        this.properties = properties;
        this.scheduleTrigger = scheduleTrigger;
    }
    @Scheduled(fixedDelayString = "${report.schedule.poll-interval-ms:3600000}")
    public void onScheduleTick() {
        if (!properties.isEnabled()) {
            return;
        }
        log.debug("Report schedule polling tick");
        scheduleTrigger.pollDueSchedules();
    }
}




