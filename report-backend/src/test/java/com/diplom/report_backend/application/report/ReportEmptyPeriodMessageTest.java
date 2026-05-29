package com.diplom.report_backend.application.report;

import com.diplom.report_backend.application.exception.ValidationException;
import com.diplom.report_backend.application.report.chart.ChartDataRefCodec;
import com.diplom.report_backend.application.report.chart.ChartDataRefPayload.ChartDataSeries;
import com.diplom.report_backend.domain.report.model.Chart;
import com.diplom.report_backend.domain.report.model.ChartTemplate;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ReportEmptyPeriodMessageTest {

    private final ReportChartDataValidator validator = new ReportChartDataValidator();
    @Test
    void singleEmptyChartIncludesName() {
        ValidationException ex = assertThrows(ValidationException.class, () -> validator.ensurePeriodHasChartData(
                List.of(emptyChart("Количество ограничений")),
                List.of(template("Количество ограничений скорости по месяцам"))
        ));
        assertTrue(ex.getMessage().contains("«Количество ограничений скорости по месяцам»"));
    }

    @Test
    void multipleEmptyChartsUsesGeneralMessage() {
        ValidationException ex = assertThrows(ValidationException.class, () -> validator.ensurePeriodHasChartData(
                List.of(emptyChart("A"), emptyChart("B")),
                List.of(template("Диаграмма A"), template("Диаграмма B"))
        ));
        assertTrue(ex.getMessage().contains("2 выбранных диаграмм"));
        assertTrue(!ex.getMessage().contains("«Диаграмма A»"));
    }

    private static ChartTemplate template(String name) {
        return new ChartTemplate(UUID.randomUUID(), name, "LINE", "x", "y", "SUM", UUID.randomUUID());
    }
    private static Chart emptyChart(String title) {
        return new Chart(UUID.randomUUID(), title, "LINE",
                ChartDataRefCodec.serialize("t", List.of(new ChartDataSeries("Y", List.of()))));
    }
}





