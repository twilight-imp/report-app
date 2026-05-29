package com.diplom.report_backend.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "report.schedule")
public class ReportScheduleProperties {

    private boolean enabled = true;
    private boolean runInitialOnCreate = true;

    public boolean isEnabled() {
        return enabled;
    }

    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }

    public boolean isRunInitialOnCreate() {
        return runInitialOnCreate;
    }

    public void setRunInitialOnCreate(boolean runInitialOnCreate) {
        this.runInitialOnCreate = runInitialOnCreate;
    }
}
