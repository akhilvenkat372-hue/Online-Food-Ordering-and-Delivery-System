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
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class OrderServiceTest {

    @Mock
    private OrderRepository orderRepository;

    @Mock
    private OrderItemRepository orderItemRepository;

    @Mock
    private OrderReviewRepository reviewRepository;

    @Mock
    private OrderKafkaProducer kafkaProducer;

    @InjectMocks
    private OrderService orderService;

    @Test
    void placeOrder_success() {
        OrderRequest request = new OrderRequest(
                1L, "123 Main St", "Mumbai",
                List.of(
                        new OrderRequest.OrderItemRequest(10L, "Burger", 9.99, 2),
                        new OrderRequest.OrderItemRequest(11L, "Fries", 4.50, 1)
                ));

        when(orderItemRepository.save(any(OrderItem.class)))
                .thenAnswer(inv -> inv.getArgument(0));
        when(orderRepository.save(any(Order.class)))
                .thenAnswer(inv -> {
                    Order o = inv.getArgument(0);
                    o.setId(1L);
                    return o;
                });
        when(orderItemRepository.findByOrder(any(Order.class))).thenReturn(List.of());

        OrderResponse response = orderService.placeOrder(request);

        assertNotNull(response);
        assertEquals(1L, response.id());
        assertEquals(1L, response.userId());
        assertTrue(response.orderNumber().startsWith("ORD-"));
        assertEquals(29.48, response.totalAmount(), 0.01);
        verify(orderRepository).save(any(Order.class));
        verify(kafkaProducer).publishOrderCreated(any());
        verify(kafkaProducer).publishInventoryReservation(eq(1L), anyList());
    }

    @Test
    void placeOrder_empty_items_throws() {
        OrderRequest request = new OrderRequest(1L, "addr", "city", List.of());
        assertThrows(BusinessException.class, () -> orderService.placeOrder(request));
    }

    @Test
    void getOrder_not_found_throws() {
        when(orderRepository.findById(99L)).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class,
                () -> orderService.getOrder(99L));
    }

    @Test
    void updateStatus_to_cancelled_releases_inventory() {
        Order order = new Order();
        order.setId(1L);
        order.setOrderNumber("ORD-123");
        order.setStatus(Order.Status.PLACED);
        when(orderRepository.findById(1L)).thenReturn(Optional.of(order));
        when(orderItemRepository.findByOrder(any(Order.class))).thenReturn(List.of());
        when(orderRepository.save(any(Order.class))).thenAnswer(inv -> inv.getArgument(0));

        OrderResponse response = orderService.updateStatus(1L, Order.Status.CANCELLED);
        assertEquals("CANCELLED", response.status());
        verify(kafkaProducer).publishInventoryRelease(eq(1L), anyList());
        verify(kafkaProducer).publishOrderTrackingUpdate(any());
    }

    @Test
    void updateStatus_from_cancelled_throws() {
        Order order = new Order();
        order.setId(1L);
        order.setOrderNumber("ORD-123");
        order.setStatus(Order.Status.CANCELLED);
        when(orderRepository.findById(1L)).thenReturn(Optional.of(order));

        assertThrows(BusinessException.class,
                () -> orderService.updateStatus(1L, Order.Status.CONFIRMED));
    }

    @Test
    void addReview_invalid_rating_throws() {
        assertThrows(BusinessException.class,
                () -> orderService.addReview(1L, 10L, 6, "bad", 1L));
    }

    @Test
    void addReview_success() {
        when(reviewRepository.save(any(OrderReview.class)))
                .thenAnswer(inv -> inv.getArgument(0));
        OrderReview review = orderService.addReview(1L, 10L, 5, "Great food", 1L);
        assertNotNull(review);
        assertEquals(5, review.getRating());
        assertEquals(10L, review.getProductId());
    }
}
