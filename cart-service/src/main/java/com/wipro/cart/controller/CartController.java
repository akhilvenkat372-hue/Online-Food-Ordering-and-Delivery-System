package com.wipro.cart.controller;

import com.wipro.cart.dto.AddToCartRequest;
import com.wipro.cart.entity.CartItem;
import com.wipro.cart.service.CartService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@Tag(name = "Cart", description = "Shopping cart operations")
@RestController
@RequestMapping("/carts/{userId}")
@RequiredArgsConstructor
public class CartController {

    private final CartService cartService;

    @Operation(summary = "Add product to cart (or increment quantity if already present)")
    @PostMapping
    public ResponseEntity<CartItem> add(@PathVariable Long userId, @Valid @RequestBody AddToCartRequest request) {
        return ResponseEntity.ok(cartService.addToCart(userId, request));
    }

    @Operation(summary = "View cart for user")
    @GetMapping
    public ResponseEntity<List<CartItem>> view(@PathVariable Long userId) {
        return ResponseEntity.ok(cartService.getCart(userId));
    }

    @Operation(summary = "Update quantity of a cart item")
    @PatchMapping("/{productId}")
    public ResponseEntity<CartItem> updateQuantity(
            @PathVariable Long userId,
            @PathVariable Long productId,
            @RequestBody Map<String, Integer> body) {
        int qty = body.getOrDefault("quantity", 1);
        return ResponseEntity.ok(cartService.updateQuantity(userId, productId, qty));
    }

    @Operation(summary = "Remove a product from cart")
    @DeleteMapping("/{productId}")
    public ResponseEntity<Void> remove(@PathVariable Long userId, @PathVariable Long productId) {
        cartService.removeItem(userId, productId);
        return ResponseEntity.noContent().build();
    }

    @Operation(summary = "Clear entire cart")
    @DeleteMapping
    public ResponseEntity<Void> clear(@PathVariable Long userId) {
        cartService.clearCart(userId);
        return ResponseEntity.noContent().build();
    }

    @Operation(summary = "Get cart total amount")
    @GetMapping("/total")
    public ResponseEntity<Map<String, Double>> total(@PathVariable Long userId) {
        return ResponseEntity.ok(Map.of("total", cartService.getCartTotal(userId)));
    }
}
