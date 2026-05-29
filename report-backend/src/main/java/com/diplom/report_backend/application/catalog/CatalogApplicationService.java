package com.diplom.report_backend.application.catalog;

import com.diplom.report_backend.application.catalog.dto.ChartTemplateItem;
import com.diplom.report_backend.application.catalog.dto.CreateChartTemplateCommand;
import com.diplom.report_backend.application.catalog.dto.DatasetFieldItem;
import com.diplom.report_backend.application.catalog.dto.DatasetListItem;
import com.diplom.report_backend.application.catalog.dto.UpdateChartTemplateCommand;
import com.diplom.report_backend.application.catalog.port.AnalyticsIntrospectionPort;
import com.diplom.report_backend.application.catalog.port.AnalyticsIntrospectionPort.ColumnRow;
import com.diplom.report_backend.application.catalog.port.CatalogPersistencePort;
import com.diplom.report_backend.application.catalog.port.CatalogPersistencePort.CatalogChartTemplateRow;
import com.diplom.report_backend.application.catalog.port.CatalogPersistencePort.CatalogDatasetRow;
import com.diplom.report_backend.application.catalog.port.CatalogPersistencePort.NewCatalogDataset;
import com.diplom.report_backend.application.catalog.port.CatalogPersistencePort.NewChartTemplate;
import com.diplom.report_backend.application.catalog.port.CatalogPersistencePort.PatchChartTemplate;
import com.diplom.report_backend.application.exception.NotFoundException;
import com.diplom.report_backend.application.exception.ValidationException;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Locale;
import java.util.UUID;

@Service
public class CatalogApplicationService {

    private final CatalogPersistencePort catalogPersistence;
    private final AnalyticsIntrospectionPort analyticsIntrospection;

    public CatalogApplicationService(
            CatalogPersistencePort catalogPersistence,
            AnalyticsIntrospectionPort analyticsIntrospection
    ) {
        this.catalogPersistence = catalogPersistence;
        this.analyticsIntrospection = analyticsIntrospection;
    }

    public List<DatasetListItem> listDatasets() {
        syncDatasetsFromAnalytics();
        return catalogPersistence.listDatasetsOrderByName().stream()
                .map(row -> new DatasetListItem(row.id(), row.name()))
                .toList();
    }

    public List<ChartTemplateItem> listChartTemplates(String scope) {
        return catalogPersistence.listChartTemplates(scope).stream()
                .map(this::toItem)
                .toList();
    }

    public List<DatasetFieldItem> datasetFields(UUID datasetId) {
        syncDatasetsFromAnalytics();
        CatalogDatasetRow dataset = catalogPersistence.findDatasetById(datasetId)
                .orElseThrow(() -> new NotFoundException("Dataset not found"));
        String[] parts = dataset.sourceName().split("\\.");
        if (parts.length != 2) {
            throw new ValidationException("Unsupported source_name format");
        }
        return analyticsIntrospection.listColumns(parts[0], parts[1]).stream()
                .map(this::toFieldItem)
                .toList();
    }

    public ChartTemplateItem createChartTemplate(CreateChartTemplateCommand command) {
        CatalogDatasetRow dataset = catalogPersistence.findDatasetById(command.datasetId())
                .orElseThrow(() -> new ValidationException("Dataset not found"));
        UUID datasetId = dataset.id();
        String aggregation = resolveAggregationToken(command.aggregationMode(), command.aggregation());
        String yField = resolveYFieldForCreate(command.yField(), aggregation, dataset);
        CatalogChartTemplateRow saved = catalogPersistence.insertChartTemplate(new NewChartTemplate(
                UUID.randomUUID(),
                datasetId,
                command.name().trim(),
                command.chartType().trim().toUpperCase(Locale.ROOT),
                command.xField().trim(),
                yField,
                aggregation
        ));
        return toItem(saved);
    }

