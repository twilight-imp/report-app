package com.diplom.report_backend.application.report.llm;

import java.time.LocalDate;

public record LlmCalendarPeriod(
        Kind kind,
        LocalDate previousFrom,
        LocalDate previousTo,
        String previousPeriodPhrase
) {
    public enum Kind {
        MONTH,
        QUARTER,
        YEAR,
        NONE
    }

    public boolean comparable() {
        return kind != Kind.NONE && previousFrom != null && previousTo != null;
    }
}
