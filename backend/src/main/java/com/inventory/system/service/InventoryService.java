package com.inventory.system.service;

import com.inventory.system.dto.ProductResponse;
import com.inventory.system.dto.StockTransactionRequest;
import com.inventory.system.dto.StockTransactionResponse;
import com.inventory.system.entity.Product;
import com.inventory.system.entity.StockTransaction;
import com.inventory.system.entity.TransactionType;
import com.inventory.system.exception.InsufficientStockException;
import com.inventory.system.exception.ResourceNotFoundException;
import com.inventory.system.repository.ProductRepository;
import com.inventory.system.repository.StockTransactionRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

@Service
public class InventoryService {

    private final ProductRepository productRepository;
    private final StockTransactionRepository transactionRepository;
    private final ProductService productService;

    public InventoryService(
            ProductRepository productRepository,
            StockTransactionRepository transactionRepository,
            ProductService productService
    ) {
        this.productRepository = productRepository;
        this.transactionRepository = transactionRepository;
        this.productService = productService;
    }

    @Transactional
    public StockTransactionResponse addIncomingStock(StockTransactionRequest request, String username) {
        return processStockChange(request, TransactionType.IN, username);
    }

    @Transactional
    public StockTransactionResponse recordOutgoingStock(StockTransactionRequest request, String username) {
        return processStockChange(request, TransactionType.OUT, username);
    }

    private StockTransactionResponse processStockChange(
            StockTransactionRequest request,
            TransactionType type,
            String username
    ) {
        if (request.getQuantity() == null || request.getQuantity() <= 0) {
            throw new IllegalArgumentException("Transaction quantity must be greater than zero");
        }

        Product product = productRepository.findById(request.getProductId())
                .orElseThrow(() -> new ResourceNotFoundException("Product not found with id: " + request.getProductId()));

        int previousQuantity = product.getQuantity();
        int newQuantity;

        if (type == TransactionType.IN) {
            newQuantity = previousQuantity + request.getQuantity();
        } else {
            if (request.getQuantity() > previousQuantity) {
                throw new InsufficientStockException(
                        "Insufficient stock for '" + product.getName() + "'. Available: "
                                + previousQuantity + ", Requested: " + request.getQuantity()
                );
            }
            newQuantity = previousQuantity - request.getQuantity();
        }

        product.setQuantity(newQuantity);
        productRepository.save(product);

        StockTransaction transaction = new StockTransaction();
        transaction.setProduct(product);
        transaction.setTransactionType(type);
        transaction.setQuantity(request.getQuantity());
        transaction.setPreviousQuantity(previousQuantity);
        transaction.setNewQuantity(newQuantity);
        transaction.setNotes(request.getNotes());
        transaction.setPerformedBy(username != null && !username.isBlank() ? username : "system");

        StockTransaction saved = transactionRepository.save(transaction);
        return toResponse(saved);
    }

    public List<StockTransactionResponse> getTransactions(Long productId, TransactionType type, LocalDate startDate, LocalDate endDate) {
        LocalDateTime start = startDate != null ? startDate.atStartOfDay() : null;
        LocalDateTime end = endDate != null ? endDate.atTime(LocalTime.MAX) : null;
        return transactionRepository.filterTransactions(productId, type, start, end)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    public List<ProductResponse> getLowStockAlerts() {
        return productRepository.findAlertProducts()
                .stream()
                .map(productService::toResponse)
                .toList();
    }

    public StockTransactionResponse toResponse(StockTransaction tx) {
        StockTransactionResponse dto = new StockTransactionResponse();
        dto.setId(tx.getId());
        dto.setProductId(tx.getProduct().getId());
        dto.setProductCode(tx.getProduct().getProductCode());
        dto.setProductName(tx.getProduct().getName());
        dto.setCategoryName(tx.getProduct().getCategory().getName());
        dto.setTransactionType(tx.getTransactionType());
        dto.setQuantity(tx.getQuantity());
        dto.setPreviousQuantity(tx.getPreviousQuantity());
        dto.setNewQuantity(tx.getNewQuantity());
        dto.setNotes(tx.getNotes());
        dto.setPerformedBy(tx.getPerformedBy());
        dto.setTransactionDate(tx.getTransactionDate());
        return dto;
    }
}
