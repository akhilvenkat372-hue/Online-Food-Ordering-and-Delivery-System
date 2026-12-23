package com.wipro.inventory.kafka;

import com.wipro.common.kafka.KafkaTopics;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.wipro.inventory.repository.StockItemRepository;
import com.wipro.inventory.entity.StockItem;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Consumes inventory-reservation and inventory-released events
 * published by the order-service.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class InventoryKafkaListener {

    private final StockItemRepository repository;
    private final ObjectMapper objectMapper;

    @KafkaListener(
            topics = KafkaTopics.INVENTORY_RESERVATION,
            groupId = "inventory-service-group")
    @Transactional
    public void onReservation(String payload) {
        try {
            JsonNode node = objectMapper.readTree(payload);
            int orderId = node.path("orderId").asInt();
            var items = objectMapper.convertValue(node.path("items"),
                    objectMapper.getTypeFactory().constructCollectionType(List.class, JsonNode.class));

            for (JsonNode item : items) {
                long productId = item.path("productId").asLong();
                int qty = item.path("quantity").asInt();
                StockItem stock = repository.findByProductId(productId)
                        .orElseThrow(() -> new RuntimeException("No stock record for product " + productId));
                int available = stock.getQuantity() - stock.getReservedQuantity();
                if (available < qty) {
                    log.warn("Insufficient stock for product {}: need {}, available {}",
                            productId, qty, available);
                    continue;
                }
                stock.setReservedQuantity(stock.getReservedQuantity() + qty);
                repository.save(stock);
                log.info("Reserved {} of product {} for order {}", qty, productId, orderId);
            }
        } catch (Exception e) {
            log.error("Failed to process inventory reservation event: {}", payload, e);
        }
    }

    @KafkaListener(
            topics = KafkaTopics.INVENTORY_RELEASED,
            groupId = "inventory-service-group")
    @Transactional
    public void onRelease(String payload) {
        try {
            JsonNode node = objectMapper.readTree(payload);
            int orderId = node.path("orderId").asInt();
            var items = objectMapper.convertValue(node.path("items"),
                    objectMapper.getTypeFactory().constructCollectionType(List.class, JsonNode.class));

            for (JsonNode item : items) {
                long productId = item.path("productId").asLong();
                int qty = item.path("quantity").asInt();
                StockItem stock = repository.findByProductId(productId).orElse(null);
                if (stock == null) continue;
                int current = stock.getReservedQuantity();
                stock.setReservedQuantity(Math.max(0, current - qty));
                repository.save(stock);
                log.info("Released {} of product {} for order {}", qty, productId, orderId);
            }
        } catch (Exception e) {
            log.error("Failed to process inventory release event: {}", payload, e);
        }
    }
}
