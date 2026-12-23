package com.wipro.order.dto;

import com.wipro.order.entity.Order;
import com.wipro.order.entity.OrderItem;

import java.time.Instant;
import java.util.List;

public record OrderResponse(
        Long id,
        String orderNumber,
        Long userId,
        String address,
        String city,
        double totalAmount,
        String status,
        List<OrderItem> items,
        Instant createdAt
) {
    public static OrderResponse from(Order order, List<OrderItem> items) {
        return new OrderResponse(
                order.getId(), order.getOrderNumber(), order.getUserId(),
                order.getAddress(), order.getCity(), order.getTotalAmount(),
                order.getStatus().name(), items, order.getCreatedAt());
    }
}
