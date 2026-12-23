package com.wipro.order.controller;

import com.wipro.order.dto.OrderRequest;
import com.wipro.order.dto.OrderResponse;
import com.wipro.order.entity.Order;
import com.wipro.order.entity.OrderReview;
import com.wipro.order.service.OrderService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@Tag(name = "Orders", description = "Order placement, tracking, and reviews")
@RestController
@RequestMapping("/orders")
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;

    @Operation(summary = "Place a new order")
    @PostMapping
    public ResponseEntity<OrderResponse> placeOrder(@Valid @RequestBody OrderRequest request) {
        return ResponseEntity.status(201).body(orderService.placeOrder(request));
    }

    @Operation(summary = "Get order by id")
    @GetMapping("/{id}")
    public ResponseEntity<OrderResponse> getOrder(@PathVariable Long id) {
        return ResponseEntity.ok(orderService.getOrder(id));
    }

    @Operation(summary = "Get all orders for a user")
    @GetMapping("/user/{userId}")
    public ResponseEntity<List<OrderResponse>> getUserOrders(@PathVariable Long userId) {
        return ResponseEntity.ok(orderService.getUserOrders(userId));
    }

    @Operation(summary = "Update order status (admin / delivery partner)")
    @PatchMapping("/{id}/status")
    public ResponseEntity<OrderResponse> updateStatus(
            @PathVariable Long id,
            @RequestParam String status) {
        Order.Status newStatus = Order.Status.valueOf(status.toUpperCase());
        return ResponseEntity.ok(orderService.updateStatus(id, newStatus));
    }

    @Operation(summary = "Add a product review to an order")
    @PostMapping("/{orderId}/review")
    public ResponseEntity<OrderReview> addReview(
            @PathVariable Long orderId,
            @Valid @RequestBody ReviewRequest reviewRequest) {
        OrderReview review = orderService.addReview(
                orderId,
                reviewRequest.productId(),
                reviewRequest.rating(),
                reviewRequest.comment(),
                reviewRequest.userId());
        return ResponseEntity.status(201).body(review);
    }

    @Operation(summary = "Get reviews for a product")
    @GetMapping("/review/product/{productId}")
    public ResponseEntity<List<OrderReview>> getProductReviews(@PathVariable Long productId) {
        return ResponseEntity.ok(orderService.getProductReviews(productId));
    }

    public record ReviewRequest(
            Long productId,
            int rating,
            String comment,
            Long userId
    ) {
    }
}
