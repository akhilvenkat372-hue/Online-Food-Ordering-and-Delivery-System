package com.wipro.notification.kafka;

import com.wipro.common.kafka.KafkaTopics;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.wipro.notification.entity.Notification;
import com.wipro.notification.repository.NotificationRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;

/**
 * Consumes order, payment, and delivery events and persists
 * a user-facing notification for each.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class NotificationKafkaListener {

    private final NotificationRepository repository;
    private final ObjectMapper objectMapper;

    @KafkaListener(topics = KafkaTopics.ORDER_CREATED, groupId = "notification-service-group")
    @Transactional
    public void onOrderCreated(String payload) {
        try {
            JsonNode node = objectMapper.readTree(payload);
            long userId = node.path("userId").asLong();
            String orderNumber = node.path("orderNumber").asText();
            Notification n = build(userId, "ORDER_PLACED",
                    "Your order " + orderNumber + " has been placed successfully.", orderNumber);
            repository.save(n);
            log.info("Notification created: order placed for user {}", userId);
        } catch (Exception e) {
            log.error("Failed to notify for order-created: {}", payload, e);
        }
    }

    @KafkaListener(topics = KafkaTopics.PAYMENT_PROCESSED, groupId = "notification-service-group")
    @Transactional
    public void onPaymentProcessed(String payload) {
        try {
            JsonNode node = objectMapper.readTree(payload);
            long userId = node.path("userId").asLong();
            String status = node.path("status").asText();
            String type = status.equals("SUCCESS") ? "PAYMENT_SUCCESS" : "PAYMENT_FAILED";
            String message = status.equals("SUCCESS")
                    ? "Payment for order " + node.path("orderId").asText() + " was successful."
                    : "Payment for order " + node.path("orderId").asText() + " failed. Please try again.";
            Notification n = build(userId, type, message, String.valueOf(node.path("orderId").asLong()));
            repository.save(n);
            log.info("Notification created: {} for user {}", type, userId);
        } catch (Exception e) {
            log.error("Failed to notify for payment-processed: {}", payload, e);
        }
    }

    @KafkaListener(topics = KafkaTopics.DELIVERY_STATUS, groupId = "notification-service-group")
    @Transactional
    public void onDeliveryStatus(String payload) {
        try {
            JsonNode node = objectMapper.readTree(payload);
            String orderNumber = node.path("orderNumber").asText();
            String newStage = node.path("newStage").asText();
            boolean completed = node.path("completed").asBoolean(false);
            // In a real system we would look up the userId from the order; here we use a placeholder.
            Notification n = build(0L, "DELIVERY_UPDATE",
                    "Order " + orderNumber + " is now: " + newStage + (completed ? " — Delivered!" : "."),
                    orderNumber);
            repository.save(n);
            log.info("Notification created: delivery update for order {}", orderNumber);
        } catch (Exception e) {
            log.error("Failed to notify for delivery-status: {}", payload, e);
        }
    }

    private Notification build(long userId, String type, String message, String referenceId) {
        Notification n = new Notification();
        n.setUserId(userId);
        n.setType(type);
        n.setMessage(message);
        n.setReferenceId(referenceId);
        n.setChannel(Notification.Channel.EMAIL);
        n.setCreatedAt(Instant.now());
        return n;
    }
}
