package com.diplom.report_backend.application.report.llm;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.Locale;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class LlmDescriptionStylePolisherTest {

    @Test
    void removesEnglishChartTypeAndAxisLabels() {
        String raw = "Диаграмма типа \"DONUT\" отображает ось X. BAR chart.";
        String out = LlmDescriptionStylePolisher.polish(raw, null, null);
        assertFalse(out.toUpperCase().contains("DONUT"));
        assertFalse(out.toUpperCase().contains("BAR"));
        assertFalse(out.toLowerCase(Locale.ROOT).contains("ось x"));
        assertFalse(out.toLowerCase(Locale.ROOT).contains("ось y"));
    }

    @Test
    void replacesIsoDates() {
        String out = LlmDescriptionStylePolisher.polish(
                "Период с 2025-01-24 по 2025-12-31.",
                LocalDate.of(2025, 1, 24),
                LocalDate.of(2025, 12, 31));
        assertTrue(out.contains("24.01.2025"));
        assertFalse(out.contains("2025-01-24"));
    }
}
