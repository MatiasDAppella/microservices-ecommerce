package com.ecommerce.order_service.dto;

import com.ecommerce.order_service.enums.OrderStatus;

import java.util.List;

public record OrderResponseDTO(
        Long id,
        String orderNumber,
        List<OrderLineItemsResponseDTO> items,
        OrderStatus status
) {
}
