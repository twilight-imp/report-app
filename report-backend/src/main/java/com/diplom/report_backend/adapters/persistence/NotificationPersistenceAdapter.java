package com.diplom.report_backend.adapters.persistence;

import com.diplom.report_backend.adapters.persistence.entity.ReportEntity;
import com.diplom.report_backend.adapters.persistence.entity.UserEntity;
import com.diplom.report_backend.adapters.persistence.entity.UserNotificationEntity;
import com.diplom.report_backend.adapters.persistence.repository.ReportJpaRepository;
import com.diplom.report_backend.adapters.persistence.repository.UserJpaRepository;
import com.diplom.report_backend.adapters.persistence.repository.UserNotificationJpaRepository;
import com.diplom.report_backend.application.notification.dto.CreateNotificationCommand;
import com.diplom.report_backend.application.notification.dto.NotificationView;
import com.diplom.report_backend.application.notification.port.NotificationPort;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Component
public class NotificationPersistenceAdapter implements NotificationPort {

    private final UserNotificationJpaRepository notificationRepository;
    private final UserJpaRepository userRepository;
    private final ReportJpaRepository reportRepository;

    public NotificationPersistenceAdapter(
            UserNotificationJpaRepository notificationRepository,
            UserJpaRepository userRepository,
            ReportJpaRepository reportRepository
    ) {
        this.notificationRepository = notificationRepository;
        this.userRepository = userRepository;
        this.reportRepository = reportRepository;
    }

    @Override
    @Transactional
    public void create(CreateNotificationCommand command) {
        UserEntity user = userRepository.findById(command.userId())
                .orElseThrow(() -> new IllegalStateException("User not found: " + command.userId()));
        ReportEntity report = reportRepository.findById(command.reportId())
                .orElseThrow(() -> new IllegalStateException("Report not found: " + command.reportId()));

        UserNotificationEntity entity = new UserNotificationEntity();
        entity.setId(UUID.randomUUID());
        entity.setUser(user);
        entity.setReport(report);
        entity.setKind(command.kind());
        entity.setTitle(command.title());
        entity.setMessage(command.message());
        entity.setCreatedAt(Instant.now());
        notificationRepository.save(entity);
    }

    @Override
    @Transactional(readOnly = true)
    public List<NotificationView> findUnreadForUser(UUID userId, int limit) {
        return notificationRepository
                .findByUser_IdAndReadAtIsNullOrderByCreatedAtDesc(userId, PageRequest.of(0, limit))
                .stream()
                .map(this::toView)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public long countUnread(UUID userId) {
        return notificationRepository.countByUser_IdAndReadAtIsNull(userId);
    }

    @Override
    @Transactional
    public boolean markRead(UUID notificationId, UUID userId) {
        return notificationRepository.findByIdAndUser_Id(notificationId, userId)
                .map(entity -> {
                    if (entity.getReadAt() == null) {
                        entity.setReadAt(Instant.now());
                        notificationRepository.save(entity);
                    }
                    return true;
                })
                .orElse(false);
    }

    @Override
    @Transactional
    public int markAllRead(UUID userId) {
        return notificationRepository.markAllReadForUser(userId, Instant.now());
    }

    private NotificationView toView(UserNotificationEntity entity) {
        return new NotificationView(
                entity.getId(),
                entity.getReport().getId(),
                entity.getKind(),
                entity.getTitle(),
                entity.getMessage(),
                entity.getReadAt() != null,
                entity.getCreatedAt()
        );
    }
}
