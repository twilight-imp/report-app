package com.diplom.report_backend.application.catalog.port;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface CatalogPersistencePort {

    List<CatalogDatasetRow> listDatasetsOrderByName();

    Optional<CatalogDatasetRow> findDatasetById(UUID id);

    boolean existsDatasetBySourceName(String sourceName);

    void saveDiscoveredDataset(NewCatalogDataset dataset);

    List<CatalogChartTemplateRow> listChartTemplates(String scope);

    Optional<CatalogChartTemplateRow> findChartTemplateById(UUID id);

    CatalogChartTemplateRow insertChartTemplate(NewChartTemplate template);

    CatalogChartTemplateRow updateChartTemplate(UUID id, PatchChartTemplate patch);

    CatalogChartTemplateRow setChartTemplateActive(UUID id, boolean active);

    record CatalogDatasetRow(UUID id, String name, String sourceType, String sourceName, String dateField) {
    }

    record NewCatalogDataset(UUID id, String name, String sourceType, String sourceName, String dateField, String description) {
    }

    record CatalogChartTemplateRow(
            UUID id,
            UUID datasetId,
            String name,
            String chartType,
            String xField,
            String yField,
            String aggregation,
            boolean active
    ) {
    }

    record NewChartTemplate(
            UUID id,
            UUID datasetId,
            String name,
            String chartType,
            String xField,
            String yField,
            String aggregation
    ) {
    }

    record PatchChartTemplate(String name, String chartType, String xField, String yField, String aggregation) {
    }
}
