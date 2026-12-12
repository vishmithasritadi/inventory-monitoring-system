package com.inventory.system.dto;

import java.math.BigDecimal;
import java.util.List;

public class DashboardSummaryResponse {
    private long totalProducts;
    private long totalAvailableStock;
    private long totalCategories;
    private long lowStockCount;
    private long outOfStockCount;
    private BigDecimal totalInventoryValue;
    private List<ProductResponse> lowStockAlerts;
    private List<ProductResponse> outOfStockProducts;
    private List<StockTransactionResponse> recentTransactions;
    private List<CategoryStockStat> categoryDistribution;
    private List<DailyMovementStat> movementTrend;

    public static class CategoryStockStat {
        private String categoryName;
        private long productCount;
        private long totalStock;
        private BigDecimal totalValue;

        public CategoryStockStat() {}

        public CategoryStockStat(String categoryName, long productCount, long totalStock, BigDecimal totalValue) {
            this.categoryName = categoryName;
            this.productCount = productCount;
            this.totalStock = totalStock;
            this.totalValue = totalValue;
        }

        public String getCategoryName() { return categoryName; }
        public void setCategoryName(String categoryName) { this.categoryName = categoryName; }
        public long getProductCount() { return productCount; }
        public void setProductCount(long productCount) { this.productCount = productCount; }
        public long getTotalStock() { return totalStock; }
        public void setTotalStock(long totalStock) { this.totalStock = totalStock; }
        public BigDecimal getTotalValue() { return totalValue; }
        public void setTotalValue(BigDecimal totalValue) { this.totalValue = totalValue; }
    }

    public static class DailyMovementStat {
        private String date;
        private long stockIn;
        private long stockOut;

        public DailyMovementStat() {}

        public DailyMovementStat(String date, long stockIn, long stockOut) {
            this.date = date;
            this.stockIn = stockIn;
            this.stockOut = stockOut;
        }

        public String getDate() { return date; }
        public void setDate(String date) { this.date = date; }
        public long getStockIn() { return stockIn; }
        public void setStockIn(long stockIn) { this.stockIn = stockIn; }
        public long getStockOut() { return stockOut; }
        public void setStockOut(long stockOut) { this.stockOut = stockOut; }
    }

    public long getTotalProducts() { return totalProducts; }
    public void setTotalProducts(long totalProducts) { this.totalProducts = totalProducts; }

    public long getTotalAvailableStock() { return totalAvailableStock; }
    public void setTotalAvailableStock(long totalAvailableStock) { this.totalAvailableStock = totalAvailableStock; }

    public long getTotalCategories() { return totalCategories; }
    public void setTotalCategories(long totalCategories) { this.totalCategories = totalCategories; }

    public long getLowStockCount() { return lowStockCount; }
    public void setLowStockCount(long lowStockCount) { this.lowStockCount = lowStockCount; }

    public long getOutOfStockCount() { return outOfStockCount; }
    public void setOutOfStockCount(long outOfStockCount) { this.outOfStockCount = outOfStockCount; }

    public BigDecimal getTotalInventoryValue() { return totalInventoryValue; }
    public void setTotalInventoryValue(BigDecimal totalInventoryValue) { this.totalInventoryValue = totalInventoryValue; }

    public List<ProductResponse> getLowStockAlerts() { return lowStockAlerts; }
    public void setLowStockAlerts(List<ProductResponse> lowStockAlerts) { this.lowStockAlerts = lowStockAlerts; }

    public List<ProductResponse> getOutOfStockProducts() { return outOfStockProducts; }
    public void setOutOfStockProducts(List<ProductResponse> outOfStockProducts) { this.outOfStockProducts = outOfStockProducts; }

    public List<StockTransactionResponse> getRecentTransactions() { return recentTransactions; }
    public void setRecentTransactions(List<StockTransactionResponse> recentTransactions) { this.recentTransactions = recentTransactions; }

    public List<CategoryStockStat> getCategoryDistribution() { return categoryDistribution; }
    public void setCategoryDistribution(List<CategoryStockStat> categoryDistribution) { this.categoryDistribution = categoryDistribution; }

    public List<DailyMovementStat> getMovementTrend() { return movementTrend; }
    public void setMovementTrend(List<DailyMovementStat> movementTrend) { this.movementTrend = movementTrend; }
}
