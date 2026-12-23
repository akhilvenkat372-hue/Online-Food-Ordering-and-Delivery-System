package com.wipro.order.service;

import com.wipro.common.exception.BusinessException;
import com.wipro.common.exception.ResourceNotFoundException;
import com.wipro.order.dto.OrderRequest;
import com.wipro.order.dto.OrderResponse;
import com.wipro.order.entity.Order;
import com.wipro.order.entity.OrderItem;
import com.wipro.order.entity.OrderReview;
import com.wipro.order.kafka.OrderKafkaProducer;
import com.wipro.order.repository.OrderItemRepository;
import com.wipro.order.repository.OrderRepository;
import com.wipro.order.repository.OrderReviewRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.*;
import java.util.concurrent.atomic.AtomicLong;

@Slf4j
@Service
@RequiredArgsConstructor
public class OrderService {

    private final OrderRepository orderRepository;
    private final OrderItemRepository orderItemRepository;
    private final OrderReviewRepository reviewRepository;
    private final OrderKafkaProducer kafkaProducer;

    private static final AtomicLong SEQ = new AtomicLong(System.currentTimeMillis());

    @Transactional
    public OrderResponse placeOrder(OrderRequest request) {
        if (request.items() == null || request.items().isEmpty()) {
            throw new BusinessException("Order must contain at least one item");
        }

        Order order = new Order();
        order.setOrderNumber("ORD-" + SEQ.incrementAndGet());
        order.setUserId(request.userId());
        order.setAddress(request.address());
        order.setCity(request.city());
        order.setStatus(Order.Status.PLACED);
        order.setCreatedAt(Instant.now());
        order.setUpdatedAt(Instant.now());

        List<Map<String, Object>> reservationItems = new ArrayList<>();
        double total = 0;
        for (OrderRequest.OrderItemRequest item : request.items()) {
            OrderItem oi = new OrderItem();
            oi.setProductId(item.productId());
            oi.setProductName(item.productName());
            oi.setUnitPrice(item.unitPrice());
            oi.setQuantity(item.quantity());
            oi.setTotalPrice(item.unitPrice() * item.quantity());
            oi.setOrder(order);
            orderItemRepository.save(oi);
            total += oi.getTotalPrice();

            reservationItems.add(Map.of(
                    "productId", item.productId(),
                    "quantity", item.quantity()));
        }
        order.setTotalAmount(total);
        orderRepository.save(order);

        log.info("Order placed: {} by user {}", order.getOrderNumber(), request.userId());

        // Publish events to Kafka (asynchronous)
        kafkaProducer.publishOrderCreated(order);
        kafkaProducer.publishInventoryReservation(order.getId(), reservationItems);

        return buildResponse(order);
    }

    @Transactional(readOnly = true)
    public OrderResponse getOrder(Long orderId) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found: " + orderId));
        return buildResponse(order);
    }

    @Transactional(readOnly = true)
    public List<OrderResponse> getUserOrders(Long userId) {
        return orderRepository.findByUserId(userId).stream()
                .map(this::buildResponse)
                .toList();
    }

    @Transactional
    public OrderResponse updateStatus(Long orderId, Order.Status newStatus) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found: " + orderId));

        if (order.getStatus() == Order.Status.CANCELLED && newStatus != Order.Status.CANCELLED) {
            throw new BusinessException("Cannot change status of a cancelled order");
        }

        // If cancelling, release inventory reservations
        if (newStatus == Order.Status.CANCELLED && order.getStatus() != Order.Status.CANCELLED) {
            List<OrderItem> items = orderItemRepository.findByOrder(order);
            List<Map<String, Object>> releaseItems = items.stream()
                    .map(i -> Map.<String, Object>of(
                            "productId", i.getProductId(),
                            "quantity", i.getQuantity()))
                    .toList();
            kafkaProducer.publishInventoryRelease(orderId, releaseItems);
            log.info("Inventory released for cancelled order {}", orderId);
        }

        order.setStatus(newStatus);
        order.setUpdatedAt(Instant.now());
        orderRepository.save(order);
        log.info("Order {} status changed to {}", orderId, newStatus);
        kafkaProducer.publishOrderTrackingUpdate(Map.of(
                "orderId", orderId,
                "orderNumber", order.getOrderNumber(),
                "newStatus", newStatus.name(),
                "timestamp", Instant.now().toString()));
        return buildResponse(order);
    }

    @Transactional
    public OrderReview addReview(Long orderId, Long productId, int rating, String comment, Long userId) {
        if (rating < 1 || rating > 5) {
            throw new BusinessException("Rating must be between 1 and 5");
        }
        OrderReview review = new OrderReview();
        review.setOrderId(orderId);
        review.setProductId(productId);
        review.setRating(rating);
        review.setComment(comment);
        review.setUserId(userId);
        review.setCreatedAt(Instant.now());
        log.info("Review added for order {} product {} by user {}", orderId, productId, userId);
        return reviewRepository.save(review);
    }

    @Transactional(readOnly = true)
    public List<OrderReview> getProductReviews(Long productId) {
        return reviewRepository.findByProductId(productId);
    }

    private OrderResponse buildResponse(Order order) {
        List<OrderItem> items = orderItemRepository.findByOrder(order);
        return OrderResponse.from(order, items);
    }
}
