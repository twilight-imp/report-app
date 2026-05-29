package com.diplom.report_backend.adapters.persistence;

import com.diplom.report_backend.adapters.persistence.entity.ChartTemplateEntity;
import com.diplom.report_backend.adapters.persistence.entity.DatasetEntity;
import com.diplom.report_backend.adapters.persistence.entity.ReportScheduleEntity;
import com.diplom.report_backend.adapters.persistence.entity.UserEntity;
import com.diplom.report_backend.adapters.persistence.repository.ChartTemplateJpaRepository;
import com.diplom.report_backend.adapters.persistence.repository.DatasetJpaRepository;
import com.diplom.report_backend.adapters.persistence.repository.ReportScheduleJpaRepository;
import com.diplom.report_backend.adapters.persistence.repository.UserJpaRepository;
import com.diplom.report_backend.application.exception.NotFoundException;
import com.diplom.report_backend.application.exception.ValidationException;
import com.diplom.report_backend.application.schedule.dto.CreateReportScheduleCommand;
import com.diplom.report_backend.application.schedule.dto.UpdateReportScheduleCommand;
import com.diplom.report_backend.application.schedule.port.ReportSchedulePersistencePort;
import com.diplom.report_backend.domain.schedule.ReportSchedule;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Component
public class ReportSchedulePersistenceAdapter implements ReportSchedulePersistencePort {

    private final ReportScheduleJpaRepository scheduleRepository;
    private final UserJpaRepository userRepository;
    private final DatasetJpaRepository datasetRepository;
    private final ChartTemplateJpaRepository chartTemplateRepository;

    public ReportSchedulePersistenceAdapter(
            ReportScheduleJpaRepository scheduleRepository,
            UserJpaRepository userRepository,
            DatasetJpaRepository datasetRepository,
            ChartTemplateJpaRepository chartTemplateRepository
    ) {
        this.scheduleRepository = scheduleRepository;
        this.userRepository = userRepository;
        this.datasetRepository = datasetRepository;
        this.chartTemplateRepository = chartTemplateRepository;
    }

    @Override
    @Transactional
    public ReportSchedule create(CreateReportScheduleCommand command, Instant nextRunAt) {
        UserEntity user = resolveUser(command.createdByExternalId(), command.createdByDisplayName());
        List<DatasetEntity> datasets = loadDatasets(command.datasetIds());
        List<ChartTemplateEntity> templates = loadTemplates(command.chartTemplateIds());

        ReportScheduleEntity entity = new ReportScheduleEntity();
        entity.setId(UUID.randomUUID());
        entity.setName(command.name().trim());
        entity.setEnabled(true);
        entity.setArchived(false);
        entity.setFrequency(command.frequency());
        entity.setPeriodOffsetDays(Math.max(0, command.periodOffsetDays()));
        entity.setPeriodOffsetAnchor(command.periodOffsetAnchor());
        entity.setOutputFormat(command.outputFormat());
        entity.setCreatedBy(user);
        entity.setNextRunAt(nextRunAt);
        entity.setCreatedAt(Instant.now());
        entity.setUpdatedAt(Instant.now());
        entity.getDatasets().addAll(datasets);
        entity.getChartTemplates().addAll(templates);
        return ReportScheduleEntityMapper.toDomain(scheduleRepository.save(entity));
    }

    @Override
    @Transactional(readOnly = true)
    public ReportSchedule getByIdForOwner(UUID scheduleId, UUID ownerUserId) {
        return ReportScheduleEntityMapper.toDomain(loadOwned(scheduleId, ownerUserId));
    }

    @Override
    @Transactional(readOnly = true)
    public ReportSchedule getById(UUID scheduleId) {
        return ReportScheduleEntityMapper.toDomain(scheduleRepository.findById(scheduleId)
                .orElseThrow(() -> new NotFoundException("Report schedule not found")));
    }

    @Override
    @Transactional(readOnly = true)
    public ReportScheduleListSlice findPage(
            UUID ownerUserId,
            boolean archived,
            int page,
            int size,
            boolean newestFirst
    ) {
        Sort.Direction direction = newestFirst ? Sort.Direction.DESC : Sort.Direction.ASC;
        Page<ReportScheduleEntity> result = scheduleRepository.findByOwnerAndArchived(
                ownerUserId,
                archived,
                PageRequest.of(page, size, Sort.by(direction, "createdAt").and(Sort.by(direction, "id")))
        );
        return new ReportScheduleListSlice(
                result.getContent().stream().map(ReportScheduleEntityMapper::toDomain).toList(),
                result.getTotalElements(),
                result.getTotalPages(),
                result.getNumber(),
                result.getSize()
        );
    }

