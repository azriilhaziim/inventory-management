package com.inventory.service.impl;

import com.inventory.dto.InventoryTransactionDTO;
import com.inventory.entity.InventoryTransaction;
import com.inventory.entity.Product;
import com.inventory.exception.BadRequestException;
import com.inventory.repository.InventoryTransactionRepository;
import com.inventory.repository.ProductRepository;
import com.inventory.service.interfaces.InventoryService;
import com.inventory.util.AddStockStrategy;
import com.inventory.util.InventoryOperationStrategy;
import com.inventory.util.RemoveStockStrategy;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;
import org.modelmapper.ModelMapper;
import org.springframework.test.util.ReflectionTestUtils;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class InventoryServiceTest {

    @Mock
    private ProductRepository productRepository;

    @Mock
    private InventoryTransactionRepository transactionRepository;

    @InjectMocks
    private InventoryServiceImpl inventoryService;

    @Spy
    private ModelMapper modelMapper = new ModelMapper();

    @Test
    void recordTransactionIn() {

        Map<String, InventoryOperationStrategy> strategies = Map.of(
                "IN", new AddStockStrategy(),
                "OUT", new RemoveStockStrategy()
        );
        ReflectionTestUtils.setField(inventoryService, "operationStrategies", strategies);


        Product product = new Product();
        product.setId(1L);
        product.setCurrentStock(10);

        InventoryTransaction transaction = new InventoryTransaction();
        transaction.setId(10L);
        transaction.setProduct(product);

        InventoryTransactionDTO transactionDTO = new InventoryTransactionDTO(null, 1L, "IN", 5, null);


        when(productRepository.findById(1L)).thenReturn(Optional.of(product));
        when(productRepository.save(any(Product.class))).thenReturn(product);
        when(transactionRepository.save(any(InventoryTransaction.class))).thenReturn(transaction);

        InventoryTransactionDTO result = inventoryService.recordTransaction(transactionDTO);


        assertNotNull(result);
        assertEquals(15, product.getCurrentStock()); // Stock should be updated
        verify(productRepository, times(1)).save(product);
        verify(transactionRepository, times(1)).save(any(InventoryTransaction.class));
    }

    @Test
    void recordTransactionOut() {
        // setup strategies map
        Map<String, InventoryOperationStrategy> strategies = Map.of(
                "IN", new AddStockStrategy(),
                "OUT", new RemoveStockStrategy()
        );
        ReflectionTestUtils.setField(inventoryService, "operationStrategies", strategies);

        // setup mock data
        Product product = new Product();
        product.setId(1L);
        product.setCurrentStock(10);

        InventoryTransaction transaction = new InventoryTransaction();
        transaction.setId(11L);
        transaction.setProduct(product);

        InventoryTransactionDTO transactionDTO = new InventoryTransactionDTO(null, 1L, "OUT", 3, null);

        // return transaction object with the product set
        when(productRepository.findById(1L)).thenReturn(Optional.of(product));
        when(productRepository.save(any(Product.class))).thenReturn(product);
        when(transactionRepository.save(any(InventoryTransaction.class))).thenReturn(transaction);

        InventoryTransactionDTO result = inventoryService.recordTransaction(transactionDTO);

        // assertions
        assertNotNull(result);
        assertEquals(7, product.getCurrentStock()); // stock should be updated
        verify(productRepository, times(1)).save(product);
        verify(transactionRepository, times(1)).save(any(InventoryTransaction.class));
    }

    @Test
    void getLowStockProducts() {
        Product lowStockProduct = new Product();
        lowStockProduct.setName("baju");
        lowStockProduct.setCurrentStock(2);
        lowStockProduct.setReorderLevel(5);
        when(productRepository.findAll()).thenReturn(Collections.singletonList(lowStockProduct));

        List<String> lowStockNames = inventoryService.getLowStockProducts();

        assertNotNull(lowStockNames);
        assertEquals(1, lowStockNames.size());
        assertEquals("baju", lowStockNames.get(0));
    }

    @Test
    void getTransactionsForProduct() {
        Product product = new Product();
        product.setId(1L);
        InventoryTransaction transaction = new InventoryTransaction();
        transaction.setId(10L);
        transaction.setProduct(product);
        transaction.setTransactionType("IN");
        transaction.setQuantity(10);

        when(productRepository.findById(1L)).thenReturn(Optional.of(product));
        when(transactionRepository.findByProduct(any(Product.class))).thenReturn(Collections.singletonList(transaction));

        List<InventoryTransactionDTO> transactions = inventoryService.getTransactionsForProduct(1L);

        assertNotNull(transactions);
        assertEquals(1, transactions.size());
        assertEquals(1L, transactions.get(0).getProductId());
        assertEquals("IN", transactions.get(0).getTransactionType());
    }
}