    public ChartTemplateItem updateChartTemplate(UUID id, UpdateChartTemplateCommand command) {
        String aggregationPatch = null;
        if (command.aggregationMode() != null || command.aggregation() != null) {
            aggregationPatch = resolveAggregationToken(command.aggregationMode(), command.aggregation());
        }
        PatchChartTemplate patch = new PatchChartTemplate(
                command.name(),
                command.chartType(),
                command.xField(),
                command.yField(),
                aggregationPatch
        );
        return toItem(catalogPersistence.updateChartTemplate(id, patch));
    }

    public ChartTemplateItem archiveChartTemplate(UUID id) {
        return toItem(catalogPersistence.setChartTemplateActive(id, false));
    }

    public ChartTemplateItem restoreChartTemplate(UUID id) {
        return toItem(catalogPersistence.setChartTemplateActive(id, true));
    }

    private void syncDatasetsFromAnalytics() {
        for (AnalyticsIntrospectionPort.AnalyticsObjectRow object : analyticsIntrospection.discoverQueryableObjects()) {
            String sourceName = object.schemaName() + "." + object.objectName();
            if (catalogPersistence.existsDatasetBySourceName(sourceName)) {
                continue;
            }
            String dateField = detectDateField(object.schemaName(), object.objectName());
            catalogPersistence.saveDiscoveredDataset(new NewCatalogDataset(
                    UUID.randomUUID(),
                    object.objectName(),
                    object.kind(),
                    sourceName,
                    dateField,
                    "Auto-discovered from analytics DB"
            ));
        }
    }

    private String detectDateField(String schemaName, String objectName) {
        return detectDateField(analyticsIntrospection.listColumns(schemaName, objectName));
    }

    private String detectDateField(List<ColumnRow> columns) {
        return columns.stream()
                .filter(column -> AnalyticsColumnResolver.isDateType(column.dataType()))
                .map(ColumnRow::columnName)
                .findFirst()
                .orElse(null);
    }

    private DatasetFieldItem toFieldItem(ColumnRow column) {
        String dataType = column.dataType();
        boolean numeric = AnalyticsColumnResolver.isNumericType(dataType);
        boolean dateLike = AnalyticsColumnResolver.isDateType(dataType);
        return new DatasetFieldItem(column.columnName(), dataType, numeric, dateLike);
    }

    private ChartTemplateItem toItem(CatalogChartTemplateRow row) {
        return new ChartTemplateItem(
                row.id(),
                row.datasetId(),
                row.name(),
                row.chartType(),
                row.xField(),
                row.yField(),
                row.aggregation() == null ? "SUM" : row.aggregation(),
                row.active()
        );
    }

    private String resolveYFieldForCreate(String requestedYField, String aggregation, CatalogDatasetRow dataset) {
        if (requestedYField != null && !requestedYField.isBlank()) {
            return requestedYField.trim();
        }
        if (AnalyticsColumnResolver.isCountOnlyAggregation(aggregation)) {
            return "_";
        }
        String[] parts = dataset.sourceName().split("\\.");
        if (parts.length != 2) {
            throw new ValidationException("Unsupported source_name format");
        }
        List<ColumnRow> columns = analyticsIntrospection.listColumns(parts[0], parts[1]);
        return AnalyticsColumnResolver.pickDefaultMeasureColumn(columns)
                .orElseThrow(() -> new ValidationException(
                        "y_field is required: dataset has no non-date columns"
                ));
    }

    private String resolveAggregationToken(String mode, String aggregation) {
        String normalizedMode = mode == null || mode.isBlank() ? "AGGREGATED" : mode.trim().toUpperCase(Locale.ROOT);
        return switch (normalizedMode) {
            case "RAW" -> "RAW";
            case "COUNT_ONLY" -> "COUNT_ONLY";
            default -> aggregation == null || aggregation.isBlank() ? "SUM" : aggregation.trim().toUpperCase(Locale.ROOT);
        };
    }
}
