package com.inventory.service.impl;

import com.inventory.dto.SupplierDTO;
import com.inventory.entity.Supplier;
import com.inventory.exception.BadRequestException;
import com.inventory.repository.SupplierRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class SupplierServiceTest {

    @Mock
    private SupplierRepository supplierRepository;

    @InjectMocks
    private SupplierServiceImpl supplierService;

    @Test
    void createSupplier() {
        SupplierDTO supplierDTO = new SupplierDTO(null, "Malaysia SDN BHD", "Abu Yusof", "abu@malaysia.com", "1234567890");
        Supplier supplier = new Supplier(1L, "Malaysia SDN BHD", "Abu Yusof", "abu@malaysia.com", "1234567890");
        when(supplierRepository.save(any(Supplier.class))).thenReturn(supplier);

        SupplierDTO createdSupplier = supplierService.createSupplier(supplierDTO);

        assertNotNull(createdSupplier);
        assertEquals(1L, createdSupplier.getId());
        verify(supplierRepository, times(1)).save(any(Supplier.class));
    }

    @Test
    void getSupplierById() {
        Supplier supplier = new Supplier(1L, "Malaysia SDN BHD", "Abu Yusof", "abu@malaysia.com", "1234567890");
        when(supplierRepository.findById(1L)).thenReturn(Optional.of(supplier));

        SupplierDTO foundSupplier = supplierService.getSupplierById(1L);

        assertNotNull(foundSupplier);
        assertEquals("Malaysia SDN BHD", foundSupplier.getCompanyName());
    }

    @Test
    void getSupplierById_NotFound() {
        when(supplierRepository.findById(1L)).thenReturn(Optional.empty());
        assertThrows(BadRequestException.class, () -> supplierService.getSupplierById(1L));
    }

    @Test
    void getAllSuppliers() {
        Supplier supplier = new Supplier(1L, "Malaysia SDN BHD", "Abu Yusof", "abu@malaysia.com", "1234567890");
        when(supplierRepository.findAll()).thenReturn(Collections.singletonList(supplier));

        List<SupplierDTO> suppliers = supplierService.getAllSuppliers();

        assertNotNull(suppliers);
        assertEquals(1, suppliers.size());
        assertEquals("Malaysia SDN BHD", suppliers.get(0).getCompanyName());
    }

    @Test
    void updateSupplier() {
        Supplier existingSupplier = new Supplier(1L, "Malaysia SDN BHD", "Abu Yusof", "abu@malaysia.com", "1234567890");
        SupplierDTO updatedDTO = new SupplierDTO(1L, "Updated Malaysia SDN BHD", "Sayaf Abu", "sayaf@malaysia.com", "0987654321");
        Supplier updatedSupplier = new Supplier(1L, "Updated Malaysia SDN BHD", "Sayaf Abu", "sayaf@malaysia.com", "0987654321");

        when(supplierRepository.findById(1L)).thenReturn(Optional.of(existingSupplier));
        when(supplierRepository.save(any(Supplier.class))).thenReturn(updatedSupplier);

        SupplierDTO result = supplierService.updateSupplier(1L, updatedDTO);

        assertNotNull(result);
        assertEquals("Updated Malaysia SDN BHD", result.getCompanyName());
    }

    @Test
    void deleteSupplier() {
        when(supplierRepository.existsById(1L)).thenReturn(true);
        doNothing().when(supplierRepository).deleteById(1L);

        assertDoesNotThrow(() -> supplierService.deleteSupplier(1L));
        verify(supplierRepository, times(1)).deleteById(1L);
    }

    @Test
    void deleteSupplier_NotFound() {
        when(supplierRepository.existsById(1L)).thenReturn(false);
        assertThrows(BadRequestException.class, () -> supplierService.deleteSupplier(1L));
    }
}