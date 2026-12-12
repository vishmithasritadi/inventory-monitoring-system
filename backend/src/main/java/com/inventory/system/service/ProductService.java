package com.inventory.system.service;

import com.inventory.system.dto.ProductRequest;
import com.inventory.system.dto.ProductResponse;
import com.inventory.system.entity.Category;
import com.inventory.system.entity.Product;
import com.inventory.system.exception.DuplicateResourceException;
import com.inventory.system.exception.ResourceNotFoundException;
import com.inventory.system.repository.CategoryRepository;
import com.inventory.system.repository.ProductRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
public class ProductService {

    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;

    public ProductService(ProductRepository productRepository, CategoryRepository categoryRepository) {
        this.productRepository = productRepository;
        this.categoryRepository = categoryRepository;
    }

    public List<ProductResponse> getAllProducts(String search, Long categoryId, String status) {
        String normalizedSearch = (search != null && !search.isBlank()) ? search.trim() : null;
        List<ProductResponse> products = productRepository.searchProducts(normalizedSearch, categoryId)
                .stream()
                .map(this::toResponse)
                .toList();

        if (status != null && !status.isBlank() && !"ALL".equalsIgnoreCase(status)) {
            return products.stream()
                    .filter(p -> p.getStockStatus().equalsIgnoreCase(status.trim()))
                    .toList();
        }
        return products;
    }

    public ProductResponse getProductById(Long id) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found with id: " + id));
        return toResponse(product);
    }

    @Transactional
    public ProductResponse createProduct(ProductRequest request) {
        String code = request.getProductCode().trim().toUpperCase();
        if (productRepository.existsByProductCodeIgnoreCase(code)) {
            throw new DuplicateResourceException("Product code already exists: " + code);
        }
        Category category = categoryRepository.findById(request.getCategoryId())
                .orElseThrow(() -> new ResourceNotFoundException("Category not found with id: " + request.getCategoryId()));

        Product product = new Product();
        applyRequest(product, request, code, category);
        return toResponse(productRepository.save(product));
    }

    @Transactional
    public ProductResponse updateProduct(Long id, ProductRequest request) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found with id: " + id));

        String code = request.getProductCode().trim().toUpperCase();
        productRepository.findByProductCodeIgnoreCase(code)
                .filter(existing -> !existing.getId().equals(id))
                .ifPresent(existing -> {
                    throw new DuplicateResourceException("Product code already exists: " + code);
                });

        Category category = categoryRepository.findById(request.getCategoryId())
                .orElseThrow(() -> new ResourceNotFoundException("Category not found with id: " + request.getCategoryId()));

        applyRequest(product, request, code, category);
        return toResponse(productRepository.save(product));
    }

    @Transactional
    public void deleteProduct(Long id) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found with id: " + id));
        productRepository.delete(product);
    }

    private void applyRequest(Product product, ProductRequest request, String code, Category category) {
        product.setProductCode(code);
        product.setName(request.getName().trim());
        product.setDescription(request.getDescription());
        product.setPrice(request.getPrice());
        product.setQuantity(request.getQuantity());
        product.setLowStockThreshold(request.getLowStockThreshold() != null ? request.getLowStockThreshold() : 10);
        product.setCategory(category);
    }

    public ProductResponse toResponse(Product product) {
        ProductResponse dto = new ProductResponse();
        dto.setId(product.getId());
        dto.setProductCode(product.getProductCode());
        dto.setName(product.getName());
        dto.setDescription(product.getDescription());
        dto.setPrice(product.getPrice());
        dto.setQuantity(product.getQuantity());
        dto.setLowStockThreshold(product.getLowStockThreshold());
        dto.setCategoryId(product.getCategory().getId());
        dto.setCategoryName(product.getCategory().getName());
        dto.setStockStatus(resolveStatus(product));
        dto.setTotalValue(product.getPrice().multiply(BigDecimal.valueOf(product.getQuantity())));
        dto.setCreatedAt(product.getCreatedAt());
        dto.setUpdatedAt(product.getUpdatedAt());
        return dto;
    }

    public static String resolveStatus(Product product) {
        if (product.getQuantity() <= 0) {
            return "OUT_OF_STOCK";
        }
        if (product.getQuantity() <= product.getLowStockThreshold()) {
            return "LOW_STOCK";
        }
        return "IN_STOCK";
    }
}
