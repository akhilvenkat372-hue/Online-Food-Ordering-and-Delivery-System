package com.wipro.cart.service;

import com.wipro.cart.dto.AddToCartRequest;
import com.wipro.cart.entity.CartItem;
import com.wipro.cart.repository.CartItemRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class CartService {

    private final CartItemRepository cartItemRepository;

    @Transactional
    public CartItem addToCart(Long userId, AddToCartRequest request) {
        if (cartItemRepository.existsByUserIdAndProductId(userId, request.productId())) {
            CartItem existing = cartItemRepository.findByUserIdAndProductId(userId, request.productId());
            existing.setQuantity(existing.getQuantity() + request.quantity());
            existing.setTotalPrice(existing.getPrice() * existing.getQuantity());
            log.info("Increased quantity for product {} in cart of user {}", request.productId(), userId);
            return existing;
        }
        CartItem item = new CartItem();
        item.setUserId(userId);
        item.setProductId(request.productId());
        item.setProductName(request.productName());
        item.setPrice(request.price() != null ? request.price() : 0);
        item.setQuantity(request.quantity());
        item.setImageUrl(request.imageUrl());
        item.setTotalPrice(item.getPrice() * request.quantity());
        log.info("Added product {} to cart of user {}", request.productId(), userId);
        return cartItemRepository.save(item);
    }

    @Transactional(readOnly = true)
    public List<CartItem> getCart(Long userId) {
        return cartItemRepository.findByUserId(userId);
    }

    @Transactional
    public CartItem updateQuantity(Long userId, Long productId, int quantity) {
        CartItem item = cartItemRepository.findByUserIdAndProductId(userId, productId);
        if (item == null) {
            throw new com.wipro.common.exception.ResourceNotFoundException("Cart item not found");
        }
        item.setQuantity(quantity);
        item.setTotalPrice(item.getPrice() * quantity);
        return cartItemRepository.save(item);
    }

    @Transactional
    public void removeItem(Long userId, Long productId) {
        CartItem item = cartItemRepository.findByUserIdAndProductId(userId, productId);
        if (item != null) {
            cartItemRepository.delete(item);
            log.info("Removed product {} from cart of user {}", productId, userId);
        }
    }

    @Transactional
    public void clearCart(Long userId) {
        cartItemRepository.deleteByUserId(userId);
        log.info("Cleared cart for user {}", userId);
    }

    @Transactional(readOnly = true)
    public double getCartTotal(Long userId) {
        return cartItemRepository.findByUserId(userId).stream()
                .mapToDouble(CartItem::getTotalPrice)
                .sum();
    }
}
