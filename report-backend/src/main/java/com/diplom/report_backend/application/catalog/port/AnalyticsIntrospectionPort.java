package com.diplom.report_backend.application.catalog.port;

import java.util.List;

public interface AnalyticsIntrospectionPort {

    List<AnalyticsObjectRow> discoverQueryableObjects();

    List<ColumnRow> listColumns(String schemaName, String objectName);

    record AnalyticsObjectRow(String schemaName, String objectName, String kind) {
    }

    record ColumnRow(String columnName, String dataType) {
    }
}
