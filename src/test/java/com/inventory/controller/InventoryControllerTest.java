package com.inventory.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.inventory.dto.InventoryTransactionDTO;
import com.inventory.service.interfaces.InventoryService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import java.util.Collections;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(InventoryController.class)
class InventoryControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private InventoryService inventoryService;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void recordTransactionIn() throws Exception {
        InventoryTransactionDTO transactionDTO = new InventoryTransactionDTO(null, 1L, "IN", 10, null);
        when(inventoryService.recordTransaction(any(InventoryTransactionDTO.class)))
                .thenReturn(transactionDTO);

        mockMvc.perform(post("/api/inventory/transaction")
                        .with(user("admin").password("adminpass").roles("ADMIN"))
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(transactionDTO)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.quantity").value(10));
    }

    @Test
    void addStock() throws Exception {
        doNothing().when(inventoryService).addStock(anyLong(), anyInt());

        mockMvc.perform(post("/api/inventory/add-stock/1/10")
                        .with(user("admin").password("adminpass").roles("ADMIN"))
                        .with(csrf()))
                .andExpect(status().isOk());
    }

    @Test
    void removeStock() throws Exception {
        doNothing().when(inventoryService).removeStock(anyLong(), anyInt());

        mockMvc.perform(post("/api/inventory/remove-stock/1/5")
                        .with(user("admin").password("adminpass").roles("ADMIN"))
                        .with(csrf()))
                .andExpect(status().isOk());
    }

    @Test
    void getTransactionsForProduct() throws Exception {
        InventoryTransactionDTO transaction = new InventoryTransactionDTO(1L, 1L, "IN", 10, null);
        when(inventoryService.getTransactionsForProduct(1L)).thenReturn(Collections.singletonList(transaction));

        mockMvc.perform(get("/api/inventory/transactions/product/1")
                        .with(user("user").password("password").roles("USER")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].transactionType").value("IN"));
    }

    @Test
    void getLowStockProducts() throws Exception {
        when(inventoryService.getLowStockProducts()).thenReturn(Collections.singletonList("Pensil"));

        mockMvc.perform(get("/api/inventory/low-stock")
                        .with(user("user").password("password").roles("USER")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0]").value("Pensil"));
    }
}