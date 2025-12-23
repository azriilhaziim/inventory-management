package com.inventory.service.impl;

import com.inventory.dto.InventoryTransactionDTO;
import com.inventory.entity.InventoryTransaction;
import com.inventory.entity.Product;
import com.inventory.exception.BadRequestException;
import com.inventory.repository.InventoryTransactionRepository;
import com.inventory.repository.ProductRepository;
import com.inventory.service.interfaces.InventoryService;
import com.inventory.util.InventoryOperationStrategy;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class InventoryServiceImpl implements InventoryService {

    private static final Logger logger = LoggerFactory.getLogger(InventoryServiceImpl.class);

    private final ProductRepository productRepository;
    private final InventoryTransactionRepository transactionRepository;
    private final Map<String, InventoryOperationStrategy> operationStrategies;

    @Autowired
    public InventoryServiceImpl(ProductRepository productRepository,
                                InventoryTransactionRepository transactionRepository,
                                Map<String, InventoryOperationStrategy> operationStrategies) {
        this.productRepository = productRepository;
        this.transactionRepository = transactionRepository;
        this.operationStrategies = operationStrategies;
    }

    @Override
    @Transactional
    public InventoryTransactionDTO recordTransaction(InventoryTransactionDTO transactionDTO) {
        Product product = productRepository.findById(transactionDTO.getProductId())
                .orElseThrow(() -> new BadRequestException(
                        HttpStatus.NOT_FOUND.value(),
                        "Product not found",
                        Collections.singletonMap("productId", "Product not found with ID: " + transactionDTO.getProductId())
                ));

        InventoryOperationStrategy strategy = operationStrategies.get(transactionDTO.getTransactionType().toUpperCase());
        if (strategy == null) {
            throw new BadRequestException(
                    HttpStatus.BAD_REQUEST.value(),
                    "Invalid transaction type",
                    Collections.singletonMap("transactionType", "Invalid transaction type: " + transactionDTO.getTransactionType())
            );
        }

        try {
            strategy.apply(product, transactionDTO.getQuantity());
        } catch (IllegalArgumentException e) {
            throw new BadRequestException(
                    HttpStatus.BAD_REQUEST.value(),
                    e.getMessage(),
                    Collections.singletonMap("quantity", "Stock operation failed for product: " + product.getName())
            );
        }

        InventoryTransaction transaction = new InventoryTransaction();
        transaction.setProduct(product);
        transaction.setTransactionType(transactionDTO.getTransactionType());
        transaction.setQuantity(transactionDTO.getQuantity());
        transaction.setTransactionDate(LocalDateTime.now());

        productRepository.save(product);
        InventoryTransaction savedTransaction = transactionRepository.save(transaction);

        return convertToDTO(savedTransaction);
    }

    @Override
    @Transactional
    public void addStock(Long productId, int quantity) {
        InventoryTransactionDTO transactionDTO = new InventoryTransactionDTO(
                null, productId, "IN", quantity, null
        );
        recordTransaction(transactionDTO);
    }

    @Override
    @Transactional
    public void removeStock(Long productId, int quantity) {
        InventoryTransactionDTO transactionDTO = new InventoryTransactionDTO(
                null, productId, "OUT", quantity, null
        );
        recordTransaction(transactionDTO);
    }

    @Override
    public List<InventoryTransactionDTO> getTransactionsForProduct(Long productId) {
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new BadRequestException(
                        HttpStatus.NOT_FOUND.value(),
                        "Product not found",
                        Collections.singletonMap("productId", "Product not found with ID: " + productId)
                ));
        return transactionRepository.findByProduct(product).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    @Override
    public List<String> getLowStockProducts() {
        return productRepository.findAll().stream()
                .filter(product -> product.getCurrentStock() <= product.getReorderLevel())
                .map(Product::getName)
                .collect(Collectors.toList());
    }

    private InventoryTransactionDTO convertToDTO(InventoryTransaction transaction) {
        InventoryTransactionDTO dto = new InventoryTransactionDTO();
        dto.setId(transaction.getId());
        dto.setProductId(transaction.getProduct().getId());
        dto.setTransactionType(transaction.getTransactionType());
        dto.setQuantity(transaction.getQuantity());
        dto.setTransactionDate(transaction.getTransactionDate());
        return dto;
    }

    @Scheduled(fixedRate = 60000)
    public void logLowStockProducts() {
        List<Product> lowStockProducts = productRepository.findAll().stream()
                .filter(product -> product.getCurrentStock() <= product.getReorderLevel())
                .collect(Collectors.toList());

        if (!lowStockProducts.isEmpty()) {
            logger.warn("--- LOW STOCK ALERT ---");
            lowStockProducts.forEach(product ->
                    logger.warn("Product: {}, Current Stock: {}, Reorder Level: {}",
                            product.getName(), product.getCurrentStock(), product.getReorderLevel())
            );
            logger.warn("-----------------------");
        } else {
            logger.info("No products currently at low stock levels.");
        }
    }
}