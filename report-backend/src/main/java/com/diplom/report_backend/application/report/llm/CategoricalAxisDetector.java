package com.diplom.report_backend.application.report.llm;

import com.diplom.report_backend.application.report.chart.ChartDataRefPayload.ChartDataPoint;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.regex.Pattern;

public final class CategoricalAxisDetector {

    private static final Pattern ISO_DATE = Pattern.compile("^\\d{4}-\\d{2}-\\d{2}.*");
    private static final Pattern YEAR_MONTH = Pattern.compile("^\\d{4}-\\d{2}$");
    private static final Pattern PLAIN_NUMBER = Pattern.compile("^-?\\d+(\\.\\d+)?$");
    private static final Pattern RUSSIAN_MONTH_LABEL = Pattern.compile(
            "^(?:янв|февр?|мар|апр|май|июн|июл|авг|сен|окт|ноя|дек)"
                    + "(?:\\s+\\d{4})?$",
            Pattern.CASE_INSENSITIVE | Pattern.UNICODE_CASE);

    private CategoricalAxisDetector() {
    }

    public static boolean isStringCategoryAxis(List<String> xLabels) {
        int meaningful = 0;
        int categoryLike = 0;
        for (String x : xLabels) {
            if (x == null || x.isBlank() || "N/A".equalsIgnoreCase(x.trim())) {
                continue;
            }
            meaningful++;
            if (isCategoryAxisLabel(x.trim())) {
                categoryLike++;
            }
        }
        return meaningful > 0 && categoryLike == meaningful;
    }

    static boolean isCategoryAxisLabel(String label) {
        return !isTemporalAxisLabel(label) && !isPlainNumeric(label);
    }

    static boolean isTemporalAxisLabel(String label) {
        return isIsoDateLike(label) || isYearMonthLike(label) || isRussianMonthLabelLike(label);
    }

    public static List<LlmCategorySlice> buildSlicesFromChartPoints(List<ChartDataPoint> chartPoints) {
        List<String> labels = new ArrayList<>();
        List<Double> values = new ArrayList<>();
        for (ChartDataPoint point : chartPoints) {
            if (point.x() == null || point.y() == null) {
                continue;
            }
            try {
                double y = Double.parseDouble(point.y().replace(',', '.'));
                labels.add(point.x());
                values.add(y);
            } catch (NumberFormatException ignored) {
            }
        }
        if (labels.isEmpty() || !isStringCategoryAxis(labels)) {
            return List.of();
        }
        double total = values.stream().mapToDouble(Double::doubleValue).sum();
        if (total <= 0d) {
            total = 1d;
        }
        List<LlmCategorySlice> slices = new ArrayList<>();
        for (int i = 0; i < labels.size(); i++) {
            String token = "C" + (i + 1);
            double v = Math.max(0d, values.get(i));
            double pct = v / total * 100d;
            slices.add(new LlmCategorySlice(token, labels.get(i), v, pct));
        }
        slices.sort(Comparator.comparingDouble(LlmCategorySlice::value).reversed());
        List<LlmCategorySlice> ordered = new ArrayList<>();
        for (int i = 0; i < slices.size(); i++) {
            LlmCategorySlice s = slices.get(i);
            ordered.add(new LlmCategorySlice("C" + (i + 1), s.originalLabel(), s.value(), s.percentOfTotal()));
        }
        return List.copyOf(ordered);
    }

    public static String formatSlicesForPrompt(List<LlmCategorySlice> slices, double totalSum) {
        if (slices == null || slices.isEmpty()) {
            return "";
        }
        StringBuilder sb = new StringBuilder();
        sb.append("Распределение по категориям (маркеры только для ссылки в тексте, без расшифровки): всего ")
                .append(formatNum(totalSum))
                .append(". ");
        for (LlmCategorySlice s : slices) {
            sb.append(s.token())
                    .append(" — ")
                    .append(String.format(Locale.US, "%.2f", s.percentOfTotal()))
                    .append("% (величина ")
                    .append(formatNum(s.value()))
                    .append("); ");
        }
        return sb.toString().trim();
    }

    private static String formatNum(double v) {
        if (Math.abs(v - Math.rint(v)) < 1e-6) {
            return String.valueOf((long) Math.rint(v));
        }
        return String.format(Locale.US, "%.4g", v);
    }

    private static boolean isIsoDateLike(String s) {
        return ISO_DATE.matcher(s).matches();
    }

    private static boolean isYearMonthLike(String s) {
        return YEAR_MONTH.matcher(s).matches();
    }

    private static boolean isRussianMonthLabelLike(String s) {
        return RUSSIAN_MONTH_LABEL.matcher(s.trim()).matches();
    }

    private static boolean isPlainNumeric(String s) {
        return PLAIN_NUMBER.matcher(s).matches();
    }
}
