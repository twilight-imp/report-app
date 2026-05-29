package com.diplom.report_backend.adapters.outbound.reportfile;

import com.diplom.report_backend.domain.report.model.ChartTemplate;
import org.knowm.xchart.CategoryChart;

import java.awt.Font;
import java.util.Locale;

final class ChartAxisLabels {

    private static final int MAX_LEN = 36;
    private static final Font AXIS_TITLE_FONT = new Font("Arial", Font.PLAIN, 10);

    private ChartAxisLabels() {
    }

    static void apply(CategoryChart chart, ChartTemplate template, int seriesCount) {
        if (template == null) {
            return;
        }
        String x = labelX(template);
        String y = labelY(template, seriesCount);
        if (!x.isBlank()) {
            chart.setXAxisTitle(x);
        }
        if (!y.isBlank()) {
            chart.setYAxisTitle(y);
        }
        chart.getStyler().setAxisTitleFont(AXIS_TITLE_FONT);
    }

    private static String labelX(ChartTemplate template) {
        return shorten(template.xField());
    }

    private static String labelY(ChartTemplate template, int seriesCount) {
        if (seriesCount > 1) {
            return "Значение";
        }
        String y = shorten(template.yField());
        String agg = aggregationShort(template.aggregation());
        if (y.isBlank()) {
            return agg;
        }
        if (agg.isBlank()) {
            return y;
        }
        return y + ", " + agg;
    }

    private static String aggregationShort(String aggregation) {
        if (aggregation == null || aggregation.isBlank()) {
            return "";
        }
        return switch (aggregation.trim().toUpperCase(Locale.ROOT)) {
            case "AVG", "AVERAGE" -> "среднее";
            case "MIN" -> "мин.";
            case "MAX" -> "макс.";
            case "COUNT", "COUNT_ONLY" -> "кол-во";
            case "RAW" -> "факт";
            default -> "сумма";
        };
    }

    private static String shorten(String value) {
        if (value == null || value.isBlank()) {
            return "";
        }
        String one = value.split("\\|")[0].trim();
        return ReportContentUtils.truncateLegend(one, MAX_LEN);
    }
}
