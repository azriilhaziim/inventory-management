package com.inventory.util;

import com.inventory.entity.Product;
import org.springframework.stereotype.Component;

@Component("OUT")
public class RemoveStockStrategy implements InventoryOperationStrategy {

    @Override
    public void apply(Product product, int quantity) {
        if (product.getCurrentStock() < quantity) {
            throw new IllegalArgumentException("Insufficient stock for product: " + product.getName());
        }
        product.setCurrentStock(product.getCurrentStock() - quantity);
    }
}