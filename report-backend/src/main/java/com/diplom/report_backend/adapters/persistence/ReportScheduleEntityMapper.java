package com.diplom.report_backend.adapters.persistence;

import com.diplom.report_backend.adapters.persistence.entity.ChartTemplateEntity;
import com.diplom.report_backend.adapters.persistence.entity.DatasetEntity;
import com.diplom.report_backend.adapters.persistence.entity.ReportScheduleEntity;
import com.diplom.report_backend.domain.schedule.ReportSchedule;

final class ReportScheduleEntityMapper {

    private ReportScheduleEntityMapper() {
    }

    static ReportSchedule toDomain(ReportScheduleEntity entity) {
        return new ReportSchedule(
                entity.getId(),
                entity.getName(),
                entity.isEnabled(),
                entity.isArchived(),
                entity.getFrequency(),
                entity.getPeriodOffsetDays(),
                entity.getPeriodOffsetAnchor(),
                entity.getOutputFormat(),
                entity.getCreatedBy().getId(),
                entity.getCreatedBy().getExternalId(),
                entity.getCreatedBy().getDisplayName(),
                entity.getDatasets().stream().map(DatasetEntity::getId).toList(),
                entity.getDatasets().stream().map(DatasetEntity::getName).toList(),
                entity.getChartTemplates().stream().map(ChartTemplateEntity::getId).toList(),
                entity.getChartTemplates().stream().map(ChartTemplateEntity::getName).toList(),
                entity.getLastRunAt(),
                entity.getNextRunAt(),
                entity.getCreatedAt(),
                entity.getUpdatedAt()
        );
    }
}
