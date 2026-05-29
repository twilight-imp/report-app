package com.diplom.report_backend.adapters.persistence;

import com.diplom.report_backend.adapters.persistence.entity.ChartTemplateEntity;
import com.diplom.report_backend.adapters.persistence.entity.DatasetEntity;
import com.diplom.report_backend.adapters.persistence.repository.ChartTemplateJpaRepository;
import com.diplom.report_backend.adapters.persistence.repository.DatasetJpaRepository;
import com.diplom.report_backend.application.catalog.port.CatalogPersistencePort;
import com.diplom.report_backend.application.exception.NotFoundException;
import com.diplom.report_backend.application.exception.ValidationException;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.UUID;

@Component
public class CatalogPersistenceAdapter implements CatalogPersistencePort {

    private final DatasetJpaRepository datasetRepository;
    private final ChartTemplateJpaRepository chartTemplateRepository;

    public CatalogPersistenceAdapter(
            DatasetJpaRepository datasetRepository,
            ChartTemplateJpaRepository chartTemplateRepository
    ) {
        this.datasetRepository = datasetRepository;
        this.chartTemplateRepository = chartTemplateRepository;
    }

    @Override
    public List<CatalogDatasetRow> listDatasetsOrderByName() {
        return datasetRepository.findAll().stream()
                .sorted(Comparator.comparing(item -> item.getName().toLowerCase(Locale.ROOT)))
                .map(this::toDatasetRow)
                .toList();
    }

    @Override
    public Optional<CatalogDatasetRow> findDatasetById(UUID id) {
        return datasetRepository.findById(id).map(this::toDatasetRow);
    }

    @Override
    public boolean existsDatasetBySourceName(String sourceName) {
        return datasetRepository.findBySourceName(sourceName).isPresent();
    }

    @Override
    public void saveDiscoveredDataset(NewCatalogDataset dataset) {
        DatasetEntity entity = new DatasetEntity();
        entity.setId(dataset.id());
        entity.setName(dataset.name());
        entity.setSourceType(dataset.sourceType());
        entity.setSourceName(dataset.sourceName());
        entity.setDateField(dataset.dateField());
        entity.setDescription(dataset.description());
        entity.setActive(true);
        entity.setCreatedAt(Instant.now());
        datasetRepository.save(entity);
    }

    @Override
    public List<CatalogChartTemplateRow> listChartTemplates(String scope) {
        String normalized = scope == null || scope.isBlank() ? "active" : scope.trim().toLowerCase(Locale.ROOT);
        List<ChartTemplateEntity> templates = switch (normalized) {
            case "archived" -> chartTemplateRepository.findByActive(false);
            case "all" -> chartTemplateRepository.findAll();
            default -> chartTemplateRepository.findByActive(true);
        };
        return templates.stream().map(this::toTemplateRow).toList();
    }

    @Override
    public Optional<CatalogChartTemplateRow> findChartTemplateById(UUID id) {
        return chartTemplateRepository.findById(id).map(this::toTemplateRow);
    }

    @Override
    public CatalogChartTemplateRow insertChartTemplate(NewChartTemplate template) {
        DatasetEntity dataset = datasetRepository.findById(template.datasetId())
                .orElseThrow(() -> new ValidationException("Dataset not found"));
        ChartTemplateEntity entity = new ChartTemplateEntity();
        entity.setId(template.id());
        entity.setDataset(dataset);
        entity.setName(template.name());
        entity.setChartType(template.chartType());
        entity.setXField(template.xField());
        entity.setYField(template.yField());
        entity.setAggregation(template.aggregation());
        entity.setActive(true);
        entity.setCreatedAt(Instant.now());
        return toTemplateRow(chartTemplateRepository.save(entity));
    }

    @Override
    public CatalogChartTemplateRow updateChartTemplate(UUID id, PatchChartTemplate patch) {
        ChartTemplateEntity template = chartTemplateRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Chart template not found"));
        if (patch.name() != null && !patch.name().isBlank()) {
            template.setName(patch.name().trim());
        }
        if (patch.chartType() != null && !patch.chartType().isBlank()) {
            template.setChartType(patch.chartType().trim().toUpperCase(Locale.ROOT));
        }
        if (patch.xField() != null && !patch.xField().isBlank()) {
            template.setXField(patch.xField().trim());
        }
        if (patch.yField() != null && !patch.yField().isBlank()) {
            template.setYField(patch.yField().trim());
        }
        if (patch.aggregation() != null) {
            template.setAggregation(patch.aggregation());
        }
        return toTemplateRow(chartTemplateRepository.save(template));
    }

    @Override
    public CatalogChartTemplateRow setChartTemplateActive(UUID id, boolean active) {
        ChartTemplateEntity template = chartTemplateRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Chart template not found"));
        template.setActive(active);
        return toTemplateRow(chartTemplateRepository.save(template));
    }

    private CatalogDatasetRow toDatasetRow(DatasetEntity entity) {
        return new CatalogDatasetRow(
                entity.getId(),
                entity.getName(),
                entity.getSourceType(),
                entity.getSourceName(),
                entity.getDateField()
        );
    }

    private CatalogChartTemplateRow toTemplateRow(ChartTemplateEntity template) {
        return new CatalogChartTemplateRow(
                template.getId(),
                template.getDataset().getId(),
                template.getName(),
                template.getChartType(),
                template.getXField(),
                template.getYField(),
                template.getAggregation(),
                template.isActive()
        );
    }
}
