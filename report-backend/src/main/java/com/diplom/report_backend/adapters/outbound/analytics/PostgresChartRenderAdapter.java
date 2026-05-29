package com.diplom.report_backend.adapters.outbound.analytics;

import com.diplom.report_backend.application.catalog.AnalyticsColumnResolver;
import com.diplom.report_backend.application.catalog.port.AnalyticsIntrospectionPort;
import com.diplom.report_backend.application.report.chart.ChartDataRefPayload.ChartDataPoint;
import com.diplom.report_backend.application.report.chart.ChartDataRefCodec;
import com.diplom.report_backend.application.report.chart.ChartDataRefPayload.ChartDataSeries;
import com.diplom.report_backend.application.report.chart.MonthlySeriesNormalizer;
import com.diplom.report_backend.application.report.port.ChartRenderPort;
import com.diplom.report_backend.domain.report.model.Chart;
import com.diplom.report_backend.domain.report.model.Dataset;
import com.diplom.report_backend.domain.report.model.ChartTemplate;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.dao.DataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

@Component
public class PostgresChartRenderAdapter implements ChartRenderPort {

    private static final Pattern SQL_OBJECT_PATTERN = Pattern.compile("^[a-zA-Z_][a-zA-Z0-9_]*\\.[a-zA-Z_][a-zA-Z0-9_]*$");
    private final JdbcTemplate analyticsJdbcTemplate;
    private final AnalyticsIntrospectionPort analyticsIntrospection;

    public PostgresChartRenderAdapter(
            @Qualifier("analyticsJdbcTemplate") JdbcTemplate analyticsJdbcTemplate,
            AnalyticsIntrospectionPort analyticsIntrospection
    ) {
        this.analyticsJdbcTemplate = analyticsJdbcTemplate;
        this.analyticsIntrospection = analyticsIntrospection;
    }

    @Override
    public Chart render(Dataset dataset, ChartTemplate template, LocalDate periodFrom, LocalDate periodTo) {
        String sourceName = dataset.sourceName();
        if (!SQL_OBJECT_PATTERN.matcher(sourceName).matches()) {
            throw new IllegalArgumentException("Unsupported source_name format: " + sourceName);
        }
        List<AnalyticsIntrospectionPort.ColumnRow> columns = listColumns(sourceName);
        List<String> columnNames = columns.stream().map(AnalyticsIntrospectionPort.ColumnRow::columnName).toList();
        Dataset resolvedDataset = resolveDataset(dataset, columnNames);
        ChartTemplate resolvedTemplate = resolveTemplate(template, columns, columnNames);

        SqlQuotedIdentifier.validate(resolvedTemplate.xField());
        String aggregationToken = resolveAggregationToken(resolvedTemplate.aggregation());
        boolean rawMode = "RAW".equals(aggregationToken);
        boolean countOnlyMode = AnalyticsColumnResolver.isCountOnlyAggregation(aggregationToken);

        List<String> yFields;
        if (countOnlyMode) {
            yFields = List.of();
        } else {
            yFields = AnalyticsColumnResolver.parseYFields(resolvedTemplate.yField()).stream()
                    .map(field -> AnalyticsColumnResolver.resolveMeasureColumn(field, columns))
                    .toList();
            yFields.forEach(SqlQuotedIdentifier::validate);
        }
        boolean multiSeriesMode = yFields.size() > 1
                && !countOnlyMode
                && supportsMultiSeriesChartType(resolvedTemplate.chartType());

        if (multiSeriesMode) {
            List<Object> params = buildFilterParams(resolvedDataset, periodFrom, periodTo);
            List<ChartDataSeries> seriesList = yFields.stream()
                    .map(yField -> {
                        String yExpression = buildYExpression(aggregationToken, rawMode, yField);
                        String sql = buildSeriesSql(resolvedDataset, resolvedTemplate.xField(), yExpression, rawMode);
                        List<ChartDataPoint> points = queryChartPoints(sql, params, sourceName);
                        if (MonthlySeriesNormalizer.shouldNormalize(
                                resolvedTemplate.xField(), rawMode, resolvedDataset.dateField())) {
                            points = MonthlySeriesNormalizer.fillMissingMonths(points, periodFrom, periodTo);
                        }
                        return new ChartDataSeries(yField, points);
                    })
                    .toList();
            String dataRef = ChartDataRefCodec.serialize(sourceName, seriesList);
            return new Chart(
                    resolvedTemplate.id(),
                    resolvedTemplate.name(),
                    resolvedTemplate.chartType(),
                    dataRef
            );
        }

        String firstYField = countOnlyMode ? null : yFields.get(0);
        String yExpression = countOnlyMode
                ? "count(*)"
                : buildYExpression(aggregationToken, rawMode, firstYField);

        List<Object> params = buildFilterParams(resolvedDataset, periodFrom, periodTo);
        String sql = buildSeriesSql(resolvedDataset, resolvedTemplate.xField(), yExpression, rawMode);

        List<ChartDataPoint> points = queryChartPoints(sql, params, sourceName);

        if (MonthlySeriesNormalizer.shouldNormalize(
                resolvedTemplate.xField(), rawMode, resolvedDataset.dateField())) {
            points = MonthlySeriesNormalizer.fillMissingMonths(points, periodFrom, periodTo);
        }

        String dataRef = ChartDataRefCodec.serialize(sourceName, List.of(new ChartDataSeries("Y", points)));
        return new Chart(
                resolvedTemplate.id(),
                resolvedTemplate.name(),
                resolvedTemplate.chartType(),
                dataRef
        );
    }

