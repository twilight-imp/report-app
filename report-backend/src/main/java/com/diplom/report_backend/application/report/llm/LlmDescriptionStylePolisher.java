package com.diplom.report_backend.application.report.llm;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class LlmDescriptionStylePolisher {

    private static final Pattern ISO_DATE = Pattern.compile(
            "\\b(20\\d{2})-(\\d{2})-(\\d{2})\\b"
    );
    private static final Pattern AXIS_XY = Pattern.compile(
            "(?i)(?:оси|ось|ос[иь])\\s+(?:[XХx]|[YУy])|"
                    + "\\baxis\\s+[xy]\\b|"
                    + "\\b[xy][\\s-]*axis\\b"
    );
    private static final Pattern CHART_TYPE_EN = Pattern.compile(
            "(?i)\\b(BAR|LINE|DONUT|PIE|COLUMN|AREA)\\b(?:\\s*[-–—]?\\s*(?:диаграмм[аы]?|chart|график))?|\\(\\s*(BAR|LINE|DONUT|PIE)\\s*\\)|типа\\s+[\"']?(BAR|LINE|DONUT|PIE)[\"']?"
    );

    private LlmDescriptionStylePolisher() {
    }

    public static String polish(String raw, LocalDate periodFrom, LocalDate periodTo) {
        if (raw == null || raw.isBlank()) {
            return "";
        }
        String text = raw.trim();
        text = replaceChartTypes(text);
        text = text.replaceAll("(?i)\\b(BAR|LINE|DONUT|PIE|COLUMN|AREA)\\b", "");
        text = AXIS_XY.matcher(text).replaceAll("показателя");
        text = replaceIsoDates(text);
        text = softenJargon(text);
        text = text.replaceAll("(?i)\\bchart\\b", "");
        return text.replaceAll("\\s{2,}", " ").trim();
    }

    private static String replaceChartTypes(String text) {
        Matcher matcher = CHART_TYPE_EN.matcher(text);
        StringBuffer buffer = new StringBuffer();
        while (matcher.find()) {
            String token = matcher.group(1);
            if (token == null) {
                token = matcher.group(2);
            }
            if (token == null) {
                token = matcher.group(3);
            }
            String replacement = token == null ? "" : LlmChartTypeLabels.toRussian(token);
            if (replacement.isBlank()) {
                matcher.appendReplacement(buffer, "");
            } else {
                matcher.appendReplacement(buffer, Matcher.quoteReplacement(replacement));
            }
        }
        matcher.appendTail(buffer);
        return buffer.toString();
    }

    private static String replaceIsoDates(String text) {
        Matcher matcher = ISO_DATE.matcher(text);
        StringBuffer buffer = new StringBuffer();
        DateTimeFormatter out = DateTimeFormatter.ofPattern("dd.MM.yyyy", Locale.forLanguageTag("ru"));
        while (matcher.find()) {
            try {
                LocalDate date = LocalDate.parse(
                        matcher.group(1) + "-" + matcher.group(2) + "-" + matcher.group(3));
                matcher.appendReplacement(buffer, Matcher.quoteReplacement(out.format(date)));
            } catch (DateTimeParseException ignored) {
                matcher.appendReplacement(buffer, matcher.group(0));
            }
        }
        matcher.appendTail(buffer);
        return buffer.toString();
    }

    private static String softenJargon(String text) {
        return text
                .replace("агрегированной метрики", "показателя")
                .replace("агрегированная метрика", "показатель")
                .replace("агрегированную метрику", "показатель")
                .replace("агрегированного показателя", "показателя")
                .replace("визуализация выполнена", "данные представлены")
                .replace("Визуализация выполнена", "Данные представлены")
                .replace("временной ряд", "динамика показателя")
                .replace("Временной ряд", "Динамика показателя");
    }
}
