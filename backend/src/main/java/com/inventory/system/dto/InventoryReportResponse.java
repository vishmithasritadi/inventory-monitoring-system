package com.inventory.system.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public class InventoryReportResponse {
    private LocalDateTime generatedAt;
    private long totalProducts;
    private long totalCategories;
    private long totalStockUnits;
    private long inStockCount;
    private long lowStockCount;
    private long outOfStockCount;
    private BigDecimal totalInventoryValuation;
    private long totalIncomingUnits;
    private long totalOutgoingUnits;
    private List<DashboardSummaryResponse.CategoryStockStat> categoryBreakdown;

    public LocalDateTime getGeneratedAt() { return generatedAt; }
    public void setGeneratedAt(LocalDateTime generatedAt) { this.generatedAt = generatedAt; }

    public long getTotalProducts() { return totalProducts; }
    public void setTotalProducts(long totalProducts) { this.totalProducts = totalProducts; }

    public long getTotalCategories() { return totalCategories; }
    public void setTotalCategories(long totalCategories) { this.totalCategories = totalCategories; }

    public long getTotalStockUnits() { return totalStockUnits; }
    public void setTotalStockUnits(long totalStockUnits) { this.totalStockUnits = totalStockUnits; }

    public long getInStockCount() { return inStockCount; }
    public void setInStockCount(long inStockCount) { this.inStockCount = inStockCount; }

    public long getLowStockCount() { return lowStockCount; }
    public void setLowStockCount(long lowStockCount) { this.lowStockCount = lowStockCount; }

    public long getOutOfStockCount() { return outOfStockCount; }
    public void setOutOfStockCount(long outOfStockCount) { this.outOfStockCount = outOfStockCount; }

    public BigDecimal getTotalInventoryValuation() { return totalInventoryValuation; }
    public void setTotalInventoryValuation(BigDecimal totalInventoryValuation) { this.totalInventoryValuation = totalInventoryValuation; }

    public long getTotalIncomingUnits() { return totalIncomingUnits; }
    public void setTotalIncomingUnits(long totalIncomingUnits) { this.totalIncomingUnits = totalIncomingUnits; }

    public long getTotalOutgoingUnits() { return totalOutgoingUnits; }
    public void setTotalOutgoingUnits(long totalOutgoingUnits) { this.totalOutgoingUnits = totalOutgoingUnits; }

    public List<DashboardSummaryResponse.CategoryStockStat> getCategoryBreakdown() { return categoryBreakdown; }
    public void setCategoryBreakdown(List<DashboardSummaryResponse.CategoryStockStat> categoryBreakdown) { this.categoryBreakdown = categoryBreakdown; }
}
