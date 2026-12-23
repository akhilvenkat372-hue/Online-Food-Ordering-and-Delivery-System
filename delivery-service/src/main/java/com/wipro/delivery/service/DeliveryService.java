package com.wipro.delivery.service;

import com.wipro.common.exception.BusinessException;
import com.wipro.common.exception.ResourceNotFoundException;
import com.wipro.common.kafka.KafkaTopics;
import com.wipro.delivery.entity.Delivery;
import com.wipro.delivery.repository.DeliveryRepository;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
public class DeliveryService {

    private final DeliveryRepository repository;
    private final KafkaTemplate<String, String> kafkaTemplate;
    private final ObjectMapper objectMapper;

    @Transactional
    public Delivery assignDelivery(Long orderId, String orderNumber,
                                   String partnerName, String partnerPhone) {
        Delivery delivery = new Delivery();
        delivery.setOrderId(orderId);
        delivery.setOrderNumber(orderNumber);
        delivery.setDeliveryPartnerName(partnerName);
        delivery.setDeliveryPartnerPhone(partnerPhone);
        delivery.setStatus(Delivery.Status.ASSIGNED);
        delivery.setCurrentStage("PICKED_UP");
        delivery.setScheduledFor(Instant.now().plusSeconds(3600));
        delivery.setCreatedAt(Instant.now());
        repository.save(delivery);
        log.info("Delivery assigned: order {} partner {}", orderNumber, partnerName);
        return delivery;
    }

    @Transactional
    public Delivery updateStage(String orderNumber, String newStage, boolean completed) {
        Delivery delivery = repository.findByOrderNumber(orderNumber)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Delivery not found for order " + orderNumber));

        delivery.setCurrentStage(newStage);
        if (completed) {
            delivery.setStatus(Delivery.Status.COMPLETED);
            delivery.setCompletedAt(Instant.now());
        } else {
            delivery.setStatus(Delivery.Status.IN_PROGRESS);
        }
        repository.save(delivery);

        // Publish to Kafka so notification-service can alert the customer
        try {
            String payload = objectMapper.writeValueAsString(Map.of(
                    "orderNumber", orderNumber,
                    "newStage", newStage,
                    "completed", completed,
                    "timestamp", Instant.now().toString()));
            kafkaTemplate.send(KafkaTopics.DELIVERY_STATUS, payload);
        } catch (JsonProcessingException e) {
            log.error("Failed to serialize delivery status event", e);
        }

        log.info("Delivery {} moved to stage {} (completed={})", orderNumber, newStage, completed);
        return delivery;
    }

    @Transactional(readOnly = true)
    public Delivery getForOrder(String orderNumber) {
        return repository.findByOrderNumber(orderNumber)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "No delivery for order " + orderNumber));
    }

    @Transactional(readOnly = true)
    public List<Delivery> getForOrderId(Long orderId) {
        return repository.findByOrderId(orderId);
    }

    @Transactional(readOnly = true)
    public List<Delivery> getAll() {
        return repository.findAll();
    }

    @Transactional
    public Delivery markCompleted(String orderNumber) {
        Delivery delivery = getForOrder(orderNumber);
        if (delivery.getStatus() == Delivery.Status.COMPLETED) {
            throw new BusinessException("Delivery already completed for order " + orderNumber);
        }
        delivery.setStatus(Delivery.Status.COMPLETED);
        delivery.setCurrentStage("DELIVERED");
        delivery.setCompletedAt(Instant.now());
        repository.save(delivery);
        log.info("Delivery completed for order {}", orderNumber);
        return delivery;
    }
}
