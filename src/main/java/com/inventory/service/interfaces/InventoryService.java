package com.inventory.service.interfaces;

import com.inventory.dto.InventoryTransactionDTO;
import java.util.List;

public interface InventoryService {
    InventoryTransactionDTO recordTransaction(InventoryTransactionDTO transactionDTO);
    void addStock(Long productId, int quantity);
    void removeStock(Long productId, int quantity);
    List<InventoryTransactionDTO> getTransactionsForProduct(Long productId);
    List<String> getLowStockProducts(); // For low stock detection
}
