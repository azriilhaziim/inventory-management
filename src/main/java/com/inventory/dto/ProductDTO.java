//package com.inventory.dto;
//
//import lombok.AllArgsConstructor;
//import lombok.Data;
//import lombok.NoArgsConstructor;
//
//@Data
//@NoArgsConstructor
//@AllArgsConstructor
//public class ProductDTO {
//    private Long id;
//    private String name;
//    private String sku;
//    private Double unitPrice;
//    private Integer currentStock;
//    private Integer reorderLevel;
//    private Long categoryId;
//    private Long supplierId;
//
//}

package com.inventory.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ProductDTO {
    private Long id;
    @NotBlank(message = "Product name is required")
    private String name;
    @NotBlank(message = "SKU is required")
    private String sku;
    @NotNull(message = "Unit price is required")
    @Min(value = 0, message = "Unit price must be positive")
    private Double unitPrice;
    @NotNull(message = "Current stock is required")
    @Min(value = 0, message = "Current stock cannot be negative")
    private Integer currentStock;
    @NotNull(message = "Reorder level is required")
    @Min(value = 0, message = "Reorder level cannot be negative")
    private Integer reorderLevel;
    private Long categoryId;
    private Long supplierId;
}
