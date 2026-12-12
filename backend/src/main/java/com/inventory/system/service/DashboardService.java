package com.inventory.system.service;

import com.inventory.system.dto.DashboardSummaryResponse;
import com.inventory.system.dto.DashboardSummaryResponse.CategoryStockStat;
import com.inventory.system.dto.DashboardSummaryResponse.DailyMovementStat;
import com.inventory.system.entity.Product;
import com.inventory.system.entity.StockTransaction;
import com.inventory.system.entity.TransactionType;
import com.inventory.system.repository.CategoryRepository;
import com.inventory.system.repository.ProductRepository;
import com.inventory.system.repository.StockTransactionRepository;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class DashboardService {

    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;
    private final StockTransactionRepository transactionRepository;
    private final ProductService productService;
    private final InventoryService inventoryService;

    public DashboardService(
            ProductRepository productRepository,
            CategoryRepository categoryRepository,
            StockTransactionRepository transactionRepository,
            ProductService productService,
            InventoryService inventoryService
    ) {
        this.productRepository = productRepository;
        this.categoryRepository = categoryRepository;
        this.transactionRepository = transactionRepository;
        this.productService = productService;
        this.inventoryService = inventoryService;
    }

    public DashboardSummaryResponse getDashboardSummary() {
        List<Product> allProducts = productRepository.findAll();
        List<Product> lowStock = productRepository.findLowStockProducts();
        List<Product> outOfStock = productRepository.findOutOfStockProducts();
        List<StockTransaction> recentTx = transactionRepository.findTop10ByOrderByTransactionDateDesc();

        long totalAvailableStock = allProducts.stream().mapToLong(Product::getQuantity).sum();
        BigDecimal totalValue = allProducts.stream()
                .map(p -> p.getPrice().multiply(BigDecimal.valueOf(p.getQuantity())))
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        DashboardSummaryResponse summary = new DashboardSummaryResponse();
        summary.setTotalProducts(allProducts.size());
        summary.setTotalAvailableStock(totalAvailableStock);
        summary.setTotalCategories(categoryRepository.count());
        summary.setLowStockCount(lowStock.size());
        summary.setOutOfStockCount(outOfStock.size());
        summary.setTotalInventoryValue(totalValue);
        summary.setLowStockAlerts(lowStock.stream().map(productService::toResponse).toList());
        summary.setOutOfStockProducts(outOfStock.stream().map(productService::toResponse).toList());
        summary.setRecentTransactions(recentTx.stream().map(inventoryService::toResponse).toList());
        summary.setCategoryDistribution(buildCategoryStats(allProducts));
        summary.setMovementTrend(buildMovementTrend());
        return summary;
    }

    public List<CategoryStockStat> buildCategoryStats(List<Product> products) {
        Map<String, List<Product>> grouped = products.stream()
                .collect(Collectors.groupingBy(p -> p.getCategory().getName()));

        return grouped.entrySet().stream()
                .map(entry -> {
                    long count = entry.getValue().size();
                    long stock = entry.getValue().stream().mapToLong(Product::getQuantity).sum();
                    BigDecimal val = entry.getValue().stream()
                            .map(p -> p.getPrice().multiply(BigDecimal.valueOf(p.getQuantity())))
                            .reduce(BigDecimal.ZERO, BigDecimal::add);
                    return new CategoryStockStat(entry.getKey(), count, stock, val);
                })
                .sorted(Comparator.comparing(CategoryStockStat::getTotalStock).reversed())
                .toList();
    }

    private List<DailyMovementStat> buildMovementTrend() {
        LocalDate today = LocalDate.now();
        LocalDate start = today.minusDays(6);
        List<StockTransaction> txs = transactionRepository.filterTransactions(
                null, null, start.atStartOfDay(), today.atTime(23, 59, 59)
        );

        Map<LocalDate, long[]> dailyMap = new LinkedHashMap<>();
        for (int i = 6; i >= 0; i--) {
            dailyMap.put(today.minusDays(i), new long[]{0L, 0L});
        }

        for (StockTransaction tx : txs) {
            LocalDate date = tx.getTransactionDate().toLocalDate();
            long[] counts = dailyMap.get(date);
            if (counts != null) {
                if (tx.getTransactionType() == TransactionType.IN) {
                    counts[0] += tx.getQuantity();
                } else {
                    counts[1] += tx.getQuantity();
                }
            }
        }

        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("MMM dd");
        return dailyMap.entrySet().stream()
                .map(e -> new DailyMovementStat(e.getKey().format(fmt), e.getValue()[0], e.getValue()[1]))
                .toList();
    }
}
