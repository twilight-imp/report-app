package com.diplom.report_backend.adapters.outbound.analytics;

import com.diplom.report_backend.application.catalog.port.AnalyticsIntrospectionPort;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class AnalyticsIntrospectionAdapter implements AnalyticsIntrospectionPort {

    private final JdbcTemplate analyticsJdbcTemplate;

    public AnalyticsIntrospectionAdapter(@Qualifier("analyticsJdbcTemplate") JdbcTemplate analyticsJdbcTemplate) {
        this.analyticsJdbcTemplate = analyticsJdbcTemplate;
    }

    @Override
    public List<AnalyticsObjectRow> discoverQueryableObjects() {
        String sql = """
                select table_schema as schema_name, table_name as object_name, 'POSTGRES_TABLE' as kind
                from information_schema.tables
                where table_schema in ('public', 'dbt_marts')
                  and table_type = 'BASE TABLE'
                union all
                select table_schema as schema_name, table_name as object_name, 'POSTGRES_VIEW' as kind
                from information_schema.views
                where table_schema in ('public', 'dbt_marts')
                union all
                select schemaname as schema_name, matviewname as object_name, 'POSTGRES_MATVIEW' as kind
                from pg_matviews
                where schemaname in ('public', 'dbt_marts')
                """;
        return analyticsJdbcTemplate.query(
                sql,
                (rs, rowNum) -> new AnalyticsObjectRow(
                        rs.getString("schema_name"),
                        rs.getString("object_name"),
                        rs.getString("kind")
                )
        );
    }

    @Override
    public List<ColumnRow> listColumns(String schemaName, String objectName) {
        String sql = """
                select column_name, data_type
                from information_schema.columns
                where table_schema = ? and table_name = ?
                order by ordinal_position
                """;
        return analyticsJdbcTemplate.query(
                sql,
                ps -> {
                    ps.setString(1, schemaName);
                    ps.setString(2, objectName);
                },
                (rs, rowNum) -> new ColumnRow(rs.getString("column_name"), rs.getString("data_type"))
        );
    }
}
