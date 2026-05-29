package com.diplom.report_backend.application.report.llm;

import java.util.Locale;


public final class LlmChartTypeLabels {

    private LlmChartTypeLabels() {
    }

    public static String toRussian(String chartTypeRaw) {
        if (chartTypeRaw == null || chartTypeRaw.isBlank()) {
            return "диаграмма";
        }
        return switch (chartTypeRaw.trim().toUpperCase(Locale.ROOT)) {
            case "LINE" -> "линейная диаграмма";
            case "BAR" -> "столбчатая диаграмма";
            case "DONUT", "PIE" -> "кольцевая диаграмма";
            default -> "диаграмма";
        };
    }
}
