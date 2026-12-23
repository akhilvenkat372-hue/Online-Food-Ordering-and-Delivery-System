package com.wipro.delivery.kafka;

import com.wipro.common.kafka.KafkaTopics;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.wipro.delivery.entity.Delivery;
import com.wipro.delivery.repository.DeliveryRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;

/**
 * Consumes order-created and delivery-status events.
 * When an order is created this listener auto-creates a delivery record
 * and assigns it to a partner.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class DeliveryKafkaListener {

    private final DeliveryRepository repository;
    private final ObjectMapper objectMapper;

    @KafkaListener(topics = KafkaTopics.ORDER_CREATED, groupId = "delivery-service-group")
    @Transactional
    public void onOrderCreated(String payload) {
        try {
            JsonNode node = objectMapper.readTree(payload);
            long orderId = node.path("id").asLong();
            String orderNumber = node.path("orderNumber").asText();

            if (repository.findByOrderNumber(orderNumber).isPresent()) {
                log.info("Delivery already exists for order {}", orderNumber);
                return;
            }

            Delivery delivery = new Delivery();
            delivery.setOrderId(orderId);
            delivery.setOrderNumber(orderNumber);
            delivery.setDeliveryPartnerName("Simulated Partner " + orderId);
            delivery.setDeliveryPartnerPhone("+91-900000" + String.format("%04d", orderId % 10000));
            delivery.setStatus(Delivery.Status.ASSIGNED);
            delivery.setCurrentStage("PICKED_UP");
            delivery.setScheduledFor(Instant.now().plusSeconds(3600));
            delivery.setCreatedAt(Instant.now());
            repository.save(delivery);
            log.info("Created delivery record for order {}", orderNumber);
        } catch (Exception e) {
            log.error("Failed to process order-created for delivery: {}", payload, e);
        }
    }

    @KafkaListener(topics = KafkaTopics.DELIVERY_STATUS, groupId = "delivery-service-group")
    @Transactional
    public void onDeliveryStatusUpdate(String payload) {
        try {
            JsonNode node = objectMapper.readTree(payload);
            String orderNumber = node.path("orderNumber").asText();
            String newStage = node.path("newStage").asText();
            boolean completed = node.path("completed").asBoolean(false);

            Delivery delivery = repository.findByOrderNumber(orderNumber)
                    .orElseThrow(() -> new RuntimeException("No delivery for order " + orderNumber));
            delivery.setCurrentStage(newStage);
            if (completed) {
                delivery.setStatus(Delivery.Status.COMPLETED);
                delivery.setCompletedAt(Instant.now());
            } else {
                delivery.setStatus(Delivery.Status.IN_PROGRESS);
            }
            repository.save(delivery);
            log.info("Delivery {} stage updated to {} (completed={})", orderNumber, newStage, completed);
        } catch (Exception e) {
            log.error("Failed to process delivery status event: {}", payload, e);
        }
    }
}
