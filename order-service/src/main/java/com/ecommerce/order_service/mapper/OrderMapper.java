package com.ecommerce.order_service.mapper;

import com.ecommerce.order_service.dto.*;
import com.ecommerce.order_service.model.Order;
import com.ecommerce.order_service.model.OrderLineItems;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface OrderMapper {

    Order toOrder(OrderRequestDTO requestDTO);

    OrderLineItems toOrderLineItems(OrderLineItemsRequestDTO itemsRequestDTO);

    OrderResponseDTO toOrderResponseDTO(Order order);

    OrderLineItemsResponseDTO toOrderLineItemsResponseDTO(OrderLineItems items);
}
