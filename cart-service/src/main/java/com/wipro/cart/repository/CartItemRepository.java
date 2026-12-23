package com.wipro.cart.repository;

import com.wipro.cart.entity.CartItem;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CartItemRepository extends JpaRepository<CartItem, Long> {
    List<CartItem> findByUserId(Long userId);
    void deleteByUserId(Long userId);
    boolean existsByUserIdAndProductId(Long userId, Long productId);
    CartItem findByUserIdAndProductId(Long userId, Long productId);
}
