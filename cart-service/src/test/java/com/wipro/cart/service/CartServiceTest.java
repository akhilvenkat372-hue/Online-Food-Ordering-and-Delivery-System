package com.wipro.cart.service;

import com.wipro.cart.dto.AddToCartRequest;
import com.wipro.cart.entity.CartItem;
import com.wipro.cart.repository.CartItemRepository;
import com.wipro.common.exception.ResourceNotFoundException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CartServiceTest {

    @Mock
    private CartItemRepository cartItemRepository;

    @InjectMocks
    private CartService cartService;

    private AddToCartRequest sampleRequest() {
        return new AddToCartRequest(10L, 2, "Burger", 9.99, "img.jpg");
    }

    @Test
    void addToCart_new_item() {
        when(cartItemRepository.existsByUserIdAndProductId(1L, 10L)).thenReturn(false);
        when(cartItemRepository.save(any(CartItem.class))).thenAnswer(inv -> {
            CartItem item = inv.getArgument(0);
            item.setId(1L);
            return item;
        });

        CartItem result = cartService.addToCart(1L, sampleRequest());
        assertEquals(2, result.getQuantity());
        assertEquals(19.98, result.getTotalPrice(), 0.001);
        verify(cartItemRepository).save(any(CartItem.class));
    }

    @Test
    void addToCart_existing_item_increments() {
        CartItem existing = new CartItem();
        existing.setId(1L);
        existing.setUserId(1L);
        existing.setProductId(10L);
        existing.setPrice(9.99);
        existing.setQuantity(1);
        when(cartItemRepository.existsByUserIdAndProductId(1L, 10L)).thenReturn(true);
        when(cartItemRepository.findByUserIdAndProductId(1L, 10L)).thenReturn(existing);

        CartItem result = cartService.addToCart(1L, sampleRequest());
        assertEquals(3, result.getQuantity());
        assertEquals(29.97, result.getTotalPrice(), 0.001);
    }

    @Test
    void getCart_returns_items() {
        when(cartItemRepository.findByUserId(1L)).thenReturn(List.of());
        List<CartItem> items = cartService.getCart(1L);
        assertTrue(items.isEmpty());
    }

    @Test
    void updateQuantity_item_not_found_throws() {
        when(cartItemRepository.findByUserIdAndProductId(1L, 10L)).thenReturn(null);
        assertThrows(ResourceNotFoundException.class,
                () -> cartService.updateQuantity(1L, 10L, 3));
    }

    @Test
    void clearCart_deletes_all() {
        when(cartItemRepository.deleteByUserId(1L)).thenAnswer(inv -> null);
        cartService.clearCart(1L);
        verify(cartItemRepository).deleteByUserId(1L);
    }

    @Test
    void getCartTotal_sums() {
        CartItem a = new CartItem();
        a.setPrice(10.0);
        a.setQuantity(2);
        a.setTotalPrice(20.0);
        CartItem b = new CartItem();
        b.setPrice(5.0);
        b.setQuantity(1);
        b.setTotalPrice(5.0);
        when(cartItemRepository.findByUserId(1L)).thenReturn(List.of(a, b));

        double total = cartService.getCartTotal(1L);
        assertEquals(25.0, total, 0.001);
    }
}
