package com.diplom.report_backend.adapters.persistence.repository;

import com.diplom.report_backend.adapters.persistence.entity.ReportFileEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ReportFileJpaRepository extends JpaRepository<ReportFileEntity, UUID> {
    List<ReportFileEntity> findByReport_Id(UUID reportId);
    Optional<ReportFileEntity> findByIdAndReport_Id(UUID id, UUID reportId);
}
