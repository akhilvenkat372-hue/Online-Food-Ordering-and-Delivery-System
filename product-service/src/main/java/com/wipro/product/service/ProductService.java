package com.wipro.product.service;

import com.wipro.common.exception.BusinessException;
import com.wipro.common.exception.ResourceNotFoundException;
import com.wipro.product.dto.CategoryDto;
import com.wipro.product.dto.ProductDto;
import com.wipro.product.entity.Category;
import com.wipro.product.entity.Product;
import com.wipro.product.repository.CategoryRepository;
import com.wipro.product.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ProductService {

    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;

    // --- Product ---

    @Transactional
    public Product create(ProductDto dto) {
        Category category = categoryRepository.findById(dto.categoryId())
                .orElseThrow(() -> new BusinessException("Unknown category id " + dto.categoryId()));
        Product p = new Product();
        p.setName(dto.name());
        p.setDescription(dto.description());
        p.setPrice(dto.price());
        p.setImageUrl(dto.imageUrl());
        p.setRating(dto.rating() != null ? dto.rating() : 0.0);
        p.setCategory(category);
        p.setCreatedAt(Instant.now());
        p.setUpdatedAt(Instant.now());
        return productRepository.save(p);
    }

    @Transactional(readOnly = true)
    public Product findById(Long id) {
        return productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found: " + id));
    }

    @Transactional(readOnly = true)
    public Page<Product> search(Long categoryId, String name, BigDecimal minPrice,
                                BigDecimal maxPrice, Pageable pageable) {
        return productRepository.search(categoryId, name, minPrice, maxPrice, pageable);
    }

    @Transactional(readOnly = true)
    public List<Product> listAll(Pageable pageable) {
        return productRepository.findAll(pageable).getContent();
    }

    @Transactional
    public Product update(Long id, ProductDto dto) {
        Product p = findById(id);
        Category category = categoryRepository.findById(dto.categoryId())
                .orElseThrow(() -> new BusinessException("Unknown category id " + dto.categoryId()));
        p.setName(dto.name());
        p.setDescription(dto.description());
        p.setPrice(dto.price());
        p.setImageUrl(dto.imageUrl());
        if (dto.rating() != null) p.setRating(dto.rating());
        p.setCategory(category);
        p.setUpdatedAt(Instant.now());
        return p;
    }

    @Transactional
    public void delete(Long id) {
        Product p = findById(id);
        productRepository.delete(p);
    }

    // --- Category ---

    @Transactional
    public Category createCategory(CategoryDto dto) {
        if (categoryRepository.existsByName(dto.name())) {
            throw new BusinessException("Category already exists: " + dto.name());
        }
        Category c = new Category();
        c.setName(dto.name());
        c.setDescription(dto.description());
        c.setImageUrl(dto.imageUrl());
        c.setCreatedAt(Instant.now());
        return categoryRepository.save(c);
    }

    @Transactional(readOnly = true)
    public List<Category> listCategories() {
        return categoryRepository.findAll();
    }

    @Transactional(readOnly = true)
    public Category getCategory(Long id) {
        return categoryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Category not found: " + id));
    }

    @Transactional
    public void deleteCategory(Long id) {
        Category c = getCategory(id);
        categoryRepository.delete(c);
    }
}
