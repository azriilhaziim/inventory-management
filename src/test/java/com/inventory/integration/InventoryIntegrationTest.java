package com.inventory.integration;

import com.inventory.dto.CategoryDTO;
import com.inventory.dto.InventoryTransactionDTO;
import com.inventory.dto.ProductDTO;
import com.inventory.dto.SupplierDTO;
import com.inventory.repository.CategoryRepository;
import com.inventory.repository.ProductRepository;
import com.inventory.repository.SupplierRepository;
import com.inventory.service.interfaces.CategoryService;
import com.inventory.service.interfaces.InventoryService;
import com.inventory.service.interfaces.ProductService;
import com.inventory.service.interfaces.SupplierService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@DirtiesContext(classMode = DirtiesContext.ClassMode.BEFORE_EACH_TEST_METHOD)
class InventoryIntegrationTest {

    @Autowired
    private ProductService productService;

    @Autowired
    private CategoryService categoryService;

    @Autowired
    private SupplierService supplierService;

    @Autowired
    private InventoryService inventoryService;

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private CategoryRepository categoryRepository;

    @Autowired
    private SupplierRepository supplierRepository;

    private CategoryDTO createdCategory;
    private SupplierDTO createdSupplier;

    @BeforeEach
    void setup() {
        // dependencies before each test
        CategoryDTO categoryDTO = new CategoryDTO(null, "Stationary", "Alat tulis");
        createdCategory = categoryService.createCategory(categoryDTO);

        SupplierDTO supplierDTO = new SupplierDTO(null, "Malaysia SDN BHD", "Abu Yusof", "abu@malaysia.com", "1234567890");
        createdSupplier = supplierService.createSupplier(supplierDTO);
    }

    @Test
    @Transactional
    void manageProduct() {
        // Test Create
        ProductDTO productDTO = new ProductDTO(null, "Pensil", "PSL-101", 12.00, 10, 5, createdCategory.getId(), createdSupplier.getId());
        ProductDTO createdProduct = productService.createProduct(productDTO);
        assertNotNull(createdProduct.getId());

        // Test Read
        ProductDTO foundProduct = productService.getProductById(createdProduct.getId());
        assertEquals("Pensil", foundProduct.getName());

        // Test Update
        foundProduct.setName("Pensil 2b");
        ProductDTO updatedProduct = productService.updateProduct(foundProduct.getId(), foundProduct);
        assertEquals("Pensil 2b", updatedProduct.getName());

        // Test Delete
        productService.deleteProduct(updatedProduct.getId());
        assertThrows(com.inventory.exception.BadRequestException.class, () -> productService.getProductById(updatedProduct.getId()));
    }

    @Test
    @Transactional
    void manageInventoryTransactions() {
        ProductDTO productDTO = new ProductDTO(null, "Pensil", "PSL-101", 12.00, 10, 5, createdCategory.getId(), createdSupplier.getId());
        ProductDTO createdProduct = productService.createProduct(productDTO);

        // perform out transaction using the service
        inventoryService.removeStock(createdProduct.getId(), 4);
        assertEquals(6, productRepository.findById(createdProduct.getId()).get().getCurrentStock());

        // perform in
        inventoryService.addStock(createdProduct.getId(), 10);
        assertEquals(16, productRepository.findById(createdProduct.getId()).get().getCurrentStock());
    }

    @Test
    @Transactional
    void manageCategory() {
        CategoryDTO categoryToUpdate = new CategoryDTO(null, "Stationary", "Alat tulis");
        CategoryDTO createdCategory = categoryService.createCategory(categoryToUpdate);
        createdCategory.setName("Updated Stationary");
        CategoryDTO updatedCategory = categoryService.updateCategory(createdCategory.getId(), createdCategory);
        assertEquals("Updated Stationary", updatedCategory.getName());

        categoryService.deleteCategory(updatedCategory.getId());
        assertFalse(categoryRepository.existsById(updatedCategory.getId()));
    }

    @Test
    @Transactional
    void manageSupplier() {
        SupplierDTO supplierToUpdate = new SupplierDTO(null, "Malaysia SDN BHD", "Abu Yusof", "abu@malaysia.com", "0987654321");
        SupplierDTO createdSupplier = supplierService.createSupplier(supplierToUpdate);
        createdSupplier.setCompanyName("Updated Malaysia SDN BHD");
        SupplierDTO updatedSupplier = supplierService.updateSupplier(createdSupplier.getId(), createdSupplier);
        assertEquals("Updated Malaysia SDN BHD", updatedSupplier.getCompanyName());

        supplierService.deleteSupplier(updatedSupplier.getId());
        assertFalse(supplierRepository.existsById(updatedSupplier.getId()));
    }

    @Test
    @Transactional
    void getTransactionsForProduct() {
        ProductDTO productDTO = new ProductDTO(null, "Kerusi", "KRS-101", 10.00, 100, 50, createdCategory.getId(), createdSupplier.getId());
        ProductDTO createdProduct = productService.createProduct(productDTO);

        // record a transaction
        InventoryTransactionDTO transactionDTO = new InventoryTransactionDTO(null, createdProduct.getId(), "IN", 10, null);
        inventoryService.recordTransaction(transactionDTO);

        // get transactions for the product
        List<InventoryTransactionDTO> transactions = inventoryService.getTransactionsForProduct(createdProduct.getId());
        assertEquals(1, transactions.size());
        assertEquals("IN", transactions.get(0).getTransactionType());
    }
}