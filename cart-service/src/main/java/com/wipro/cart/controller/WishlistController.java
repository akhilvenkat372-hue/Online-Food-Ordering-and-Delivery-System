package com.wipro.cart.controller;

import com.wipro.cart.dto.AddToCartRequest;
import com.wipro.cart.entity.WishlistItem;
import com.wipro.cart.service.WishlistService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "Wishlist", description = "Wishlist operations")
@RestController
@RequestMapping("/wishlists/{userId}")
@RequiredArgsConstructor
public class WishlistController {

    private final WishlistService wishlistService;

    @Operation(summary = "Add product to wishlist")
    @PostMapping
    public ResponseEntity<WishlistItem> add(@PathVariable Long userId, @Valid @RequestBody AddToCartRequest request) {
        return ResponseEntity.status(201).body(wishlistService.addToWishlist(userId, request));
    }

    @Operation(summary = "View wishlist for user")
    @GetMapping
    public ResponseEntity<List<WishlistItem>> view(@PathVariable Long userId) {
        return ResponseEntity.ok(wishlistService.getWishlist(userId));
    }

    @Operation(summary = "Remove product from wishlist")
    @DeleteMapping("/{productId}")
    public ResponseEntity<Void> remove(@PathVariable Long userId, @PathVariable Long productId) {
        wishlistService.removeFromWishlist(userId, productId);
        return ResponseEntity.noContent().build();
    }
}
