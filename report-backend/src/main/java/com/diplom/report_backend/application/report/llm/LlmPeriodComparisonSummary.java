package com.diplom.report_backend.application.report.llm;

import com.diplom.report_backend.domain.report.model.Chart;

import java.util.Locale;
import java.util.Optional;

public final class LlmPeriodComparisonSummary {

    private static final double MIN_RELATIVE_CHANGE_TO_MENTION = 0.03d;

    private LlmPeriodComparisonSummary() {
    }

    public static Optional<String> build(Chart current, Chart previous, LlmCalendarPeriod calendarPeriod) {
        if (calendarPeriod == null || !calendarPeriod.comparable() || current == null || previous == null) {
            return Optional.empty();
        }
        double currentTotal = ChartSeriesTotals.totalValue(current);
        double previousTotal = ChartSeriesTotals.totalValue(previous);
        if (previousTotal <= 0d && currentTotal <= 0d) {
            return Optional.empty();
        }

        String changePhrase = describeChange(currentTotal, previousTotal);
        if (changePhrase.isBlank()) {
            return Optional.empty();
        }

        return Optional.of(
                "Сравнение с прошлым периодом (" + calendarPeriod.previousPeriodPhrase() + "): "
                        + changePhrase
                        + ". При уместности добавь одно короткое предложение о сопоставлении — только по этим цифрам.");
    }

    private static String describeChange(double current, double previous) {
        String currentFmt = formatNumber(current);
        String previousFmt = formatNumber(previous);
        if (previous <= 0d) {
            return "в прошлом периоде данных не было, в текущем суммарно " + currentFmt;
        }
        double ratio = (current - previous) / previous;
        if (Math.abs(ratio) < MIN_RELATIVE_CHANGE_TO_MENTION) {
            return "суммарный показатель близок к прошлому периоду (было " + previousFmt + ", стало " + currentFmt + ")";
        }
        if (ratio > 0) {
            return "суммарный показатель выше на "
                    + formatPercent(ratio * 100d)
                    + " (было "
                    + previousFmt
                    + ", стало "
                    + currentFmt
                    + ")";
        }
        return "суммарный показатель ниже на "
                + formatPercent(-ratio * 100d)
                + " (было "
                + previousFmt
                + ", стало "
                + currentFmt
                + ")";
    }

    private static String formatNumber(double value) {
        if (Math.abs(value - Math.rint(value)) < 1e-6) {
            return String.valueOf((long) Math.rint(value));
        }
        return String.format(Locale.US, "%.4g", value).replace('.', ',');
    }

    private static String formatPercent(double pct) {
        return String.format(Locale.US, "%.1f%%", pct).replace('.', ',');
    }
}
