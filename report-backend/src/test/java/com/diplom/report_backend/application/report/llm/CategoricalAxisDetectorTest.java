package com.diplom.report_backend.application.report.llm;

import com.diplom.report_backend.application.report.chart.ChartDataRefPayload.ChartDataPoint;
import com.diplom.report_backend.application.report.chart.ChartDataRefCodec;
import com.diplom.report_backend.application.report.chart.ChartDataRefPayload.ChartDataSeries;
import com.diplom.report_backend.domain.report.model.Chart;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CategoricalAxisDetectorTest {

    @Test
    void dateAxisProducesNoSlices() {
        List<LlmCategorySlice> slices = CategoricalAxisDetector.buildSlicesFromChartPoints(List.of(
                new ChartDataPoint("2024-01-01", "1"),
                new ChartDataPoint("2024-01-02", "2")
        ));
        assertTrue(slices.isEmpty());
    }

    @Test
    void yearMonthAndRussianMonthLabelsAreTemporalNotCategories() {
        assertTrue(CategoricalAxisDetector.buildSlicesFromChartPoints(List.of(
                new ChartDataPoint("2025-01", "10"),
                new ChartDataPoint("2025-02", "20")
        )).isEmpty());
        assertTrue(CategoricalAxisDetector.buildSlicesFromChartPoints(List.of(
                new ChartDataPoint("янв 2025", "10"),
                new ChartDataPoint("фев 2025", "20"),
                new ChartDataPoint("июл 2025", "30")
        )).isEmpty());
        assertTrue(CategoricalAxisDetector.buildSlicesFromChartPoints(List.of(
                new ChartDataPoint("июн", "5"),
                new ChartDataPoint("июл", "9")
        )).isEmpty());
    }

    @Test
    void stringLabelsProduceTokensOrderedByValueDesc() {
        List<LlmCategorySlice> slices = CategoricalAxisDetector.buildSlicesFromChartPoints(List.of(
                new ChartDataPoint("Мало", "5"),
                new ChartDataPoint("Много", "73"),
                new ChartDataPoint("Средне", "21")
        ));
        assertEquals(3, slices.size());
        assertEquals("C1", slices.get(0).token());
        assertEquals(73d, slices.get(0).value(), 1e-6);
        assertEquals("Много", slices.get(0).originalLabel());
        String prompt = CategoricalAxisDetector.formatSlicesForPrompt(slices, 99);
        assertTrue(prompt.contains("C1"));
        assertFalse(prompt.contains("Много"));
    }

    @Test
    void expanderReplacesLongTokensFirst() {
        List<LlmCategorySlice> slices = List.of(
                new LlmCategorySlice("C10", "Десять", 1, 10),
                new LlmCategorySlice("C1", "Один", 9, 90)
        );
        String out = LlmCategoryTokenExpander.expand("Доли C10 и C1", slices);
        assertTrue(out.contains("Десять"));
        assertTrue(out.contains("Один"));
        assertFalse(out.contains("C10"));
        assertFalse(out.contains("C1"));
    }

    @Test
    void chartPointsProduceCategorySlices() {
        List<LlmCategorySlice> slices = CategoricalAxisDetector.buildSlicesFromChartPoints(List.of(
                new ChartDataPoint("Обслуживание вагонов", "699,3"),
                new ChartDataPoint("Погодные условия", "90,26")
        ));
        assertEquals(2, slices.size());
        assertEquals("C1", slices.get(0).token());
        assertEquals("Обслуживание вагонов", slices.get(0).originalLabel());
    }

    @Test
    void resolverReadsPointsFromChartDataRef() {
        String dataRef = ChartDataRefCodec.serialize("a.b", List.of(
                new ChartDataSeries("Y", List.of(
                        new ChartDataPoint("А", "1"),
                        new ChartDataPoint("Б", "9")))));
        Chart chart = new Chart(java.util.UUID.randomUUID(), "T", "DONUT", dataRef);
        List<LlmCategorySlice> slices = LlmCategorySlicesResolver.resolve(chart);
        assertEquals(2, slices.size());
        assertEquals("C1", slices.get(0).token());
        assertEquals(9d, slices.get(0).value(), 1e-6);
    }
}
