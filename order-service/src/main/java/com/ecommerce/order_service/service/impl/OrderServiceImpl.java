package com.ecommerce.order_service.service.impl;

import com.ecommerce.order_service.configuration.RabbitMQConfiguration;
import com.ecommerce.order_service.dto.OrderRequestDTO;
import com.ecommerce.order_service.dto.OrderResponseDTO;
import com.ecommerce.order_service.enums.OrderStatus;
import com.ecommerce.order_service.event.OrderPlacedEvent;
import com.ecommerce.order_service.exception.ResourceNotAvailableException;
import com.ecommerce.order_service.exception.ResourceNotFoundException;
import com.ecommerce.order_service.mapper.OrderMapper;
import com.ecommerce.order_service.model.Order;
import com.ecommerce.order_service.repository.OrderRepository;
import com.ecommerce.order_service.service.OrderService;
import com.ecommerce.order_service.service.OutboxService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.context.config.annotation.RefreshScope;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
@RefreshScope
public class OrderServiceImpl implements OrderService {

    private final OrderRepository repository;
    private final OrderMapper mapper;
    private final RabbitTemplate rabbitTemplate;
    private final OutboxService outboxService;

    @Value("${app.orders-enabled:true}")
    private boolean ordersEnabled;

    @SuppressWarnings("unused")
    public OrderResponseDTO fallbackMethod(OrderRequestDTO r, String u, Throwable throwable) {
        log.error("Circuit breaker enabled. Caused by: {}", throwable.getMessage());
        throw new ResourceNotAvailableException("Inventory service not responds. Try again later.");
    }

    @Override
    @Transactional
    public OrderResponseDTO placeOrder(OrderRequestDTO requestDTO, String userId) {
        if (!ordersEnabled) {
            log.warn("Order rejected. Service is disabled by configuration");
            throw new ResourceNotAvailableException("Order", "creation");
        }

        log.info("Creating new order...");
        Order order = mapper.toOrder(requestDTO);
        order.setOrderNumber(UUID.randomUUID().toString());
        order.setUserId(userId);
        order.setStatus(OrderStatus.PLACED);

        Order savedOrder = repository.save(order);
        log.info("Created order with id: {}", savedOrder.getId());

        List<OrderPlacedEvent.OrderItemEvent> orderItems = order.getItems().stream()
                .map(item -> new OrderPlacedEvent.OrderItemEvent(
                   item.getSku(),
                   item.getPrice().toString(),
                   item.getQuantity()
                )).toList();

        OrderPlacedEvent event = new OrderPlacedEvent(
                savedOrder.getOrderNumber(),
                requestDTO.email(),
                orderItems
        );

        boolean sentToRabbitMQ = false;
        try {
            rabbitTemplate.convertAndSend("order-events", "order.placed", event);
            log.info("Dispatched event to RabbitMQ for the order: {}", savedOrder.getOrderNumber());
            sentToRabbitMQ = true;

        } catch (Exception e) {
            log.warn("Failed dispatching to RabbitMQ, pending OutboxEvent for order: {}", savedOrder.getOrderNumber());
        }

        outboxService.save(event, sentToRabbitMQ);
        return mapper.toOrderResponseDTO(savedOrder);
    }

    @Override
    @Transactional(readOnly = true)
    public List<OrderResponseDTO> getOrders(String userId, boolean isAdmin) {
        List<Order> orders = (isAdmin)
                ? repository.findAll()
                : repository.findByUserId(userId);

        return orders.stream().map(mapper::toOrderResponseDTO).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public OrderResponseDTO getOrderById(Long id) {
        Order order = repository.findById(id).orElseThrow(
                () -> new ResourceNotFoundException("Order", "id", id.toString())
        );
        return mapper.toOrderResponseDTO(order);
    }

    @Override
    @Transactional
    public void deleteOrder(Long id) {
        if (!repository.existsById(id)) {
            throw new ResourceNotFoundException("Order", "id", id.toString());
        }
        repository.deleteById(id);
        log.info("Deleted order with id: {}", id);
    }

    @Override
    @Transactional
    public void updateOrderStatus(String orderNumber, OrderStatus status) {
        Order order = repository.findByOrderNumber(orderNumber).orElseThrow(
                () -> new ResourceNotFoundException("Order", "orderNumber", orderNumber)
        );
        order.setStatus(status);
        repository.save(order);
        log.info("Updated order with orderNumber: {}", order.getOrderNumber());
    }
}
