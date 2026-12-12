package com.inventory.system.repository;

import com.inventory.system.entity.StockTransaction;
import com.inventory.system.entity.TransactionType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.time.LocalDateTime;
import java.util.List;

public interface StockTransactionRepository extends JpaRepository<StockTransaction, Long> {
    List<StockTransaction> findTop10ByOrderByTransactionDateDesc();
    List<StockTransaction> findAllByOrderByTransactionDateDesc();
    List<StockTransaction> findByProductIdOrderByTransactionDateDesc(Long productId);

    @Query("SELECT t FROM StockTransaction t WHERE " +
           "(:productId IS NULL OR t.product.id = :productId) AND " +
           "(:type IS NULL OR t.transactionType = :type) AND " +
           "(:startDate IS NULL OR t.transactionDate >= :startDate) AND " +
           "(:endDate IS NULL OR t.transactionDate <= :endDate) " +
           "ORDER BY t.transactionDate DESC")
    List<StockTransaction> filterTransactions(
            @Param("productId") Long productId,
            @Param("type") TransactionType type,
            @Param("startDate") LocalDateTime startDate,
            @Param("endDate") LocalDateTime endDate
    );
}
