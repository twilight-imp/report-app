package com.diplom.report_backend.application.report.chart;

import com.diplom.report_backend.application.report.chart.ChartDataRefPayload.ChartDataPoint;
import com.diplom.report_backend.application.report.chart.ChartDataRefPayload.ChartDataSeries;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.util.List;

public final class ChartDataRefCodec {

    public static final int CURRENT_VERSION = 1;

    private static final ObjectMapper MAPPER = new ObjectMapper();

    private ChartDataRefCodec() {
    }

    public static String serialize(String source, List<ChartDataSeries> series) {
        return write(new ChartDataRefPayload(CURRENT_VERSION, source, series));
    }

    public static String write(ChartDataRefPayload payload) {
        try {
            return MAPPER.writeValueAsString(payload);
        } catch (JsonProcessingException exception) {
            throw new IllegalStateException("Failed to serialize chart dataRef", exception);
        }
    }

    public static ChartDataRefPayload parse(String dataRef) {
        if (dataRef == null || dataRef.isBlank()) {
            return emptyPayload();
        }
        String trimmed = dataRef.trim();
        if (!trimmed.startsWith("{")) {
            throw new IllegalArgumentException(
                    "chart data_ref must be JSON v1 (object starting with '{'), got: " + preview(trimmed));
        }
        return parseJson(trimmed);
    }

    public static boolean isJsonFormat(String dataRef) {
        return dataRef != null && dataRef.trim().startsWith("{");
    }

    private static ChartDataRefPayload parseJson(String json) {
        try {
            ChartDataRefPayload payload = MAPPER.readValue(json, ChartDataRefPayload.class);
            if (payload.series() == null || payload.series().isEmpty()) {
                return emptyPayload();
            }
            return payload;
        } catch (JsonProcessingException exception) {
            throw new IllegalArgumentException("Invalid chart dataRef JSON", exception);
        }
    }

    private static String preview(String value) {
        return value.length() <= 80 ? value : value.substring(0, 80) + "...";
    }

    private static ChartDataRefPayload emptyPayload() {
        return new ChartDataRefPayload(CURRENT_VERSION, "", List.of(new ChartDataSeries("Y", List.of())));
    }
}
