package com.inventory.util;

import com.inventory.entity.Product;

public interface InventoryOperationStrategy {
    void apply(Product product, int quantity);
}