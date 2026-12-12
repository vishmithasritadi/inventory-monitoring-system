package com.inventory.system.dto;

import java.math.BigDecimal;

public class ProductStockReportItem {
    private Long id;
    private String productCode;
    private String name;
    private String categoryName;
    private BigDecimal unitPrice;
    private Integer currentQuantity;
    private Integer lowStockThreshold;
    private BigDecimal totalValuation;
    private String status;
    private long totalIncoming;
    private long totalOutgoing;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getProductCode() { return productCode; }
    public void setProductCode(String productCode) { this.productCode = productCode; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getCategoryName() { return categoryName; }
    public void setCategoryName(String categoryName) { this.categoryName = categoryName; }

    public BigDecimal getUnitPrice() { return unitPrice; }
    public void setUnitPrice(BigDecimal unitPrice) { this.unitPrice = unitPrice; }

    public Integer getCurrentQuantity() { return currentQuantity; }
    public void setCurrentQuantity(Integer currentQuantity) { this.currentQuantity = currentQuantity; }

    public Integer getLowStockThreshold() { return lowStockThreshold; }
    public void setLowStockThreshold(Integer lowStockThreshold) { this.lowStockThreshold = lowStockThreshold; }

    public BigDecimal getTotalValuation() { return totalValuation; }
    public void setTotalValuation(BigDecimal totalValuation) { this.totalValuation = totalValuation; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public long getTotalIncoming() { return totalIncoming; }
    public void setTotalIncoming(long totalIncoming) { this.totalIncoming = totalIncoming; }

    public long getTotalOutgoing() { return totalOutgoing; }
    public void setTotalOutgoing(long totalOutgoing) { this.totalOutgoing = totalOutgoing; }
}
