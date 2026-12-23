package com.wipro.delivery.controller;

import com.wipro.delivery.entity.Delivery;
import com.wipro.delivery.service.DeliveryService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@Tag(name = "Delivery", description = "Delivery tracking and partner assignment")
@RestController
@RequestMapping("/deliveries")
@RequiredArgsConstructor
public class DeliveryController {

    private final DeliveryService deliveryService;

    @Operation(summary = "Manually assign a delivery partner (admin)")
    @PostMapping
    public ResponseEntity<Delivery> assign(@RequestBody Map<String, Object> body) {
        long orderId = Long.parseLong(body.get("orderId").toString());
        String orderNumber = body.get("orderNumber").toString();
        String partnerName = body.get("partnerName") != null ? body.get("partnerName").toString() : "Default Partner";
        String partnerPhone = body.get("partnerPhone") != null ? body.get("partnerPhone").toString() : "";
        return ResponseEntity.status(201).body(
                deliveryService.assignDelivery(orderId, orderNumber, partnerName, partnerPhone));
    }

    @Operation(summary = "Update delivery stage (delivery partner)")
    @PatchMapping("/{orderNumber}/stage")
    public ResponseEntity<Delivery> updateStage(
            @PathVariable String orderNumber,
            @RequestParam String stage,
            @RequestParam(defaultValue = "false") boolean completed) {
        return ResponseEntity.ok(deliveryService.updateStage(orderNumber, stage, completed));
    }

    @Operation(summary = "Mark delivery as delivered")
    @PatchMapping("/{orderNumber}/complete")
    public ResponseEntity<Delivery> complete(@PathVariable String orderNumber) {
        return ResponseEntity.ok(deliveryService.markCompleted(orderNumber));
    }

    @Operation(summary = "Get delivery by order number")
    @GetMapping("/{orderNumber}")
    public ResponseEntity<Delivery> getByOrderNumber(@PathVariable String orderNumber) {
        return ResponseEntity.ok(deliveryService.getForOrder(orderNumber));
    }

    @Operation(summary = "Get all deliveries for an order id")
    @GetMapping("/order/{orderId}")
    public ResponseEntity<List<Delivery>> getForOrder(@PathVariable Long orderId) {
        return ResponseEntity.ok(deliveryService.getForOrderId(orderId));
    }

    @Operation(summary = "List all deliveries")
    @GetMapping
    public ResponseEntity<List<Delivery>> listAll() {
        return ResponseEntity.ok(deliveryService.getAll());
    }
}
