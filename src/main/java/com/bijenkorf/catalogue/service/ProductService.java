package com.bijenkorf.catalogue.service;

import com.bijenkorf.catalogue.domain.Category;
import com.bijenkorf.catalogue.domain.Product;
import com.bijenkorf.catalogue.dto.ProductRequest;
import com.bijenkorf.catalogue.exception.ProductNotFoundException;
import com.bijenkorf.catalogue.repository.ProductRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Service
@Transactional
public class ProductService {

    private final ProductRepository repository;

    public ProductService(ProductRepository repository) {
        this.repository = repository;
    }

    @Transactional(readOnly = true)
    public List<Product> list(Category category, BigDecimal maxPrice) {
        if (category != null && maxPrice != null) {
            return repository.findByCategoryAndPriceLessThanEqual(category, maxPrice);
        }
        if (category != null) {
            return repository.findByCategory(category);
        }
        if (maxPrice != null) {
            return repository.findByPriceLessThanEqual(maxPrice);
        }
        return repository.findAll();
    }

    @Transactional(readOnly = true)
    public Product get(Long id) {
        return repository.findById(id).orElseThrow(() -> new ProductNotFoundException(id));
    }

    public Product create(ProductRequest req) {
        Product product = Product.builder()
                .name(req.name())
                .description(req.description())
                .price(req.price())
                .category(req.category())
                .stockQuantity(req.stockQuantity())
                .createdAt(LocalDateTime.now())
                .build();
        return repository.save(product);
    }

    public Product update(Long id, ProductRequest req) {
        Product existing = get(id);
        existing.setName(req.name());
        existing.setDescription(req.description());
        existing.setPrice(req.price());
        existing.setCategory(req.category());
        existing.setStockQuantity(req.stockQuantity());
        return repository.save(existing);
    }

    @Transactional(readOnly = true)
    public List<Product> search(String q) {
        if (q == null || q.isBlank()) {
            return List.of();
        }
        return repository.search(q.trim());
    }
}
