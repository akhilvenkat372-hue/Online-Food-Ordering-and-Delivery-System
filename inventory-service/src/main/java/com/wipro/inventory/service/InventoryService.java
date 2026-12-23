package com.wipro.inventory.service;

import com.wipro.common.exception.BusinessException;
import com.wipro.common.exception.ResourceNotFoundException;
import com.wipro.inventory.entity.StockItem;
import com.wipro.inventory.repository.StockItemRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class InventoryService {

    private final StockItemRepository repository;

    @Transactional
    public StockItem upsertStock(Long productId, String productName, int quantity) {
        StockItem item = repository.findByProductId(productId).orElseGet(StockItem::new);
        item.setProductId(productId);
        if (productName != null) item.setProductName(productName);
        item.setQuantity(quantity);
        if (item.getReservedQuantity() == 0) item.setReservedQuantity(0);
        return repository.save(item);
    }

    @Transactional(readOnly = true)
    public List<StockItem> getAllStock() {
        return repository.findAll();
    }

    @Transactional(readOnly = true)
    public StockItem getStockForProduct(Long productId) {
        return repository.findByProductId(productId)
                .orElseThrow(() -> new ResourceNotFoundException("No stock record for product " + productId));
    }

    @Transactional
    public int getAvailableQuantity(Long productId) {
        StockItem item = getStockForProduct(productId);
        int available = item.getQuantity() - item.getReservedQuantity();
        if (available < 0) {
            throw new BusinessException("Available quantity cannot be negative for product " + productId);
        }
        return available;
    }

    @Transactional
    public boolean reserveStock(Long productId, int quantity) {
        StockItem item = getStockForProduct(productId);
        int available = item.getQuantity() - item.getReservedQuantity();
        if (available < quantity) {
            log.warn("Cannot reserve {} of product {} : only {} available", quantity, productId, available);
            return false;
        }
        item.setReservedQuantity(item.getReservedQuantity() + quantity);
        repository.save(item);
        log.info("Reserved {} of product {}", quantity, productId);
        return true;
    }

    @Transactional
    public void releaseReservation(Long productId, int quantity) {
        StockItem item = getStockForProduct(productId);
        int current = item.getReservedQuantity();
        item.setReservedQuantity(Math.max(0, current - quantity));
        repository.save(item);
        log.info("Released reservation of {} for product {} (reserved now {})",
                quantity, productId, item.getReservedQuantity());
    }
}
