package com.diplom.report_backend.application.report.chart;

import com.diplom.report_backend.application.report.chart.ChartDataRefPayload.ChartDataPoint;

import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public final class MonthlySeriesNormalizer {

    private static final DateTimeFormatter YEAR_MONTH = DateTimeFormatter.ofPattern("yyyy-MM");

    private MonthlySeriesNormalizer() {
    }

    public static boolean shouldNormalize(String xField, boolean rawMode, String dateField) {
        if (rawMode || dateField == null || dateField.isBlank() || xField == null || xField.isBlank()) {
            return false;
        }
        if (xField.equalsIgnoreCase(dateField)) {
            return true;
        }
        String lower = xField.toLowerCase(Locale.ROOT);
        return lower.contains("month") || lower.contains("date") || lower.contains("period")
                || xField.contains("Месяца") || xField.contains("месяц");
    }

    public static List<ChartDataPoint> fillMissingMonths(
            List<ChartDataPoint> points,
            LocalDate periodFrom,
            LocalDate periodTo
    ) {
        Map<String, Double> byMonth = new LinkedHashMap<>();
        for (ChartDataPoint point : points) {
            String monthKey = toMonthKey(point.x());
            if (monthKey != null) {
                byMonth.put(monthKey, parseY(point.y()));
            }
        }

        YearMonth start = YearMonth.from(periodFrom);
        YearMonth end = YearMonth.from(periodTo);
        List<ChartDataPoint> filled = new java.util.ArrayList<>();
        for (YearMonth cursor = start; !cursor.isAfter(end); cursor = cursor.plusMonths(1)) {
            String key = cursor.format(YEAR_MONTH);
            double value = byMonth.getOrDefault(key, 0d);
            filled.add(new ChartDataPoint(formatMonthLabel(cursor), formatY(value)));
        }
        return filled;
    }

    private static String toMonthKey(String x) {
        if (x == null || x.isBlank()) {
            return null;
        }
        String trimmed = x.trim();
        if (trimmed.length() >= 7 && trimmed.charAt(4) == '-') {
            try {
                return YearMonth.parse(trimmed.substring(0, 7), YEAR_MONTH).format(YEAR_MONTH);
            } catch (DateTimeParseException ignored) {
                return null;
            }
        }
        return null;
    }

    private static String formatMonthLabel(YearMonth month) {
        return switch (month.getMonthValue()) {
            case 1 -> "янв " + month.getYear();
            case 2 -> "фев " + month.getYear();
            case 3 -> "мар " + month.getYear();
            case 4 -> "апр " + month.getYear();
            case 5 -> "май " + month.getYear();
            case 6 -> "июн " + month.getYear();
            case 7 -> "июл " + month.getYear();
            case 8 -> "авг " + month.getYear();
            case 9 -> "сен " + month.getYear();
            case 10 -> "окт " + month.getYear();
            case 11 -> "ноя " + month.getYear();
            case 12 -> "дек " + month.getYear();
            default -> month.format(YEAR_MONTH);
        };
    }

    private static double parseY(String y) {
        try {
            return Double.parseDouble(y.replace(',', '.'));
        } catch (NumberFormatException exception) {
            return 0d;
        }
    }

    private static String formatY(double value) {
        if (Math.abs(value - Math.rint(value)) < 1e-6) {
            return String.valueOf((long) Math.rint(value));
        }
        return String.format(Locale.US, "%.2f", value).replace('.', ',');
    }
}
