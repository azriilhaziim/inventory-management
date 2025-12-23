package com.inventory.util;

import com.inventory.entity.Product;
import org.springframework.stereotype.Component;

@Component("IN")
public class AddStockStrategy implements InventoryOperationStrategy {

    @Override
    public void apply(Product product, int quantity) {
        product.setCurrentStock(product.getCurrentStock() + quantity);
    }
}