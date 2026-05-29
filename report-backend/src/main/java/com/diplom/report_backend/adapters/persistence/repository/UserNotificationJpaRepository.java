package com.diplom.report_backend.adapters.persistence.repository;

import com.diplom.report_backend.adapters.persistence.entity.UserNotificationEntity;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface UserNotificationJpaRepository extends JpaRepository<UserNotificationEntity, UUID> {

    List<UserNotificationEntity> findByUser_IdAndReadAtIsNullOrderByCreatedAtDesc(UUID userId, Pageable pageable);

    long countByUser_IdAndReadAtIsNull(UUID userId);

    Optional<UserNotificationEntity> findByIdAndUser_Id(UUID id, UUID userId);

    @Modifying
    @Query("""
            update UserNotificationEntity n
            set n.readAt = :readAt
            where n.user.id = :userId and n.readAt is null
            """)
    int markAllReadForUser(@Param("userId") UUID userId, @Param("readAt") Instant readAt);
}
