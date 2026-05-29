package com.diplom.report_backend.application.catalog;

import com.diplom.report_backend.application.catalog.port.AnalyticsIntrospectionPort.ColumnRow;

import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

public final class AnalyticsColumnResolver {

    public static final String MULTI_Y_DELIMITER = "|";

    private AnalyticsColumnResolver() {
    }

    public static String joinYFields(List<String> fields) {
        return String.join(MULTI_Y_DELIMITER, fields);
    }

    public static List<String> parseYFields(String yFieldRaw) {
        if (yFieldRaw == null || yFieldRaw.isBlank()) {
            throw new IllegalArgumentException("Unsupported y_field format: " + yFieldRaw);
        }
        String trimmed = yFieldRaw.trim();
        if (!trimmed.contains(MULTI_Y_DELIMITER)) {
            return List.of(trimmed);
        }
        return Arrays.stream(trimmed.split("\\|", -1))
                .map(String::trim)
                .filter(part -> !part.isBlank())
                .toList();
    }

    public static boolean isCountOnlyAggregation(String aggregation) {
        if (aggregation == null || aggregation.isBlank()) {
            return false;
        }
        String normalized = aggregation.trim().toUpperCase(Locale.ROOT);
        return "COUNT_ONLY".equals(normalized) || "COUNT".equals(normalized);
    }

    public static boolean isMeasurePlaceholder(String field) {
        if (field == null || field.isBlank()) {
            return true;
        }
        String trimmed = field.trim();
        return "id".equalsIgnoreCase(trimmed) || "_".equals(trimmed);
    }

    public static String resolveMeasureColumn(String requested, List<ColumnRow> columns) {
        if (isMeasurePlaceholder(requested)) {
            return pickDefaultMeasureColumn(columns)
                    .orElseThrow(() -> new IllegalArgumentException(
                            "No measure column found in analytics source. Available: " + columnNames(columns)
                    ));
        }
        return resolve(requested, columnNames(columns));
    }

    public static Optional<String> pickDefaultMeasureColumn(List<ColumnRow> columns) {
        Optional<String> numeric = columns.stream()
                .filter(column -> isNumericType(column.dataType()) && !isDateType(column.dataType()))
                .map(ColumnRow::columnName)
                .findFirst();
        if (numeric.isPresent()) {
            return numeric;
        }
        return columns.stream()
                .filter(column -> !isDateType(column.dataType()))
                .map(ColumnRow::columnName)
                .findFirst();
    }

    public static String resolve(String requested, List<String> actualColumns) {
        if (requested == null || requested.isBlank()) {
            throw new IllegalArgumentException("Unsupported field format: empty identifier");
        }
        if (actualColumns.contains(requested)) {
            return requested;
        }
        return actualColumns.stream()
                .filter(column -> column.equalsIgnoreCase(requested))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException(
                        "Column '" + requested + "' not found in analytics source. Available: " + actualColumns
                ));
    }

    public static boolean isDateType(String dataType) {
        if (dataType == null || dataType.isBlank()) {
            return false;
        }
        String normalized = dataType.toLowerCase(Locale.ROOT);
        return normalized.contains("date") || normalized.contains("timestamp");
    }

    public static boolean isNumericType(String dataType) {
        if (dataType == null || dataType.isBlank()) {
            return false;
        }
        String normalized = dataType.toLowerCase(Locale.ROOT);
        return normalized.contains("numeric")
                || normalized.contains("double")
                || normalized.contains("integer")
                || normalized.contains("bigint")
                || normalized.contains("real")
                || normalized.contains("decimal")
                || normalized.contains("float")
                || normalized.contains("number");
    }

    private static List<String> columnNames(List<ColumnRow> columns) {
        return columns.stream().map(ColumnRow::columnName).toList();
    }
}
