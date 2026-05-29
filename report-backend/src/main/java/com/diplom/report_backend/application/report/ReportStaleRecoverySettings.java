package com.diplom.report_backend.application.report;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.bind.DefaultValue;

@ConfigurationProperties(prefix = "report.stale-recovery")
public record ReportStaleRecoverySettings(
        @DefaultValue("true") boolean enabled,
        @DefaultValue("30") long createdStaleMinutes,
        @DefaultValue("120") long inProgressStaleMinutes
) {
}
