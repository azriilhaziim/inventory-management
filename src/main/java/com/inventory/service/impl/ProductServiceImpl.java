package com.inventory.service.impl;

import com.inventory.dto.ProductDTO;
import com.inventory.entity.Product;
import com.inventory.repository.CategoryRepository;
import com.inventory.repository.ProductRepository;
import com.inventory.repository.SupplierRepository;
import com.inventory.service.interfaces.ProductService;
import com.inventory.exception.BadRequestException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class ProductServiceImpl implements ProductService {

    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;
    private final SupplierRepository supplierRepository;

    public ProductServiceImpl(ProductRepository productRepository,
                              CategoryRepository categoryRepository,
                              SupplierRepository supplierRepository) {
        this.productRepository = productRepository;
        this.categoryRepository = categoryRepository;
        this.supplierRepository = supplierRepository;
    }

    @Override
    @Transactional
    public ProductDTO createProduct(ProductDTO productDTO) {
        Product product = convertToEntity(productDTO);
        Product savedProduct = productRepository.save(product);
        return convertToDTO(savedProduct);
    }

    @Override
    public ProductDTO getProductById(Long id) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new BadRequestException(
                        HttpStatus.NOT_FOUND.value(),
                        "Product not found",
                        Collections.singletonMap("productId", "Product not found with ID: " + id)
                ));
        return convertToDTO(product);
    }

    @Override
    public Page<ProductDTO> getAllProducts(Pageable pageable) {
        return productRepository.findAll(pageable)
                .map(this::convertToDTO);
    }

    @Override
    @Transactional
    public ProductDTO updateProduct(Long id, ProductDTO productDTO) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new BadRequestException(
                        HttpStatus.NOT_FOUND.value(),
                        "Product not found",
                        Collections.singletonMap("productId", "Product not found with ID: " + id)
                ));

        product.setName(productDTO.getName());
        product.setSku(productDTO.getSku());
        product.setUnitPrice(productDTO.getUnitPrice());
        product.setReorderLevel(productDTO.getReorderLevel());
        product.setCategory(categoryRepository.findById(productDTO.getCategoryId()).orElse(null));
        product.setSupplier(supplierRepository.findById(productDTO.getSupplierId()).orElse(null));

        Product updatedProduct = productRepository.save(product);
        return convertToDTO(updatedProduct);
    }

    @Override
    @Transactional
    public void deleteProduct(Long id) {
        if (!productRepository.existsById(id)) {
            throw new BadRequestException(
                    HttpStatus.NOT_FOUND.value(),
                    "Product not found",
                    Collections.singletonMap("productId", "Product not found with ID: " + id)
            );
        }
        productRepository.deleteById(id);
    }

    @Override
    public List<ProductDTO> searchProductsByName(String name) {
        return productRepository.findByNameContainingIgnoreCase(name).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    private ProductDTO convertToDTO(Product product) {
        ProductDTO dto = new ProductDTO();
        dto.setId(product.getId());
        dto.setName(product.getName());
        dto.setSku(product.getSku());
        dto.setUnitPrice(product.getUnitPrice());
        dto.setCurrentStock(product.getCurrentStock());
        dto.setReorderLevel(product.getReorderLevel());
        if (product.getCategory() != null) {
            dto.setCategoryId(product.getCategory().getId());
        }
        if (product.getSupplier() != null) {
            dto.setSupplierId(product.getSupplier().getId());
        }
        return dto;
    }

    private Product convertToEntity(ProductDTO productDTO) {
        Product product = new Product();
        product.setId(productDTO.getId());
        product.setName(productDTO.getName());
        product.setSku(productDTO.getSku());
        product.setUnitPrice(productDTO.getUnitPrice());
        product.setCurrentStock(productDTO.getCurrentStock() != null ? productDTO.getCurrentStock() : 0);
        product.setReorderLevel(productDTO.getReorderLevel() != null ? productDTO.getReorderLevel() : 0);
        product.setCategory(categoryRepository.findById(productDTO.getCategoryId()).orElse(null));
        product.setSupplier(supplierRepository.findById(productDTO.getSupplierId()).orElse(null));
        return product;
    }
}