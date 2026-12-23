package com.wipro.order.kafka;

import com.wipro.common.kafka.KafkaTopics;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;

/**
 * Publishes domain events to Kafka:
 *  - ORDER_CREATED        → consumed by delivery-service & notification-service
 *  - ORDER_TRACKING_UPDATE→ consumed by notification-service
 *  - INVENTORY_RESERVATION→ consumed by inventory-service
 *  - INVENTORY_RELEASED   → consumed by inventory-service (on cancellation)
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class OrderKafkaProducer {

    private final KafkaTemplate<String, String> kafkaTemplate;
    private final ObjectMapper objectMapper;

    public void publishOrderCreated(Object orderEvent) {
        try {
            String payload = objectMapper.writeValueAsString(orderEvent);
            kafkaTemplate.send(KafkaTopics.ORDER_CREATED, payload);
            log.info("Published ORDER_CREATED: {}", payload);
        } catch (Exception e) {
            log.error("Failed to publish ORDER_CREATED", e);
        }
    }

    public void publishOrderTrackingUpdate(Object trackingEvent) {
        try {
            String payload = objectMapper.writeValueAsString(trackingEvent);
            kafkaTemplate.send(KafkaTopics.ORDER_TRACKING_UPDATE, payload);
            log.info("Published ORDER_TRACKING_UPDATE: {}", payload);
        } catch (Exception e) {
            log.error("Failed to publish ORDER_TRACKING_UPDATE", e);
        }
    }

    public void publishInventoryReservation(long orderId, List<Map<String, Object>> items) {
        try {
            Map<String, Object> event = Map.of(
                    "orderId", orderId,
                    "items", items);
            String payload = objectMapper.writeValueAsString(event);
            kafkaTemplate.send(KafkaTopics.INVENTORY_RESERVATION, payload);
            log.info("Published INVENTORY_RESERVATION for order {}: {}", orderId, payload);
        } catch (Exception e) {
            log.error("Failed to publish INVENTORY_RESERVATION", e);
        }
    }

    public void publishInventoryRelease(long orderId, List<Map<String, Object>> items) {
        try {
            Map<String, Object> event = Map.of(
                    "orderId", orderId,
                    "items", items);
            String payload = objectMapper.writeValueAsString(event);
            kafkaTemplate.send(KafkaTopics.INVENTORY_RELEASED, payload);
            log.info("Published INVENTORY_RELEASED for order {}: {}", orderId, payload);
        } catch (Exception e) {
            log.error("Failed to publish INVENTORY_RELEASED", e);
        }
    }
}
