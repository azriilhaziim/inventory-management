package com.inventory.dto;

import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class SupplierDTO {
    private Long id;
    private String companyName;
    private String contactPerson;
    private String email;
    @Size(max = 15, message = "Contact number not exceed 15")
    private String phone;
}
