package com.diplom.report_backend.adapters.persistence.repository;

import com.diplom.report_backend.adapters.persistence.entity.ReportScheduleEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ReportScheduleJpaRepository extends JpaRepository<ReportScheduleEntity, UUID> {

    @Query("""
            select s from ReportScheduleEntity s
            where s.createdBy.id = :userId and s.archived = :archived
            """)
    Page<ReportScheduleEntity> findByOwnerAndArchived(
            @Param("userId") UUID userId,
            @Param("archived") boolean archived,
            Pageable pageable
    );

    @Query("""
            select s from ReportScheduleEntity s
            where s.id = :id and s.createdBy.id = :userId
            """)
    Optional<ReportScheduleEntity> findByIdAndOwner(@Param("id") UUID id, @Param("userId") UUID userId);

    @Query("""
            select s from ReportScheduleEntity s
            where s.enabled = true and s.archived = false
              and s.nextRunAt is not null and s.nextRunAt <= :now
            """)
    List<ReportScheduleEntity> findDue(@Param("now") Instant now);
}
