package com.diplom.report_backend.application.report.llm;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class LlmPeriodPhraseFormatterTest {

    @Test
    void formatsCalendarYear() {
        assertEquals(
                "за 2025 год",
                LlmPeriodPhraseFormatter.format(LocalDate.of(2025, 1, 1), LocalDate.of(2025, 12, 31)));
        assertEquals(
                "за 2023 год",
                LlmPeriodPhraseFormatter.format(LocalDate.of(2023, 1, 1), LocalDate.of(2023, 12, 31)));
    }

    @Test
    void formatsHalfYearForAnyYear() {
        assertEquals(
                "за 1 полугодие 2019 года",
                LlmPeriodPhraseFormatter.format(LocalDate.of(2019, 1, 1), LocalDate.of(2019, 6, 30)));
    }

    @Test
    void formatsQuarter() {
        assertEquals(
                "за 4 квартал 2025 года",
                LlmPeriodPhraseFormatter.format(LocalDate.of(2025, 10, 1), LocalDate.of(2025, 12, 31)));
    }

    @Test
    void formatsMonth() {
        assertTrue(LlmPeriodPhraseFormatter.format(LocalDate.of(2025, 12, 1), LocalDate.of(2025, 12, 31))
                .contains("декабрь 2025"));
    }

    @Test
    void fallsBackToDateRange() {
        assertTrue(LlmPeriodPhraseFormatter.format(LocalDate.of(2025, 1, 24), LocalDate.of(2025, 12, 31))
                .startsWith("за период с "));
    }
}
