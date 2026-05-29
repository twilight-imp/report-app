package com.diplom.report_backend.application.report.chart;

import com.fasterxml.jackson.annotation.JsonInclude;

import java.util.List;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record ChartDataRefPayload(int v, String source, List<ChartDataSeries> series) {

    @JsonInclude(JsonInclude.Include.NON_NULL)
    public record ChartDataSeries(String name, List<ChartDataPoint> points) {
    }

    @JsonInclude(JsonInclude.Include.NON_NULL)
    public record ChartDataPoint(String x, String y) {
    }
}
