package com.diplom.report_backend.adapters.persistence.repository;

import com.diplom.report_backend.adapters.persistence.entity.ReportEntity;
import com.diplom.report_backend.domain.report.enums.ReportStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ReportJpaRepository extends JpaRepository<ReportEntity, UUID> {

    List<ReportEntity> findByArchivedIsFalse();

    List<ReportEntity> findByArchivedIsTrue();

    Page<ReportEntity> findByArchivedIsFalse(Pageable pageable);

    Page<ReportEntity> findByArchivedIsTrue(Pageable pageable);

    Page<ReportEntity> findAll(Pageable pageable);

    Page<ReportEntity> findByArchivedIsFalseAndScheduleIsNull(Pageable pageable);

    Page<ReportEntity> findByArchivedIsFalseAndScheduleIsNotNull(Pageable pageable);

    Page<ReportEntity> findByArchivedIsTrueAndScheduleIsNull(Pageable pageable);

    Page<ReportEntity> findByArchivedIsTrueAndScheduleIsNotNull(Pageable pageable);

    Page<ReportEntity> findByArchivedIsFalseAndScheduleId(UUID scheduleId, Pageable pageable);

    List<ReportEntity> findByStatusAndArchivedIsFalseAndCreatedAtBefore(ReportStatus status, Instant createdBefore);

    @Query("""
            select r from ReportEntity r
            where r.status = com.diplom.report_backend.domain.report.enums.ReportStatus.IN_PROGRESS
              and r.archived = false
              and (
                (r.startedAt is not null and r.startedAt < :startedBefore)
                or (r.startedAt is null and r.createdAt < :startedBefore)
              )
            """)
    List<ReportEntity> findStaleInProgress(@Param("startedBefore") Instant startedBefore);

    @Query("select r.createdBy.id from ReportEntity r where r.id = :reportId")
    Optional<UUID> findOwnerUserIdByReportId(@Param("reportId") UUID reportId);
}
