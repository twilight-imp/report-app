package com.diplom.report_backend.adapters.persistence.repository;

import com.diplom.report_backend.adapters.persistence.entity.DatasetEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface DatasetJpaRepository extends JpaRepository<DatasetEntity, UUID> {
    Optional<DatasetEntity> findBySourceName(String sourceName);
}
