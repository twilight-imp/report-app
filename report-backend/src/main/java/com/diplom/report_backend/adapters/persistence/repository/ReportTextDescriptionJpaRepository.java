package com.diplom.report_backend.adapters.persistence.repository;

import com.diplom.report_backend.adapters.persistence.entity.ReportTextDescriptionEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface ReportTextDescriptionJpaRepository extends JpaRepository<ReportTextDescriptionEntity, UUID> {
    List<ReportTextDescriptionEntity> findByReport_Id(UUID reportId);
}
