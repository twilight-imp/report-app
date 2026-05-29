package com.diplom.report_backend.application.catalog;

import com.diplom.report_backend.application.catalog.port.AnalyticsIntrospectionPort.ColumnRow;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class AnalyticsColumnResolverTest {

    private static ColumnRow col(String name, String type) {
        return new ColumnRow(name, type);
    }

    @Test
    void resolvesCaseInsensitive() {
        List<String> columns = List.of("Report_Date", "Amount");
        assertEquals("Report_Date", AnalyticsColumnResolver.resolve("report_date", columns));
    }

    @Test
    void keepsExactColumnName() {
        List<String> columns = List.of("month", "value");
        assertEquals("month", AnalyticsColumnResolver.resolve("month", columns));
    }

    @Test
    void parseYFieldsKeepsCommaInsideColumnName() {
        assertEquals(List.of("Amount, actual"), AnalyticsColumnResolver.parseYFields("Amount, actual"));
    }

    @Test
    void parseYFieldsSplitsByPipeDelimiter() {
        assertEquals(
                List.of("Forecast", "Actual"),
                AnalyticsColumnResolver.parseYFields("Forecast|Actual")
        );
    }

    @Test
    void parseYFieldsTreatsCommaSeparatedStringAsSingleColumnName() {
        assertEquals(
                List.of("Series A,Series B"),
                AnalyticsColumnResolver.parseYFields("Series A,Series B")
        );
    }

    @Test
    void resolveMeasureColumnMapsPlaceholderToFirstNumericNonDate() {
        List<ColumnRow> columns = List.of(
                col("period_start", "date"),
                col("amount", "numeric"),
                col("qty", "integer")
        );
        assertEquals("amount", AnalyticsColumnResolver.resolveMeasureColumn("_", columns));
    }

    @Test
    void pickDefaultMeasureColumnSkipsDateTypes() {
        List<ColumnRow> columns = List.of(
                col("created_at", "timestamp with time zone"),
                col("label", "text"),
                col("value", "double precision")
        );
        assertEquals("value", AnalyticsColumnResolver.pickDefaultMeasureColumn(columns).orElseThrow());
    }

    @Test
    void throwsWhenColumnMissing() {
        assertThrows(
                IllegalArgumentException.class,
                () -> AnalyticsColumnResolver.resolve("missing", List.of("period_start"))
        );
    }
}
