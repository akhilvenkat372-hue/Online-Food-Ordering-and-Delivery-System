package com.wipro.product.service;

import com.wipro.common.exception.BusinessException;
import com.wipro.common.exception.ResourceNotFoundException;
import com.wipro.product.dto.ProductDto;
import com.wipro.product.entity.Category;
import com.wipro.product.entity.Product;
import com.wipro.product.repository.CategoryRepository;
import com.wipro.product.repository.ProductRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ProductServiceTest {

    @Mock
    private ProductRepository productRepository;

    @Mock
    private CategoryRepository categoryRepository;

    @InjectMocks
    private ProductService productService;

    @Test
    void create_success() {
        ProductDto dto = new ProductDto("Burger", "A tasty burger", new BigDecimal("9.99"),
                "img.jpg", 4.5, 1L);
        Category category = new Category();
        category.setId(1L);
        category.setName("Mains");
        when(categoryRepository.findById(1L)).thenReturn(Optional.of(category));
        when(productRepository.save(any(Product.class))).thenAnswer(invocation -> {
            Product p = invocation.getArgument(0);
            p.setId(100L);
            return p;
        });

        Product created = productService.create(dto);

        assertNotNull(created);
        assertEquals("Burger", created.getName());
        assertEquals(100L, created.getId());
        verify(productRepository).save(any(Product.class));
    }

    @Test
    void create_unknown_category_throws() {
        ProductDto dto = new ProductDto("Burger", null, new BigDecimal("9.99"), null, 0.0, 99L);
        when(categoryRepository.findById(99L)).thenReturn(Optional.empty());

        BusinessException ex = assertThrows(BusinessException.class,
                () -> productService.create(dto));
        assertTrue(ex.getMessage().contains("Unknown category"));
    }

    @Test
    void findById_not_found_throws() {
        when(productRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class,
                () -> productService.findById(99L));
    }

    @Test
    void update_success() {
        Product existing = new Product();
        existing.setId(1L);
        existing.setName("Old Name");
        when(productRepository.findById(1L)).thenReturn(Optional.of(existing));
        when(categoryRepository.findById(2L)).thenReturn(Optional.of(new Category()));
        when(productRepository.save(any(Product.class))).thenAnswer(inv -> inv.getArgument(0));

        ProductDto dto = new ProductDto("New Name", "Desc", new BigDecimal("12.00"), null, 4.0, 2L);
        Product updated = productService.update(1L, dto);

        assertEquals("New Name", updated.getName());
        verify(productRepository).save(any(Product.class));
    }
}
