package com.diplom.report_backend.adapters.persistence.repository;

import com.diplom.report_backend.adapters.persistence.entity.ReportChartEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface ReportChartJpaRepository extends JpaRepository<ReportChartEntity, UUID> {
    List<ReportChartEntity> findByReport_Id(UUID reportId);
}
