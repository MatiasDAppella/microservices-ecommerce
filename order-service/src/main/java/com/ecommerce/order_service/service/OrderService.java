package com.ecommerce.order_service.service;

import com.ecommerce.order_service.dto.OrderRequestDTO;
import com.ecommerce.order_service.dto.OrderResponseDTO;
import com.ecommerce.order_service.enums.OrderStatus;

import java.util.List;

public interface OrderService {

    OrderResponseDTO placeOrder(OrderRequestDTO requestDTO, String userId);

    List<OrderResponseDTO> getOrders(String userId, boolean isAdmin);

    OrderResponseDTO getOrderById(Long id);

    void deleteOrder(Long id);

    void updateOrderStatus(String orderNumber, OrderStatus status);
}
