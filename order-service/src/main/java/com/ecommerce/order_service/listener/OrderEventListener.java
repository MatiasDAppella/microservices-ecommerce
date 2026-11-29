package com.ecommerce.order_service.listener;

import com.ecommerce.order_service.enums.OrderStatus;
import com.ecommerce.order_service.event.OrderCancelledEvent;
import com.ecommerce.order_service.event.OrderConfirmedEvent;
import com.ecommerce.order_service.service.OrderService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class OrderEventListener {

    private final OrderService orderService;

    @RabbitListener(queues = "order-confirmed-queue")
    public void handle(OrderConfirmedEvent event) {
        orderService.updateOrderStatus(event.orderNumber(), OrderStatus.CONFIRMED);
    }

    @RabbitListener(queues = "order-cancelled-queue")
    public void handle(OrderCancelledEvent event) {
        orderService.updateOrderStatus(event.orderNumber(), OrderStatus.CANCELLED);
    }
}
