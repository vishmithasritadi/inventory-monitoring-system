package com.inventory.system.service;

import com.inventory.system.dto.ProductRequest;
import com.inventory.system.dto.ProductResponse;
import com.inventory.system.entity.Category;
import com.inventory.system.entity.Product;
import com.inventory.system.exception.DuplicateResourceException;
import com.inventory.system.exception.ResourceNotFoundException;
import com.inventory.system.repository.CategoryRepository;
import com.inventory.system.repository.ProductRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ProductServiceTest {

    @Mock
    private ProductRepository productRepository;
    @Mock
    private CategoryRepository categoryRepository;

    @InjectMocks
    private ProductService productService;

    private Category category;
    private ProductRequest request;

    @BeforeEach
    void setUp() {
        category = new Category("Electronics", "Devices");
        category.setId(1L);

        request = new ProductRequest();
        request.setProductCode("prd-101");
        request.setName("Wireless Keyboard");
        request.setDescription("Compact mechanical keyboard");
        request.setPrice(new BigDecimal("79.99"));
        request.setQuantity(25);
        request.setLowStockThreshold(10);
        request.setCategoryId(1L);
    }

    @Test
    void createProduct_Success_NormalizesCodeAndComputesStatus() {
        when(productRepository.existsByProductCodeIgnoreCase("PRD-101")).thenReturn(false);
        when(categoryRepository.findById(1L)).thenReturn(Optional.of(category));
        when(productRepository.save(any(Product.class))).thenAnswer(inv -> {
            Product p = inv.getArgument(0);
            p.setId(10L);
            return p;
        });

        ProductResponse response = productService.createProduct(request);

        assertEquals(10L, response.getId());
        assertEquals("PRD-101", response.getProductCode());
        assertEquals("IN_STOCK", response.getStockStatus());
        assertEquals(new BigDecimal("1999.75"), response.getTotalValue());
    }

    @Test
    void createProduct_DuplicateCode_ThrowsDuplicateException() {
        when(productRepository.existsByProductCodeIgnoreCase("PRD-101")).thenReturn(true);

        assertThrows(DuplicateResourceException.class, () -> productService.createProduct(request));
        verify(productRepository, never()).save(any());
    }

    @Test
    void updateProduct_MissingProduct_ThrowsNotFoundException() {
        when(productRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> productService.updateProduct(99L, request));
    }

    @Test
    void deleteProduct_Success() {
        Product product = new Product();
        product.setId(10L);
        when(productRepository.findById(10L)).thenReturn(Optional.of(product));

        productService.deleteProduct(10L);

        verify(productRepository).delete(product);
    }
}
