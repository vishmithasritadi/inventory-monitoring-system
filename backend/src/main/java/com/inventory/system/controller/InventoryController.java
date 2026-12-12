package com.inventory.system.controller;

import com.inventory.system.dto.ProductResponse;
import com.inventory.system.dto.StockTransactionRequest;
import com.inventory.system.dto.StockTransactionResponse;
import com.inventory.system.entity.TransactionType;
import com.inventory.system.service.InventoryService;
import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/inventory")
public class InventoryController {

    private final InventoryService inventoryService;

    public InventoryController(InventoryService inventoryService) {
        this.inventoryService = inventoryService;
    }

    @PostMapping("/in")
    public ResponseEntity<StockTransactionResponse> addIncomingStock(
            @Valid @RequestBody StockTransactionRequest request,
            Authentication authentication
    ) {
        String username = authentication != null ? authentication.getName() : "system";
        return new ResponseEntity<>(inventoryService.addIncomingStock(request, username), HttpStatus.CREATED);
    }

    @PostMapping("/out")
    public ResponseEntity<StockTransactionResponse> recordOutgoingStock(
            @Valid @RequestBody StockTransactionRequest request,
            Authentication authentication
    ) {
        String username = authentication != null ? authentication.getName() : "system";
        return new ResponseEntity<>(inventoryService.recordOutgoingStock(request, username), HttpStatus.CREATED);
    }

    @GetMapping("/transactions")
    public ResponseEntity<List<StockTransactionResponse>> getTransactions(
            @RequestParam(required = false) Long productId,
            @RequestParam(required = false) TransactionType type,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate
    ) {
        return ResponseEntity.ok(inventoryService.getTransactions(productId, type, startDate, endDate));
    }

    @GetMapping("/alerts")
    public ResponseEntity<List<ProductResponse>> getLowStockAlerts() {
        return ResponseEntity.ok(inventoryService.getLowStockAlerts());
    }
}
