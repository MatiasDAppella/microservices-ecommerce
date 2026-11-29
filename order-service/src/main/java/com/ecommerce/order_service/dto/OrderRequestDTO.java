package com.ecommerce.order_service.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;

import java.util.List;

public record OrderRequestDTO(

        @Valid @NotEmpty(message = "Order must contain at least 1 item")
        List<OrderLineItemsRequestDTO> items,

        @NotBlank(message = "An email is required")
        @Email(message = "Invalid format")
        String email
) {
}
