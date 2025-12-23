package com.inventory.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.inventory.dto.SupplierDTO;
import com.inventory.service.interfaces.SupplierService;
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
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(SupplierController.class)
class SupplierControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private SupplierService supplierService;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void createSupplier() throws Exception {
        SupplierDTO supplierDTO = new SupplierDTO(1L, "Malaysia SDN BHD", null, null, null);
        when(supplierService.createSupplier(any(SupplierDTO.class))).thenReturn(supplierDTO);

        mockMvc.perform(post("/api/suppliers")
                        .with(user("admin").password("adminpass").roles("ADMIN"))
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(supplierDTO)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.companyName").value("Malaysia SDN BHD"));
    }

    @Test
    void getSupplierById() throws Exception {
        SupplierDTO supplierDTO = new SupplierDTO(1L, "Malaysia SDN BHD", null, null, null);
        when(supplierService.getSupplierById(1L)).thenReturn(supplierDTO);

        mockMvc.perform(get("/api/suppliers/1")
                        .with(user("user").password("password").roles("USER")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.companyName").value("Malaysia SDN BHD"));
    }

    @Test
    void getAllSuppliers() throws Exception {
        SupplierDTO supplierDTO = new SupplierDTO(1L, "Malaysia SDN BHD", null, null, null);
        when(supplierService.getAllSuppliers()).thenReturn(Collections.singletonList(supplierDTO));

        mockMvc.perform(get("/api/suppliers")
                        .with(user("user").password("password").roles("USER")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].companyName").value("Malaysia SDN BHD"));
    }

    @Test
    void updateSupplier() throws Exception {
        SupplierDTO updatedDTO = new SupplierDTO(1L, "Updated Malaysia SDN BHD", null, null, null);
        when(supplierService.updateSupplier(anyLong(), any(SupplierDTO.class))).thenReturn(updatedDTO);

        mockMvc.perform(put("/api/suppliers/1")
                        .with(user("admin").password("adminpass").roles("ADMIN"))
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updatedDTO)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.companyName").value("Updated Malaysia SDN BHD"));
    }

    @Test
    void deleteSupplier() throws Exception {
        doNothing().when(supplierService).deleteSupplier(1L);

        mockMvc.perform(delete("/api/suppliers/1")
                        .with(user("admin").password("adminpass").roles("ADMIN"))
                        .with(csrf()))
                .andExpect(status().isNoContent());
    }
}