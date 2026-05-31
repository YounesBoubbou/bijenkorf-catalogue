package com.bijenkorf.catalogue.repository;

import com.bijenkorf.catalogue.domain.Category;
import com.bijenkorf.catalogue.domain.Product;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.util.List;

public interface ProductRepository extends JpaRepository<Product, Long> {

    List<Product> findByCategory(Category category);

    List<Product> findByPriceLessThanEqual(BigDecimal maxPrice);

    List<Product> findByCategoryAndPriceLessThanEqual(Category category, BigDecimal maxPrice);

    @Query("""
            SELECT p FROM Product p
            WHERE LOWER(p.name) LIKE LOWER(CONCAT('%', :q, '%'))
               OR LOWER(p.description) LIKE LOWER(CONCAT('%', :q, '%'))
            """)
    List<Product> search(@Param("q") String q);
}
