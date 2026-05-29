package com.diplom.report_backend.application.report.chart;

import com.diplom.report_backend.application.report.chart.ChartDataRefPayload.ChartDataPoint;
import com.diplom.report_backend.application.report.chart.ChartDataRefPayload.ChartDataSeries;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ChartDataRefCodecTest {

    @Test
    void jsonRoundTripPreservesCommaInY() {
        List<ChartDataPoint> points = List.of(
                new ChartDataPoint("2025-01", "102,5"),
                new ChartDataPoint("2025-02", "88,25")
        );
        String json = ChartDataRefCodec.serialize("niias.t", List.of(new ChartDataSeries("Y", points)));
        ChartDataRefPayload parsed = ChartDataRefCodec.parse(json);
        assertEquals("102,5", parsed.series().get(0).points().get(0).y());
        assertTrue(ChartDataRefCodec.isJsonFormat(json));
    }

    @Test
    void rejectsLegacyInlineFormat() {
        assertThrows(IllegalArgumentException.class, () -> ChartDataRefCodec.parse(
                "inline://series?source=schema.t&points=2025-01:10"));
    }

    @Test
    void parsesMultiseriesJson() {
        String json = ChartDataRefCodec.serialize("schema.t", List.of(
                new ChartDataSeries("ШП, прогноз", List.of(new ChartDataPoint("2025-01", "100"))),
                new ChartDataSeries("ШП, фак", List.of(new ChartDataPoint("2025-01", "88,5")))
        ));
        assertEquals(2, ChartDataRefCodec.parse(json).series().size());
    }
}
