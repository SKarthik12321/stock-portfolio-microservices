package com.portfolio.notification.controller;

import com.portfolio.notification.entity.NotificationLog;
import com.portfolio.notification.repository.NotificationLogRepository;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/notifications")
@Tag(name = "Notifications", description = "Notification history and management")
public class NotificationController {

    private final NotificationLogRepository notificationLogRepository;

    public NotificationController(NotificationLogRepository notificationLogRepository) {
        this.notificationLogRepository = notificationLogRepository;
    }

    @GetMapping
    @Operation(summary = "Get notification history (paginated)")
    public ResponseEntity<Page<NotificationLog>> getNotifications(
            @RequestHeader("X-User-Id") Long userId,
            Pageable pageable) {
        return ResponseEntity.ok(notificationLogRepository.findByUserId(userId, pageable));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get specific notification")
    public ResponseEntity<NotificationLog> getNotification(@PathVariable Long id) {
        return notificationLogRepository.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PatchMapping("/{id}/read")
    @Operation(summary = "Mark notification as read")
    public ResponseEntity<NotificationLog> markAsRead(@PathVariable Long id) {
        return notificationLogRepository.findById(id).map(n -> {
            n.setIsRead(true);
            return ResponseEntity.ok(notificationLogRepository.save(n));
        }).orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/unread-count")
    @Operation(summary = "Count unread notifications")
    public ResponseEntity<Map<String, Long>> getUnreadCount(@RequestHeader("X-User-Id") Long userId) {
        long count = notificationLogRepository.countByUserIdAndIsReadFalse(userId);
        return ResponseEntity.ok(Map.of("unreadCount", count));
    }
}
