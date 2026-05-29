package com.diplom.report_backend.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "report.llm")
public class ReportLlmPromptProperties {

    private boolean includeTemplateNameInPrompt = true;
    private boolean includeDataNumericSummaryInPrompt = true;
    private boolean categoricalLlmTokenization = true;

    public boolean isIncludeTemplateNameInPrompt() {
        return includeTemplateNameInPrompt;
    }

    public void setIncludeTemplateNameInPrompt(boolean includeTemplateNameInPrompt) {
        this.includeTemplateNameInPrompt = includeTemplateNameInPrompt;
    }

    public boolean isIncludeDataNumericSummaryInPrompt() {
        return includeDataNumericSummaryInPrompt;
    }

    public void setIncludeDataNumericSummaryInPrompt(boolean includeDataNumericSummaryInPrompt) {
        this.includeDataNumericSummaryInPrompt = includeDataNumericSummaryInPrompt;
    }

    public boolean isCategoricalLlmTokenization() {
        return categoricalLlmTokenization;
    }

    public void setCategoricalLlmTokenization(boolean categoricalLlmTokenization) {
        this.categoricalLlmTokenization = categoricalLlmTokenization;
    }
}
