package com.inventory.system.repository;

import com.inventory.system.entity.Product;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;
import java.util.Optional;

public interface ProductRepository extends JpaRepository<Product, Long> {
    Optional<Product> findByProductCodeIgnoreCase(String productCode);
    boolean existsByProductCodeIgnoreCase(String productCode);
    boolean existsByCategoryId(Long categoryId);

    @Query("SELECT p FROM Product p WHERE " +
           "(:search IS NULL OR LOWER(p.name) LIKE LOWER(CONCAT('%', :search, '%')) OR " +
           "LOWER(p.productCode) LIKE LOWER(CONCAT('%', :search, '%')) OR " +
           "LOWER(COALESCE(p.description, '')) LIKE LOWER(CONCAT('%', :search, '%'))) AND " +
           "(:categoryId IS NULL OR p.category.id = :categoryId)")
    List<Product> searchProducts(@Param("search") String search, @Param("categoryId") Long categoryId);

    @Query("SELECT p FROM Product p WHERE p.quantity > 0 AND p.quantity <= p.lowStockThreshold ORDER BY p.quantity ASC")
    List<Product> findLowStockProducts();

    @Query("SELECT p FROM Product p WHERE p.quantity <= p.lowStockThreshold ORDER BY p.quantity ASC")
    List<Product> findAlertProducts();

    @Query("SELECT p FROM Product p WHERE p.quantity = 0 ORDER BY p.name ASC")
    List<Product> findOutOfStockProducts();

    @Query("SELECT COALESCE(SUM(p.quantity), 0) FROM Product p")
    Long getTotalAvailableStock();
}
