package com.ecommerce.order_service.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;

public record OrderLineItemsRequestDTO(

        @NotBlank(message = "SKU cannot be empty")
        String sku,

        @NotNull(message = "Price cannot be empty")
        @DecimalMin(value = "0.0", inclusive = false)
        BigDecimal price,

        @NotNull(message = "Quantity cannot be empty")
        @Positive(message = "Quantity must be greater than 0")
        Integer quantity
) {
}
