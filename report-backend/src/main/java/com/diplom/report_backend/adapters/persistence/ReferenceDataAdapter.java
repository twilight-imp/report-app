package com.diplom.report_backend.adapters.persistence;

import com.diplom.report_backend.adapters.persistence.entity.ChartTemplateEntity;
import com.diplom.report_backend.adapters.persistence.entity.DatasetEntity;
import com.diplom.report_backend.adapters.persistence.repository.ChartTemplateJpaRepository;
import com.diplom.report_backend.adapters.persistence.repository.DatasetJpaRepository;
import com.diplom.report_backend.application.exception.ValidationException;
import com.diplom.report_backend.application.report.port.ReferenceDataPort;
import com.diplom.report_backend.domain.report.model.Dataset;
import com.diplom.report_backend.domain.report.model.ChartTemplate;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.UUID;

@Component
public class ReferenceDataAdapter implements ReferenceDataPort {

    private final DatasetJpaRepository datasetRepository;
    private final ChartTemplateJpaRepository chartTemplateRepository;

    public ReferenceDataAdapter(DatasetJpaRepository datasetRepository, ChartTemplateJpaRepository chartTemplateRepository) {
        this.datasetRepository = datasetRepository;
        this.chartTemplateRepository = chartTemplateRepository;
    }

    @Override
    public List<Dataset> findDatasetsByIds(List<UUID> ids) {
        List<DatasetEntity> entities = datasetRepository.findAllById(ids);
        if (entities.size() != ids.size()) {
            throw new ValidationException("One or more datasets not found");
        }
        return entities.stream()
                .map(dataset -> new Dataset(
                        dataset.getId(),
                        dataset.getName(),
                        dataset.getSourceType(),
                        dataset.getSourceName(),
                        dataset.getDateField()
                ))
                .toList();
    }

    @Override
    public List<ChartTemplate> findReportTemplatesByIds(List<UUID> ids) {
        List<ChartTemplateEntity> entities = chartTemplateRepository.findAllById(ids);
        if (entities.size() != ids.size()) {
            throw new ValidationException("One or more chart templates not found");
        }
        return entities.stream()
                .map(template -> new ChartTemplate(
                        template.getId(),
                        template.getName(),
                        template.getChartType(),
                        template.getXField(),
                        template.getYField(),
                        template.getAggregation(),
                        template.getDataset().getId()
                ))
                .toList();
    }
}
