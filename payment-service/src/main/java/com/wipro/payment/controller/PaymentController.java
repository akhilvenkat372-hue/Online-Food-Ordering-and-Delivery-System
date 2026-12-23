package com.wipro.payment.controller;

import com.wipro.payment.dto.PaymentRequest;
import com.wipro.payment.entity.Payment;
import com.wipro.payment.service.PaymentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@Tag(name = "Payments", description = "Payment processing and refunds")
@RestController
@RequestMapping("/payments")
@RequiredArgsConstructor
public class PaymentController {

    private final PaymentService paymentService;

    @Operation(summary = "Process a payment for an order")
    @PostMapping
    public ResponseEntity<Payment> processPayment(@Valid @RequestBody PaymentRequest request) {
        return ResponseEntity.status(201).body(paymentService.processPayment(request));
    }

    @Operation(summary = "Get payments for an order")
    @GetMapping("/order/{orderId}")
    public ResponseEntity<List<Payment>> getForOrder(@PathVariable Long orderId) {
        return ResponseEntity.ok(paymentService.getPaymentsForOrder(orderId));
    }

    @Operation(summary = "Get payment history for a user")
    @GetMapping("/user/{userId}")
    public ResponseEntity<List<Payment>> getForUser(@PathVariable Long userId) {
        return ResponseEntity.ok(paymentService.getPaymentsForUser(userId));
    }

    @Operation(summary = "Refund a payment (admin)")
    @PostMapping("/order/{orderId}/refund")
    public ResponseEntity<Payment> refund(
            @PathVariable Long orderId,
            @RequestParam(defaultValue = "customer_requested") String reason) {
        return ResponseEntity.ok(paymentService.refund(orderId, reason));
    }
}
