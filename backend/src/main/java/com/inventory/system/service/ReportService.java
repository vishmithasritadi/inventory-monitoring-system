package com.inventory.system.service;

import com.inventory.system.dto.InventoryReportResponse;
import com.inventory.system.dto.ProductResponse;
import com.inventory.system.dto.ProductStockReportItem;
import com.inventory.system.dto.StockTransactionResponse;
import com.inventory.system.entity.Product;
import com.inventory.system.entity.StockTransaction;
import com.inventory.system.entity.TransactionType;
import com.inventory.system.repository.CategoryRepository;
import com.inventory.system.repository.ProductRepository;
import com.inventory.system.repository.StockTransactionRepository;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class ReportService {

    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;
    private final StockTransactionRepository transactionRepository;
    private final DashboardService dashboardService;
    private final ProductService productService;
    private final InventoryService inventoryService;

    public ReportService(
            ProductRepository productRepository,
            CategoryRepository categoryRepository,
            StockTransactionRepository transactionRepository,
            DashboardService dashboardService,
            ProductService productService,
            InventoryService inventoryService
    ) {
        this.productRepository = productRepository;
        this.categoryRepository = categoryRepository;
        this.transactionRepository = transactionRepository;
        this.dashboardService = dashboardService;
        this.productService = productService;
        this.inventoryService = inventoryService;
    }

    public InventoryReportResponse getInventorySummaryReport(LocalDate startDate, LocalDate endDate) {
        List<Product> products = productRepository.findAll();
        LocalDateTime start = startDate != null ? startDate.atStartOfDay() : null;
        LocalDateTime end = endDate != null ? endDate.atTime(LocalTime.MAX) : null;
        List<StockTransaction> transactions = transactionRepository.filterTransactions(null, null, start, end);

        long totalUnits = products.stream().mapToLong(Product::getQuantity).sum();
        long outOfStock = products.stream().filter(p -> p.getQuantity() <= 0).count();
        long lowStock = products.stream().filter(p -> p.getQuantity() > 0 && p.getQuantity() <= p.getLowStockThreshold()).count();
        long inStock = products.size() - outOfStock - lowStock;

        BigDecimal totalValuation = products.stream()
                .map(p -> p.getPrice().multiply(BigDecimal.valueOf(p.getQuantity())))
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        long totalIncoming = transactions.stream()
                .filter(t -> t.getTransactionType() == TransactionType.IN)
                .mapToLong(StockTransaction::getQuantity)
                .sum();
        long totalOutgoing = transactions.stream()
                .filter(t -> t.getTransactionType() == TransactionType.OUT)
                .mapToLong(StockTransaction::getQuantity)
                .sum();

        InventoryReportResponse report = new InventoryReportResponse();
        report.setGeneratedAt(LocalDateTime.now());
        report.setTotalProducts(products.size());
        report.setTotalCategories(categoryRepository.count());
        report.setTotalStockUnits(totalUnits);
        report.setInStockCount(inStock);
        report.setLowStockCount(lowStock);
        report.setOutOfStockCount(outOfStock);
        report.setTotalInventoryValuation(totalValuation);
        report.setTotalIncomingUnits(totalIncoming);
        report.setTotalOutgoingUnits(totalOutgoing);
        report.setCategoryBreakdown(dashboardService.buildCategoryStats(products));
        return report;
    }

    public List<ProductStockReportItem> getProductWiseStockReport(Long categoryId, LocalDate startDate, LocalDate endDate) {
        List<Product> products = productRepository.searchProducts(null, categoryId);
        LocalDateTime start = startDate != null ? startDate.atStartOfDay() : null;
        LocalDateTime end = endDate != null ? endDate.atTime(LocalTime.MAX) : null;
        List<StockTransaction> transactions = transactionRepository.filterTransactions(null, null, start, end);

        Map<Long, List<StockTransaction>> txByProduct = transactions.stream()
                .collect(Collectors.groupingBy(t -> t.getProduct().getId()));

        return products.stream().map(p -> {
            List<StockTransaction> productTxs = txByProduct.getOrDefault(p.getId(), List.of());
            long incoming = productTxs.stream()
                    .filter(t -> t.getTransactionType() == TransactionType.IN)
                    .mapToLong(StockTransaction::getQuantity)
                    .sum();
            long outgoing = productTxs.stream()
                    .filter(t -> t.getTransactionType() == TransactionType.OUT)
                    .mapToLong(StockTransaction::getQuantity)
                    .sum();

            ProductStockReportItem item = new ProductStockReportItem();
            item.setId(p.getId());
            item.setProductCode(p.getProductCode());
            item.setName(p.getName());
            item.setCategoryName(p.getCategory().getName());
            item.setUnitPrice(p.getPrice());
            item.setCurrentQuantity(p.getQuantity());
            item.setLowStockThreshold(p.getLowStockThreshold());
            item.setTotalValuation(p.getPrice().multiply(BigDecimal.valueOf(p.getQuantity())));
            item.setStatus(ProductService.resolveStatus(p));
            item.setTotalIncoming(incoming);
            item.setTotalOutgoing(outgoing);
            return item;
        }).toList();
    }

    public List<ProductResponse> getLowStockReport() {
        return productRepository.findAlertProducts().stream()
                .map(productService::toResponse)
                .toList();
    }

    public List<StockTransactionResponse> getStockMovementHistory(
            Long productId,
            TransactionType type,
            LocalDate startDate,
            LocalDate endDate
    ) {
        return inventoryService.getTransactions(productId, type, startDate, endDate);
    }
}
