package com.inventory.system.service;

import com.inventory.system.dto.StockTransactionRequest;
import com.inventory.system.dto.StockTransactionResponse;
import com.inventory.system.entity.Category;
import com.inventory.system.entity.Product;
import com.inventory.system.entity.StockTransaction;
import com.inventory.system.entity.TransactionType;
import com.inventory.system.exception.InsufficientStockException;
import com.inventory.system.repository.ProductRepository;
import com.inventory.system.repository.StockTransactionRepository;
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
class InventoryServiceTest {

    @Mock
    private ProductRepository productRepository;
    @Mock
    private StockTransactionRepository transactionRepository;
    @Mock
    private ProductService productService;

    @InjectMocks
    private InventoryService inventoryService;

    private Product product;

    @BeforeEach
    void setUp() {
        Category category = new Category("Electronics", "Devices");
        category.setId(1L);

        product = new Product();
        product.setId(1L);
        product.setProductCode("PRD-1001");
        product.setName("4K Monitor");
        product.setPrice(new BigDecimal("499.00"));
        product.setQuantity(15);
        product.setLowStockThreshold(5);
        product.setCategory(category);
    }

    @Test
    void addIncomingStock_IncreasesProductQuantity() {
        StockTransactionRequest request = new StockTransactionRequest();
        request.setProductId(1L);
        request.setQuantity(10);
        request.setNotes("Supplier restock");

        when(productRepository.findById(1L)).thenReturn(Optional.of(product));
        when(productRepository.save(any(Product.class))).thenAnswer(inv -> inv.getArgument(0));
        when(transactionRepository.save(any(StockTransaction.class))).thenAnswer(inv -> {
            StockTransaction tx = inv.getArgument(0);
            tx.setId(100L);
            return tx;
        });

        StockTransactionResponse response = inventoryService.addIncomingStock(request, "admin");

        assertEquals(TransactionType.IN, response.getTransactionType());
        assertEquals(15, response.getPreviousQuantity());
        assertEquals(25, response.getNewQuantity());
        assertEquals(25, product.getQuantity());
    }

    @Test
    void recordOutgoingStock_DecreasesProductQuantity() {
        StockTransactionRequest request = new StockTransactionRequest();
        request.setProductId(1L);
        request.setQuantity(5);
        request.setNotes("Department fulfillment");

        when(productRepository.findById(1L)).thenReturn(Optional.of(product));
        when(productRepository.save(any(Product.class))).thenAnswer(inv -> inv.getArgument(0));
        when(transactionRepository.save(any(StockTransaction.class))).thenAnswer(inv -> {
            StockTransaction tx = inv.getArgument(0);
            tx.setId(101L);
            return tx;
        });

        StockTransactionResponse response = inventoryService.recordOutgoingStock(request, "staff");

        assertEquals(TransactionType.OUT, response.getTransactionType());
        assertEquals(15, response.getPreviousQuantity());
        assertEquals(10, response.getNewQuantity());
        assertEquals(10, product.getQuantity());
    }

    @Test
    void recordOutgoingStock_InsufficientStock_ThrowsExceptionAndPreventsNegativeStock() {
        StockTransactionRequest request = new StockTransactionRequest();
        request.setProductId(1L);
        request.setQuantity(20);
        request.setNotes("Over-dispatch attempt");

        when(productRepository.findById(1L)).thenReturn(Optional.of(product));

        assertThrows(InsufficientStockException.class, () -> inventoryService.recordOutgoingStock(request, "staff"));
        assertEquals(15, product.getQuantity());
        verify(transactionRepository, never()).save(any());
    }
}
