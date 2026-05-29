package com.diplom.report_backend.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "report.generation.executor")
public record ReportGenerationExecutorProperties(
        int corePoolSize,
        int maxPoolSize,
        int queueCapacity
) {
    public ReportGenerationExecutorProperties() {
        this(2, 4, 32);
    }
}