    private List<ChartDataPoint> queryChartPoints(String sql, List<Object> params, String sourceName) {
        try {
            return analyticsJdbcTemplate.query(
                    sql,
                    params.toArray(),
                    (rs, rowNum) -> new ChartDataPoint(rs.getString("x"), rs.getString("y"))
            );
        } catch (DataAccessException exception) {
            throw new IllegalArgumentException("Failed to read analytics source: " + sourceName, exception);
        }
    }

    private List<Object> buildFilterParams(Dataset dataset, LocalDate periodFrom, LocalDate periodTo) {
        List<Object> params = new ArrayList<>();
        if (dataset.dateField() != null && !dataset.dateField().isBlank()) {
            SqlQuotedIdentifier.validate(dataset.dateField());
            params.add(periodFrom);
            params.add(periodTo);
        }
        return params;
    }

    private static String buildYExpression(String aggregationToken, boolean rawMode, String yField) {
        if (rawMode) {
            return SqlQuotedIdentifier.quote(yField) + "::numeric";
        }
        return aggregationToken + "(" + SqlQuotedIdentifier.quote(yField) + "::numeric)";
    }

    private String buildSeriesSql(Dataset dataset, String xField, String yExpression, boolean rawMode) {
        boolean monthly = MonthlySeriesNormalizer.shouldNormalize(xField, rawMode, dataset.dateField());
        String xSelect = monthly
                ? SqlQuotedIdentifier.monthlyGroupExpression(xField) + " as x"
                : SqlQuotedIdentifier.quote(xField) + "::text as x";
        StringBuilder sql = new StringBuilder("select ")
                .append(xSelect)
                .append(", ")
                .append(yExpression)
                .append(" as y from ")
                .append(dataset.sourceName())
                .append(" ");
        if (dataset.dateField() != null && !dataset.dateField().isBlank()) {
            sql.append("where ").append(SqlQuotedIdentifier.quote(dataset.dateField())).append("::date between ? and ? ");
        }
        if (rawMode) {
            sql.append("order by 1 limit 400");
        } else if (monthly) {
            sql.append("group by date_trunc('month', ")
                    .append(SqlQuotedIdentifier.quote(xField))
                    .append("::timestamp) order by 1 limit 200");
        } else {
            sql.append("group by 1 order by 1 limit 200");
        }
        return sql.toString();
    }

    private boolean supportsMultiSeriesChartType(String chartType) {
        if (chartType == null || chartType.isBlank()) {
            return false;
        }
        String normalized = chartType.trim().toUpperCase();
        return "LINE".equals(normalized)
                || "BAR".equals(normalized)
                || "AREA".equals(normalized)
                || "STACKED_BAR".equals(normalized);
    }

    private List<AnalyticsIntrospectionPort.ColumnRow> listColumns(String sourceName) {
        String[] parts = sourceName.split("\\.");
        return analyticsIntrospection.listColumns(parts[0], parts[1]);
    }

    private Dataset resolveDataset(Dataset dataset, List<String> columnNames) {
        if (dataset.dateField() == null || dataset.dateField().isBlank()) {
            return dataset;
        }
        String resolvedDateField = AnalyticsColumnResolver.resolve(dataset.dateField(), columnNames);
        if (resolvedDateField.equals(dataset.dateField())) {
            return dataset;
        }
        return new Dataset(
                dataset.id(),
                dataset.name(),
                dataset.sourceType(),
                dataset.sourceName(),
                resolvedDateField
        );
    }

    private ChartTemplate resolveTemplate(
            ChartTemplate template,
            List<AnalyticsIntrospectionPort.ColumnRow> columns,
            List<String> columnNames
    ) {
        String resolvedX = AnalyticsColumnResolver.resolve(template.xField(), columnNames);
        String resolvedY;
        if (AnalyticsColumnResolver.isCountOnlyAggregation(template.aggregation())) {
            resolvedY = template.yField();
        } else {
            resolvedY = AnalyticsColumnResolver.parseYFields(template.yField()).stream()
                    .map(field -> AnalyticsColumnResolver.resolveMeasureColumn(field, columns))
                    .collect(Collectors.joining(AnalyticsColumnResolver.MULTI_Y_DELIMITER));
        }
        if (resolvedX.equals(template.xField()) && resolvedY.equals(template.yField())) {
            return template;
        }
        return new ChartTemplate(
                template.id(),
                template.name(),
                template.chartType(),
                resolvedX,
                resolvedY,
                template.aggregation(),
                template.datasetId()
        );
    }

    private String resolveAggregationToken(String aggregation) {
        if (aggregation == null || aggregation.isBlank()) {
            return "SUM";
        }
        String normalized = aggregation.trim().toUpperCase();
        return switch (normalized) {
            case "SUM", "AVG", "MIN", "MAX", "COUNT", "RAW", "COUNT_ONLY" -> normalized;
            default -> throw new IllegalArgumentException("Unsupported aggregation: " + aggregation);
        };
    }
}
