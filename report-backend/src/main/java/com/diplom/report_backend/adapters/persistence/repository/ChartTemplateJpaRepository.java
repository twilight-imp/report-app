package com.diplom.report_backend.adapters.persistence.repository;

import com.diplom.report_backend.adapters.persistence.entity.ChartTemplateEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface ChartTemplateJpaRepository extends JpaRepository<ChartTemplateEntity, UUID> {
    List<ChartTemplateEntity> findByActive(boolean active);
}
