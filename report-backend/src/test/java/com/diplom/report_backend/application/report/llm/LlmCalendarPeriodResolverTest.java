package com.diplom.report_backend.application.report.llm;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class LlmCalendarPeriodResolverTest {

    @Test
    void resolvesPreviousQuarter() {
        LlmCalendarPeriod period = LlmCalendarPeriodResolver.resolve(
                LocalDate.of(2025, 1, 1),
                LocalDate.of(2025, 3, 31));
        assertEquals(LlmCalendarPeriod.Kind.QUARTER, period.kind());
        assertEquals(LocalDate.of(2024, 10, 1), period.previousFrom());
        assertEquals(LocalDate.of(2024, 12, 31), period.previousTo());
        assertTrue(period.previousPeriodPhrase().contains("4 квартал 2024"));
    }

    @Test
    void resolvesPreviousMonth() {
        LlmCalendarPeriod period = LlmCalendarPeriodResolver.resolve(
                LocalDate.of(2025, 3, 1),
                LocalDate.of(2025, 3, 31));
        assertEquals(LlmCalendarPeriod.Kind.MONTH, period.kind());
        assertEquals(LocalDate.of(2025, 2, 1), period.previousFrom());
        assertTrue(period.previousPeriodPhrase().contains("февраль"));
    }
}
