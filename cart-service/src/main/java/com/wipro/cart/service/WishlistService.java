package com.wipro.cart.service;

import com.wipro.cart.dto.AddToCartRequest;
import com.wipro.cart.entity.WishlistItem;
import com.wipro.cart.repository.WishlistRepository;
import com.wipro.common.exception.BusinessException;
import com.wipro.common.exception.ResourceNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class WishlistService {

    private final WishlistRepository repository;

    @Transactional
    public WishlistItem addToWishlist(Long userId, AddToCartRequest request) {
        if (repository.existsByUserIdAndProductId(userId, request.productId())) {
            throw new BusinessException("Product already in wishlist");
        }
        WishlistItem item = new WishlistItem();
        item.setUserId(userId);
        item.setProductId(request.productId());
        item.setProductName(request.productName());
        item.setPrice(request.price() != null ? request.price() : 0);
        item.setImageUrl(request.imageUrl());
        item.setAddedAt(Instant.now());
        log.info("Added product {} to wishlist of user {}", request.productId(), userId);
        return repository.save(item);
    }

    @Transactional(readOnly = true)
    public List<WishlistItem> getWishlist(Long userId) {
        return repository.findByUserId(userId);
    }

    @Transactional
    public void removeFromWishlist(Long userId, Long productId) {
        WishlistItem item = repository.findByUserIdAndProductId(userId, productId)
                .orElseThrow(() -> new ResourceNotFoundException("Wishlist item not found"));
        repository.delete(item);
    }
}
