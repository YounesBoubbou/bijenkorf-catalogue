package com.bijenkorf.catalogue.dto;

import com.bijenkorf.catalogue.domain.Category;
import com.bijenkorf.catalogue.domain.Product;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record ProductResponse(
        Long id,
        String name,
        String description,
        BigDecimal price,
        Category category,
        int stockQuantity,
        LocalDateTime createdAt
) {
    public static ProductResponse from(Product p) {
        return new ProductResponse(
                p.getId(),
                p.getName(),
                p.getDescription(),
                p.getPrice(),
                p.getCategory(),
                p.getStockQuantity(),
                p.getCreatedAt()
        );
    }
}
