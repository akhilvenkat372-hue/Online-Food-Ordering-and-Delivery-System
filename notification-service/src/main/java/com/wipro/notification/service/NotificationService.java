package com.wipro.notification.service;

import com.wipro.notification.entity.Notification;
import com.wipro.notification.repository.NotificationRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class NotificationService {

    private final NotificationRepository repository;

    @Transactional(readOnly = true)
    public List<Notification> getUserNotifications(Long userId) {
        return repository.findByUserIdOrderByCreatedAtDesc(userId);
    }

    @Transactional(readOnly = true)
    public List<Notification> getAll() {
        return repository.findAll();
    }

    @Transactional
    public Notification sendManual(long userId, String type, String message, String referenceId) {
        Notification n = new Notification();
        n.setUserId(userId);
        n.setType(type);
        n.setMessage(message);
        n.setReferenceId(referenceId);
        n.setChannel(Notification.Channel.PUSH);
        n.setCreatedAt(Instant.now());
        Notification saved = repository.save(n);
        log.info("Manual notification sent to user {}: {}", userId, message);
        return saved;
    }
}
