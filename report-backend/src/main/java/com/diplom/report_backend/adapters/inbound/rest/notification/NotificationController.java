package com.diplom.report_backend.adapters.inbound.rest.notification;

import com.diplom.report_backend.adapters.persistence.repository.UserJpaRepository;
import com.diplom.report_backend.application.exception.NotFoundException;
import com.diplom.report_backend.application.notification.NotificationApplicationService;
import com.diplom.report_backend.application.notification.dto.NotificationView;
import com.diplom.report_backend.config.ReportUserResolver;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/notifications")
public class NotificationController {

    private final NotificationApplicationService notificationService;
    private final ReportUserResolver reportUserResolver;
    private final UserJpaRepository userRepository;

    public NotificationController(
            NotificationApplicationService notificationService,
            ReportUserResolver reportUserResolver,
            UserJpaRepository userRepository
    ) {
        this.notificationService = notificationService;
        this.reportUserResolver = reportUserResolver;
        this.userRepository = userRepository;
    }

    @GetMapping("/unread")
    public List<NotificationView> unread(@RequestParam(defaultValue = "20") int limit) {
        return currentUserId()
                .map(userId -> notificationService.findUnread(userId, limit))
                .orElse(List.of());
    }

    @GetMapping("/unread-count")
    public Map<String, Long> unreadCount() {
        long count = currentUserId()
                .map(notificationService::countUnread)
                .orElse(0L);
        return Map.of("count", count);
    }

    @PostMapping("/{id}/read")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void markRead(@PathVariable UUID id) {
        boolean updated = notificationService.markRead(requireCurrentUserId(), id);
        if (!updated) {
            throw new NotFoundException("Notification not found");
        }
    }

    @PostMapping("/read-all")
    public Map<String, Integer> markAllRead() {
        return Map.of("updated", notificationService.markAllRead(requireCurrentUserId()));
    }

    private java.util.Optional<UUID> currentUserId() {
        ReportUserResolver.ResolvedReportAuthor author = reportUserResolver.resolveCurrentAuthor();
        return userRepository.findByExternalId(author.externalId()).map(user -> user.getId());
    }

    private UUID requireCurrentUserId() {
        return currentUserId().orElseThrow(() -> new NotFoundException("User not found"));
    }
}
