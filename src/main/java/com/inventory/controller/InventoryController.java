package com.inventory.controller;

import com.inventory.dto.InventoryTransactionDTO;
import com.inventory.service.interfaces.InventoryService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import jakarta.validation.Valid;

import java.util.List;

@RestController
@RequestMapping("/api/inventory")
public class InventoryController {

    private final InventoryService inventoryService;

    public InventoryController(InventoryService inventoryService) {
        this.inventoryService = inventoryService;
    }

    @PostMapping("/transaction")
    public ResponseEntity<InventoryTransactionDTO> recordTransaction(@Valid @RequestBody InventoryTransactionDTO transactionDTO) {
        InventoryTransactionDTO recordedTransaction = inventoryService.recordTransaction(transactionDTO);
        return new ResponseEntity<>(recordedTransaction, HttpStatus.CREATED);
    }

    @PostMapping("/add-stock/{productId}/{quantity}")
    public ResponseEntity<Void> addStock(@PathVariable Long productId, @PathVariable int quantity) {
        inventoryService.addStock(productId, quantity);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/remove-stock/{productId}/{quantity}")
    public ResponseEntity<Void> removeStock(@PathVariable Long productId, @PathVariable int quantity) {
        inventoryService.removeStock(productId, quantity);
        return ResponseEntity.ok().build();
    }

    @GetMapping("/transactions/product/{productId}")
    public ResponseEntity<List<InventoryTransactionDTO>> getTransactionsForProduct(@PathVariable Long productId) {
        List<InventoryTransactionDTO> transactions = inventoryService.getTransactionsForProduct(productId);
        return ResponseEntity.ok(transactions);
    }

    @GetMapping("/low-stock")
    public ResponseEntity<List<String>> getLowStockProducts() {
        List<String> lowStockProducts = inventoryService.getLowStockProducts();
        return ResponseEntity.ok(lowStockProducts);
    }
}