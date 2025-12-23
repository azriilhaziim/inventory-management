package com.inventory.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.inventory.dto.ProductDTO;
import com.inventory.service.interfaces.ProductService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.data.domain.PageImpl;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import java.util.Collections;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(ProductController.class)
class ProductControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private ProductService productService;

    @Autowired
    private ObjectMapper objectMapper;

    private ProductDTO createMockProductDTO() {
        return new ProductDTO(1L, "Pensil", "PSL-101", 12.00, 10, 5, 1L, 1L);
    }

    @Test
    void createProduct() throws Exception {
        ProductDTO productDTO = createMockProductDTO();
        when(productService.createProduct(any(ProductDTO.class))).thenReturn(productDTO);

        mockMvc.perform(post("/api/products")
                        .with(user("admin").password("adminpass").roles("ADMIN"))
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(productDTO)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.name").value("Pensil"));
    }

    @Test
    void getProductById() throws Exception {
        ProductDTO productDTO = createMockProductDTO();
        when(productService.getProductById(1L)).thenReturn(productDTO);

        mockMvc.perform(get("/api/products/1")
                        .with(user("user").password("password").roles("USER")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Pensil"));
    }

    @Test
    void getAllProducts() throws Exception {
        ProductDTO productDTO = createMockProductDTO();
        when(productService.getAllProducts(any())).thenReturn(new PageImpl<>(Collections.singletonList(productDTO)));

        mockMvc.perform(get("/api/products")
                        .with(user("user").password("password").roles("USER")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].name").value("Pensil"));
    }

    @Test
    void updateProduct() throws Exception {
        ProductDTO updatedDTO = createMockProductDTO();
        updatedDTO.setName("Pensil 2b");
        when(productService.updateProduct(anyLong(), any(ProductDTO.class))).thenReturn(updatedDTO);

        mockMvc.perform(put("/api/products/1")
                        .with(user("admin").password("adminpass").roles("ADMIN"))
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updatedDTO)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Pensil 2b"));
    }

    @Test
    void deleteProduct() throws Exception {
        doNothing().when(productService).deleteProduct(1L);

        mockMvc.perform(delete("/api/products/1")
                        .with(user("admin").password("adminpass").roles("ADMIN"))
                        .with(csrf()))
                .andExpect(status().isNoContent());
    }

    @Test
    void searchProductsByName() throws Exception {
        ProductDTO productDTO = createMockProductDTO();
        when(productService.searchProductsByName("Pensil")).thenReturn(Collections.singletonList(productDTO));

        mockMvc.perform(get("/api/products/search")
                        .with(user("user").password("password").roles("USER"))
                        .param("name", "Pensil"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].name").value("Pensil"));
    }
}