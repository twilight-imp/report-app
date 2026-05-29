package com.diplom.report_backend.application.report;

import com.diplom.report_backend.application.report.chart.ChartDataRefPayload.ChartDataPoint;
import com.diplom.report_backend.application.report.chart.ChartDataRefCodec;
import com.diplom.report_backend.application.report.chart.ChartDataRefPayload.ChartDataSeries;
import com.diplom.report_backend.domain.report.model.Chart;

final class ReportChartDataInspector {

    private ReportChartDataInspector() {
    }

    static boolean hasRenderableData(Chart chart) {
        if (chart == null) {
            return false;
        }
        String dataRef = chart.dataRef();
        if (dataRef == null || dataRef.isBlank()) {
            return false;
        }
        for (ChartDataSeries series : ChartDataRefCodec.parse(dataRef).series()) {
            if (series.points() != null) {
                for (ChartDataPoint point : series.points()) {
                    if (point.x() != null && !point.x().isBlank()
                            && point.y() != null && !point.y().isBlank()) {
                        return true;
                    }
                }
            }
        }
        return false;
    }
}
