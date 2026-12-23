package com.wipro.inventory.service;

import com.wipro.common.exception.ResourceNotFoundException;
import com.wipro.inventory.entity.StockItem;
import com.wipro.inventory.repository.StockItemRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class InventoryServiceTest {

    @Mock
    private StockItemRepository repository;

    @InjectMocks
    private InventoryService inventoryService;

    @Test
    void upsertStock_new_item() {
        when(repository.findByProductId(1L)).thenReturn(Optional.empty());
        when(repository.save(any(StockItem.class))).thenAnswer(inv -> inv.getArgument(0));

        StockItem result = inventoryService.upsertStock(1L, "Burger", 50);
        assertEquals(1L, result.getProductId());
        assertEquals("Burger", result.getProductName());
        assertEquals(50, result.getQuantity());
        verify(repository).save(any(StockItem.class));
    }

    @Test
    void getStockForProduct_not_found_throws() {
        when(repository.findByProductId(99L)).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class,
                () -> inventoryService.getStockForProduct(99L));
    }

    @Test
    void getAvailableQuantity_correct() {
        StockItem item = new StockItem();
        item.setProductId(1L);
        item.setQuantity(100);
        item.setReservedQuantity(30);
        when(repository.findByProductId(1L)).thenReturn(Optional.of(item));

        int available = inventoryService.getAvailableQuantity(1L);
        assertEquals(70, available);
    }

    @Test
    void reserveStock_sufficient_stock() {
        StockItem item = new StockItem();
        item.setProductId(1L);
        item.setQuantity(100);
        item.setReservedQuantity(0);
        when(repository.findByProductId(1L)).thenReturn(Optional.of(item));
        when(repository.save(any(StockItem.class))).thenAnswer(inv -> inv.getArgument(0));

        boolean result = inventoryService.reserveStock(1L, 10);
        assertTrue(result);
        verify(repository).save(any(StockItem.class));
    }

    @Test
    void reserveStock_insufficient_stock() {
        StockItem item = new StockItem();
        item.setProductId(1L);
        item.setQuantity(5);
        item.setReservedQuantity(0);
        when(repository.findByProductId(1L)).thenReturn(Optional.of(item));

        boolean result = inventoryService.reserveStock(1L, 10);
        assertFalse(result);
        verify(repository, never()).save(any(StockItem.class));
    }

    @Test
    void releaseReservation_reduces_reserved() {
        StockItem item = new StockItem();
        item.setProductId(1L);
        item.setQuantity(100);
        item.setReservedQuantity(50);
        when(repository.findByProductId(1L)).thenReturn(Optional.of(item));
        when(repository.save(any(StockItem.class))).thenAnswer(inv -> inv.getArgument(0));

        inventoryService.releaseReservation(1L, 20);
        verify(repository).save(argThat((StockItem s) -> s.getReservedQuantity() == 30));
    }
}
