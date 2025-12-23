package com.inventory.service.impl;

import com.inventory.dto.ProductDTO;
import com.inventory.entity.Category;
import com.inventory.entity.Product;
import com.inventory.entity.Supplier;
import com.inventory.exception.BadRequestException;
import com.inventory.repository.CategoryRepository;
import com.inventory.repository.ProductRepository;
import com.inventory.repository.SupplierRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ProductServiceTest {

    @Mock
    private ProductRepository productRepository;

    @Mock
    private CategoryRepository categoryRepository;

    @Mock
    private SupplierRepository supplierRepository;

    @InjectMocks
    private ProductServiceImpl productService;

    private Product createMockProduct() {
        Product product = new Product();
        product.setId(1L);
        product.setName("Pensil");
        product.setSku("PSL-101");
        product.setUnitPrice(12.00);
        product.setCurrentStock(10);
        product.setReorderLevel(5);
        product.setCategory(new Category(1L, "Stationary", null));
        product.setSupplier(new Supplier(1L, "Malaysia SDN BHD.", null, null, null));
        return product;
    }

    private ProductDTO createMockProductDTO() {
        return new ProductDTO(1L, "Pensil", "PSL-101", 12.00, 10, 5, 1L, 1L);
    }

    @Test
    void createProduct() {
        ProductDTO productDTO = createMockProductDTO();
        Product product = createMockProduct();
        when(categoryRepository.findById(anyLong())).thenReturn(Optional.of(product.getCategory()));
        when(supplierRepository.findById(anyLong())).thenReturn(Optional.of(product.getSupplier()));
        when(productRepository.save(any(Product.class))).thenReturn(product);

        ProductDTO createdProduct = productService.createProduct(productDTO);

        assertNotNull(createdProduct);
        assertEquals(1L, createdProduct.getId());
        verify(productRepository, times(1)).save(any(Product.class));
    }

    @Test
    void getProductById() {
        Product product = createMockProduct();
        when(productRepository.findById(1L)).thenReturn(Optional.of(product));

        ProductDTO foundProduct = productService.getProductById(1L);

        assertNotNull(foundProduct);
        assertEquals("PSL-101", foundProduct.getSku());
    }

    @Test
    void getProductById_NotFound() {
        when(productRepository.findById(1L)).thenReturn(Optional.empty());
        assertThrows(BadRequestException.class, () -> productService.getProductById(1L));
    }

    @Test
    void getAllProducts() {
        Product product = createMockProduct();
        Page<Product> productPage = new PageImpl<>(Collections.singletonList(product));
        when(productRepository.findAll(any(Pageable.class))).thenReturn(productPage);

        Page<ProductDTO> products = productService.getAllProducts(Pageable.unpaged());

        assertNotNull(products);
        assertEquals(1, products.getTotalElements());
        assertEquals("Pensil", products.getContent().get(0).getName());
    }

    @Test
    void updateProduct() {
        Product existingProduct = createMockProduct();
        ProductDTO updatedDTO = createMockProductDTO();
        updatedDTO.setName("Pensil 2b");
        Product updatedProduct = createMockProduct();
        updatedProduct.setName("Pensil 2b");

        when(productRepository.findById(1L)).thenReturn(Optional.of(existingProduct));
        when(categoryRepository.findById(anyLong())).thenReturn(Optional.of(existingProduct.getCategory()));
        when(supplierRepository.findById(anyLong())).thenReturn(Optional.of(existingProduct.getSupplier()));
        when(productRepository.save(any(Product.class))).thenReturn(updatedProduct);

        ProductDTO result = productService.updateProduct(1L, updatedDTO);

        assertNotNull(result);
        assertEquals("Pensil 2b", result.getName());
    }

    @Test
    void deleteProduct() {
        when(productRepository.existsById(1L)).thenReturn(true);
        doNothing().when(productRepository).deleteById(1L);

        assertDoesNotThrow(() -> productService.deleteProduct(1L));
        verify(productRepository, times(1)).deleteById(1L);
    }

    @Test
    void deleteProduct_NotFound() {
        when(productRepository.existsById(1L)).thenReturn(false);
        assertThrows(BadRequestException.class, () -> productService.deleteProduct(1L));
    }

    @Test
    void searchProductsByName() {
        Product product = createMockProduct();
        when(productRepository.findByNameContainingIgnoreCase("pen")).thenReturn(Collections.singletonList(product));

        List<ProductDTO> products = productService.searchProductsByName("pen");

        assertNotNull(products);
        assertEquals(1, products.size());
        assertEquals("Pensil", products.get(0).getName());
    }
}