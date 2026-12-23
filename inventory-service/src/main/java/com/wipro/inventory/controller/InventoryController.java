package com.wipro.inventory.controller;

import com.wipro.inventory.entity.StockItem;
import com.wipro.inventory.service.InventoryService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@Tag(name = "Inventory", description = "Stock management")
@RestController
@RequestMapping("/inventory")
@RequiredArgsConstructor
public class InventoryController {

    private final InventoryService inventoryService;

    @Operation(summary = "Upsert stock for a product (admin)")
    @PostMapping
    public ResponseEntity<StockItem> upsertStock(@RequestBody Map<String, Object> body) {
        Long productId = Long.valueOf(body.get("productId").toString());
        String name = (String) body.get("productName");
        int qty = Integer.parseInt(body.get("quantity").toString());
        return ResponseEntity.ok(inventoryService.upsertStock(productId, name, qty));
    }

    @Operation(summary = "List all stock items")
    @GetMapping
    public ResponseEntity<List<StockItem>> listAll() {
        return ResponseEntity.ok(inventoryService.getAllStock());
    }

    @Operation(summary = "Get stock for a product")
    @GetMapping("/product/{productId}")
    public ResponseEntity<StockItem> getForProduct(@PathVariable Long productId) {
        return ResponseEntity.ok(inventoryService.getStockForProduct(productId));
    }

    @Operation(summary = "Get available (unreserved) quantity for a product")
    @GetMapping("/product/{productId}/available")
    public ResponseEntity<Map<String, Integer>> available(@PathVariable Long productId) {
        int qty = inventoryService.getAvailableQuantity(productId);
        return ResponseEntity.ok(Map.of("productId", productId.intValue(), "available", qty));
    }

    @Operation(summary = "Reserve stock for an order")
    @PostMapping("/product/{productId}/reserve")
    public ResponseEntity<Map<String, Object>> reserve(
            @PathVariable Long productId,
            @RequestParam int quantity) {
        boolean ok = inventoryService.reserveStock(productId, quantity);
        return ok
                ? ResponseEntity.ok(Map.of("success", true, "reserved", quantity))
                : ResponseEntity.badRequest().body(Map.of("success", false, "message", "Insufficient stock"));
    }

    @Operation(summary = "Release a reservation")
    @PostMapping("/product/{productId}/release")
    public ResponseEntity<Void> release(@PathVariable Long productId, @RequestParam int quantity) {
        inventoryService.releaseReservation(productId, quantity);
        return ResponseEntity.noContent().build();
    }
}
