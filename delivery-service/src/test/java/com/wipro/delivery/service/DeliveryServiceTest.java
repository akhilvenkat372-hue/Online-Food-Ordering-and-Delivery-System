package com.wipro.delivery.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.wipro.common.exception.BusinessException;
import com.wipro.common.exception.ResourceNotFoundException;
import com.wipro.delivery.entity.Delivery;
import com.wipro.delivery.repository.DeliveryRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.kafka.core.KafkaTemplate;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class DeliveryServiceTest {

    @Mock
    private DeliveryRepository repository;

    @Mock
    private KafkaTemplate<String, String> kafkaTemplate;

    @Mock
    private ObjectMapper objectMapper;

    @InjectMocks
    private DeliveryService deliveryService;

    @Test
    void assignDelivery_creates_record() {
        when(repository.save(any(Delivery.class))).thenAnswer(inv -> inv.getArgument(0));
        Delivery delivery = deliveryService.assignDelivery(1L, "ORD-123", "John", "+91-1234567890");
        assertNotNull(delivery);
        assertEquals("ORD-123", delivery.getOrderNumber());
        assertEquals(Delivery.Status.ASSIGNED, delivery.getStatus());
        assertEquals("PICKED_UP", delivery.getCurrentStage());
        verify(repository).save(any(Delivery.class));
    }

    @Test
    void updateStage_success() throws Exception {
        Delivery existing = new Delivery();
        existing.setOrderNumber("ORD-123");
        existing.setStatus(Delivery.Status.ASSIGNED);
        when(repository.findByOrderNumber("ORD-123")).thenReturn(Optional.of(existing));
        when(repository.save(any(Delivery.class))).thenAnswer(inv -> inv.getArgument(0));
        when(objectMapper.writeValueAsString(any())).thenReturn("{\"orderNumber\":\"ORD-123\"}");

        Delivery updated = deliveryService.updateStage("ORD-123", "IN_TRANSIT", false);
        assertEquals("IN_TRANSIT", updated.getCurrentStage());
        assertEquals(Delivery.Status.IN_PROGRESS, updated.getStatus());
        verify(kafkaTemplate).send(anyString(), anyString());
    }

    @Test
    void updateStage_completed() throws Exception {
        Delivery existing = new Delivery();
        existing.setOrderNumber("ORD-123");
        existing.setStatus(Delivery.Status.IN_PROGRESS);
        when(repository.findByOrderNumber("ORD-123")).thenReturn(Optional.of(existing));
        when(repository.save(any(Delivery.class))).thenAnswer(inv -> inv.getArgument(0));
        when(objectMapper.writeValueAsString(any())).thenReturn("{\"orderNumber\":\"ORD-123\"}");

        Delivery updated = deliveryService.updateStage("ORD-123", "DELIVERED", true);
        assertEquals(Delivery.Status.COMPLETED, updated.getStatus());
        assertNotNull(updated.getCompletedAt());
    }

    @Test
    void markCompleted_already_completed_throws() {
        Delivery delivery = new Delivery();
        delivery.setOrderNumber("ORD-123");
        delivery.setStatus(Delivery.Status.COMPLETED);
        when(repository.findByOrderNumber("ORD-123")).thenReturn(Optional.of(delivery));

        assertThrows(BusinessException.class,
                () -> deliveryService.markCompleted("ORD-123"));
    }

    @Test
    void getForOrder_not_found_throws() {
        when(repository.findByOrderNumber("MISSING")).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class,
                () -> deliveryService.getForOrder("MISSING"));
    }
}
