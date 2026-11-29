package com.ecommerce.order_service.dto;

import java.math.BigDecimal;

public record OrderLineItemsResponseDTO(
        Long id,
        String sku,
        BigDecimal price,
        Integer quantity
) {
}
