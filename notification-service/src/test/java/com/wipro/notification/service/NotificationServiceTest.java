package com.wipro.notification.service;

import com.wipro.notification.entity.Notification;
import com.wipro.notification.repository.NotificationRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class NotificationServiceTest {

    @Mock
    private NotificationRepository repository;

    @InjectMocks
    private NotificationService notificationService;

    @Test
    void getUserNotifications_returns_list() {
        when(repository.findByUserIdOrderByCreatedAtDesc(1L)).thenReturn(List.of());
        List<Notification> result = notificationService.getUserNotifications(1L);
        assertTrue(result.isEmpty());
    }

    @Test
    void sendManual_persists_notification() {
        when(repository.save(any(Notification.class))).thenAnswer(inv -> inv.getArgument(0));
        Notification sent = notificationService.sendManual(1L, "CUSTOM", "Hello", "REF-1");
        assertNotNull(sent);
        assertEquals(1L, sent.getUserId());
        assertEquals("CUSTOM", sent.getType());
        assertEquals("Hello", sent.getMessage());
        verify(repository).save(any(Notification.class));
    }

    @Test
    void getAll_returns_all() {
        when(repository.findAll()).thenReturn(List.of());
        List<Notification> all = notificationService.getAll();
        assertTrue(all.isEmpty());
    }
}
