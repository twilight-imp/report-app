package com.diplom.report_backend.application.report.llm;

import com.diplom.report_backend.application.report.chart.ChartDataRefPayload.ChartDataPoint;
import com.diplom.report_backend.application.report.chart.ChartDataRefCodec;
import com.diplom.report_backend.application.report.chart.ChartDataRefPayload.ChartDataSeries;
import com.diplom.report_backend.domain.report.model.Chart;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertTrue;

class LlmPeriodComparisonSummaryTest {

    @Test
    void buildsComparisonWhenPreviousPeriodHasData() {
        Chart current = chartWithTotal(120d);
        Chart previous = chartWithTotal(100d);
        LlmCalendarPeriod period = LlmCalendarPeriodResolver.resolve(
                LocalDate.of(2025, 1, 1),
                LocalDate.of(2025, 3, 31));
        String hint = LlmPeriodComparisonSummary.build(current, previous, period).orElse("");
        assertTrue(hint.contains("Сравнение с прошлым периодом"));
        assertTrue(hint.contains("выше") || hint.contains("20"));
    }

    private static Chart chartWithTotal(double total) {
        String dataRef = ChartDataRefCodec.serialize("x.y", List.of(
                new ChartDataSeries("Y", List.of(
                        new ChartDataPoint("A", String.valueOf((long) total))))));
        return new Chart(UUID.randomUUID(), "Test", "BAR", dataRef);
    }
}
