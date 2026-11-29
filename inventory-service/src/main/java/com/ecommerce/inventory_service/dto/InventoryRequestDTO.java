package com.ecommerce.inventory_service.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;

public record InventoryRequestDTO(

        @NotBlank(message = "SKU cannot be empty")
        String sku,

        @NotNull(message = "Quantity cannot be empty")
        @PositiveOrZero(message = "Quantity must be greater than or equal to 0")
        Integer quantity
) {
}
