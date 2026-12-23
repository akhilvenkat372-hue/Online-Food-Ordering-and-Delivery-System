package com.wipro.notification.controller;

import com.wipro.notification.entity.Notification;
import com.wipro.notification.service.NotificationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@Tag(name = "Notifications", description = "User notification history and manual notifications")
@RestController
@RequestMapping("/notifications")
@RequiredArgsConstructor
public class NotificationController {

    private final NotificationService notificationService;

    @Operation(summary = "Get notifications for a user")
    @GetMapping("/user/{userId}")
    public ResponseEntity<List<Notification>> getUserNotifications(@PathVariable Long userId) {
        return ResponseEntity.ok(notificationService.getUserNotifications(userId));
    }

    @Operation(summary = "Get all notifications (admin)")
    @GetMapping
    public ResponseEntity<List<Notification>> listAll() {
        return ResponseEntity.ok(notificationService.getAll());
    }

    @Operation(summary = "Send a manual notification to a user (admin)")
    @PostMapping("/send")
    public ResponseEntity<Notification> sendManual(@RequestBody Map<String, Object> body) {
        long userId = Long.parseLong(body.get("userId").toString());
        String type = body.getOrDefault("type", "CUSTOM").toString();
        String message = body.getOrDefault("message", "").toString();
        String referenceId = body.get("referenceId") != null ? body.get("referenceId").toString() : null;
        return ResponseEntity.status(201).body(notificationService.sendManual(userId, type, message, referenceId));
    }
}