    @Override
    @Transactional
    public ReportSchedule update(
            UUID scheduleId,
            UUID ownerUserId,
            UpdateReportScheduleCommand command,
            Instant nextRunAt
    ) {
        ReportScheduleEntity entity = loadOwned(scheduleId, ownerUserId);
        if (command.name() != null && !command.name().isBlank()) {
            entity.setName(command.name().trim());
        }
        if (command.enabled() != null) {
            entity.setEnabled(command.enabled());
        }
        if (command.frequency() != null) {
            entity.setFrequency(command.frequency());
        }
        if (command.periodOffsetAnchor() != null) {
            entity.setPeriodOffsetAnchor(command.periodOffsetAnchor());
        }
        if (command.periodOffsetDays() != null) {
            entity.setPeriodOffsetDays(Math.max(0, command.periodOffsetDays()));
        }
        if (command.outputFormat() != null) {
            entity.setOutputFormat(command.outputFormat());
        }
        if (command.datasetIds() != null && !command.datasetIds().isEmpty()) {
            entity.getDatasets().clear();
            entity.getDatasets().addAll(loadDatasets(command.datasetIds()));
        }
        if (command.chartTemplateIds() != null && !command.chartTemplateIds().isEmpty()) {
            entity.getChartTemplates().clear();
            entity.getChartTemplates().addAll(loadTemplates(command.chartTemplateIds()));
        }
        if (nextRunAt != null) {
            entity.setNextRunAt(nextRunAt);
        }
        entity.setUpdatedAt(Instant.now());
        return ReportScheduleEntityMapper.toDomain(scheduleRepository.save(entity));
    }

    @Override
    @Transactional
    public ReportSchedule setArchived(UUID scheduleId, UUID ownerUserId, boolean archived) {
        ReportScheduleEntity entity = loadOwned(scheduleId, ownerUserId);
        entity.setArchived(archived);
        entity.setUpdatedAt(Instant.now());
        return ReportScheduleEntityMapper.toDomain(scheduleRepository.save(entity));
    }

    @Override
    @Transactional(readOnly = true)
    public List<UUID> findDueIds(Instant now) {
        return scheduleRepository.findDue(now).stream().map(ReportScheduleEntity::getId).toList();
    }

    @Override
    @Transactional
    public void updateRunTimestamps(UUID scheduleId, Instant lastRunAt, Instant nextRunAt) {
        ReportScheduleEntity entity = scheduleRepository.findById(scheduleId)
                .orElseThrow(() -> new NotFoundException("Report schedule not found"));
        entity.setLastRunAt(lastRunAt);
        entity.setNextRunAt(nextRunAt);
        entity.setUpdatedAt(Instant.now());
        scheduleRepository.save(entity);
    }

    @Override
    @Transactional
    public UUID resolveOwnerUserId(String externalId, String displayName) {
        return resolveUser(externalId, displayName).getId();
    }

    private ReportScheduleEntity loadOwned(UUID scheduleId, UUID ownerUserId) {
        return scheduleRepository.findByIdAndOwner(scheduleId, ownerUserId)
                .orElseThrow(() -> new NotFoundException("Report schedule not found"));
    }

    private UserEntity resolveUser(String externalId, String displayName) {
        return userRepository.findByExternalId(externalId)
                .orElseGet(() -> {
                    UserEntity user = new UserEntity();
                    user.setId(UUID.randomUUID());
                    user.setExternalId(externalId);
                    user.setDisplayName(displayName);
                    return userRepository.save(user);
                });
    }

    private List<DatasetEntity> loadDatasets(List<UUID> ids) {
        List<DatasetEntity> datasets = datasetRepository.findAllById(ids);
        if (datasets.size() != ids.size()) {
            throw new ValidationException("One or more datasets not found");
        }
        return datasets;
    }

    private List<ChartTemplateEntity> loadTemplates(List<UUID> ids) {
        List<ChartTemplateEntity> templates = chartTemplateRepository.findAllById(ids);
        if (templates.size() != ids.size()) {
            throw new ValidationException("One or more chart templates not found");
        }
        return new ArrayList<>(templates);
    }

}
