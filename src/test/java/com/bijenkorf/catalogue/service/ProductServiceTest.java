package com.bijenkorf.catalogue.service;

import com.bijenkorf.catalogue.domain.Category;
import com.bijenkorf.catalogue.domain.Product;
import com.bijenkorf.catalogue.dto.ProductRequest;
import com.bijenkorf.catalogue.exception.ProductNotFoundException;
import com.bijenkorf.catalogue.repository.ProductRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ProductServiceTest {

    @Mock
    private ProductRepository repository;

    @InjectMocks
    private ProductService service;

    private Product sample;

    @BeforeEach
    void setup() {
        sample = Product.builder()
                .id(1L)
                .name("Cashmere Sweater")
                .description("Soft cashmere")
                .price(new BigDecimal("189.00"))
                .category(Category.CLOTHING)
                .stockQuantity(10)
                .createdAt(LocalDateTime.now())
                .build();
    }

    @Test
    void get_returnsProduct_whenFound() {
        when(repository.findById(1L)).thenReturn(Optional.of(sample));

        Product result = service.get(1L);

        assertThat(result).isEqualTo(sample);
    }

    @Test
    void get_throwsNotFound_whenMissing() {
        when(repository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.get(99L))
                .isInstanceOf(ProductNotFoundException.class)
                .hasMessageContaining("99");
    }

    @Test
    void create_persistsProduct_andSetsCreatedAt() {
        ProductRequest req = new ProductRequest(
                "New Bag", "Leather", new BigDecimal("250.00"),
                Category.ACCESSORIES, 5);
        when(repository.save(any(Product.class))).thenAnswer(inv -> inv.getArgument(0));

        Product result = service.create(req);

        ArgumentCaptor<Product> captor = ArgumentCaptor.forClass(Product.class);
        verify(repository).save(captor.capture());
        Product saved = captor.getValue();
        assertThat(saved.getName()).isEqualTo("New Bag");
        assertThat(saved.getPrice()).isEqualByComparingTo("250.00");
        assertThat(saved.getCategory()).isEqualTo(Category.ACCESSORIES);
        assertThat(saved.getCreatedAt()).isNotNull();
        assertThat(result).isSameAs(saved);
    }

    @Test
    void update_modifiesExistingProduct() {
        when(repository.findById(1L)).thenReturn(Optional.of(sample));
        when(repository.save(any(Product.class))).thenAnswer(inv -> inv.getArgument(0));
        ProductRequest req = new ProductRequest(
                "Updated", "New desc", new BigDecimal("99.99"),
                Category.BEAUTY, 3);

        Product result = service.update(1L, req);

        assertThat(result.getName()).isEqualTo("Updated");
        assertThat(result.getCategory()).isEqualTo(Category.BEAUTY);
        assertThat(result.getStockQuantity()).isEqualTo(3);
        assertThat(result.getPrice()).isEqualByComparingTo("99.99");
    }

    @Test
    void update_throwsNotFound_whenMissing() {
        when(repository.findById(42L)).thenReturn(Optional.empty());
        ProductRequest req = new ProductRequest(
                "X", null, new BigDecimal("1.00"), Category.FOOD, 0);

        assertThatThrownBy(() -> service.update(42L, req))
                .isInstanceOf(ProductNotFoundException.class);
    }

    @Test
    void list_filtersByCategoryOnly() {
        when(repository.findByCategory(Category.CLOTHING)).thenReturn(List.of(sample));

        List<Product> result = service.list(Category.CLOTHING, null);

        assertThat(result).containsExactly(sample);
        verify(repository).findByCategory(Category.CLOTHING);
        verifyNoMoreInteractions(repository);
    }

    @Test
    void list_filtersByMaxPriceOnly() {
        when(repository.findByPriceLessThanEqual(new BigDecimal("200")))
                .thenReturn(List.of(sample));

        List<Product> result = service.list(null, new BigDecimal("200"));

        assertThat(result).containsExactly(sample);
        verify(repository).findByPriceLessThanEqual(new BigDecimal("200"));
        verifyNoMoreInteractions(repository);
    }

    @Test
    void list_filtersByCategoryAndPrice() {
        when(repository.findByCategoryAndPriceLessThanEqual(
                Category.CLOTHING, new BigDecimal("200")))
                .thenReturn(List.of(sample));

        List<Product> result = service.list(Category.CLOTHING, new BigDecimal("200"));

        assertThat(result).containsExactly(sample);
    }

    @Test
    void list_returnsAll_whenNoFilters() {
        when(repository.findAll()).thenReturn(List.of(sample));

        List<Product> result = service.list(null, null);

        assertThat(result).containsExactly(sample);
    }

    @Test
    void search_returnsEmpty_forBlankQuery() {
        List<Product> result = service.search("   ");

        assertThat(result).isEmpty();
        verifyNoMoreInteractions(repository);
    }

    @Test
    void search_trimsAndDelegatesToRepository() {
        when(repository.search("cashmere")).thenReturn(List.of(sample));

        List<Product> result = service.search("  cashmere  ");

        assertThat(result).containsExactly(sample);
        verify(repository).search("cashmere");
    }
}
