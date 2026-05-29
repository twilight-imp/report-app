package com.diplom.report_backend.application.report.llm;

import com.diplom.report_backend.application.report.chart.ChartDataRefPayload.ChartDataPoint;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public final class ChartValueSeriesSummary {

    private ChartValueSeriesSummary() {
    }

    public static String summarizeFromChartPoints(List<ChartDataPoint> points) {
        List<Double> ys = new ArrayList<>();
        for (ChartDataPoint point : points) {
            Double y = extractY(point.y());
            if (y != null && !y.isNaN() && !y.isInfinite()) {
                ys.add(y);
            }
        }
        return describeYs(ys);
    }

    public static String combineNumberedSeriesStrictOrder(List<String> perSeriesSummaries) {
        if (perSeriesSummaries == null || perSeriesSummaries.isEmpty()) {
            return "";
        }
        StringBuilder sb = new StringBuilder();
        int shown = 0;
        for (String line : perSeriesSummaries) {
            if (line == null || line.isBlank()) {
                continue;
            }
            shown++;
            if (!sb.isEmpty()) {
                sb.append(' ');
            }
            sb.append("Показатель ").append(shown).append(": ").append(line.trim());
        }
        return sb.toString().trim();
    }

    private static Double extractY(String yRaw) {
        if (yRaw == null || yRaw.isBlank()) {
            return null;
        }
        try {
            return Double.parseDouble(yRaw.replace(',', '.'));
        } catch (NumberFormatException ignored) {
            return null;
        }
    }

    private static String describeYs(List<Double> ys) {
        if (ys.isEmpty()) {
            return "";
        }
        int n = ys.size();
        double min = ys.stream().mapToDouble(Double::doubleValue).min().orElse(0);
        double max = ys.stream().mapToDouble(Double::doubleValue).max().orElse(0);
        double sum = ys.stream().mapToDouble(Double::doubleValue).sum();
        double avg = sum / n;
        String trend = trendPhrase(ys);
        return ("n=%d; min=%s; max=%s; среднее=%s; %s")
                .formatted(n, fmt(min), fmt(max), fmt(avg), trend);
    }

    private static String trendPhrase(List<Double> ys) {
        int n = ys.size();
        if (n < 6) {
            return "оценка тренда по краям ряда недоступна (мало точек)";
        }
        int k = Math.max(2, n / 5);
        double firstAvg = averageHead(ys, k);
        double lastAvg = averageTail(ys, k);
        if (lastAvg > firstAvg * 1.05) {
            return "по сравнению начала и конца ряда сглаженно выше к концу интервала";
        }
        if (lastAvg < firstAvg * 0.95) {
            return "по сравнению начала и конца ряда сглаженно ниже к концу интервала";
        }
        return "сильного монотонного сдвига между началом и концом ряда не видно";
    }

    private static double averageHead(List<Double> ys, int k) {
        int to = Math.min(k, ys.size());
        double s = 0;
        for (int i = 0; i < to; i++) {
            s += ys.get(i);
        }
        return s / to;
    }

    private static double averageTail(List<Double> ys, int k) {
        int from = Math.max(0, ys.size() - k);
        double s = 0;
        int c = 0;
        for (int i = from; i < ys.size(); i++) {
            s += ys.get(i);
            c++;
        }
        return c == 0 ? 0 : s / c;
    }

    private static String fmt(double v) {
        return String.format(Locale.US, "%.4g", v);
    }
}
