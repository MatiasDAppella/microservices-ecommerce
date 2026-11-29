package com.ecommerce.inventory_service.listener;

import com.ecommerce.inventory_service.event.OrderCancelledEvent;
import com.ecommerce.inventory_service.event.OrderConfirmedEvent;
import com.ecommerce.inventory_service.event.OrderPlacedEvent;
import com.ecommerce.inventory_service.service.InventoryService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class OrderEventsListener {

    private final InventoryService inventoryService;
    private final RabbitTemplate rabbitTemplate;

    @RabbitListener(queues = "inventory-queue")
    public void handleEvent(OrderPlacedEvent event) {
        log.info("Processing received OrderPlacedEvent...");

        try {
            boolean allProductsInStock = event.items().stream().allMatch(this::inStock);

            if (!allProductsInStock) {
                cancelOrder(event, "Insufficient stock, the order has been cancelled");
                return;
            }

            event.items().forEach(item ->
               inventoryService.reduceStock(item.sku(), item.quantity())
            );

            log.info("Stock has been reduced for order {}", event.orderNumber());
            OrderConfirmedEvent confirmedEvent = new OrderConfirmedEvent(event.orderNumber(), event.email());
            rabbitTemplate.convertAndSend("order-events", "order.confirmed", confirmedEvent);

        } catch (Exception e) {
            log.error("Error occurred while processing order {}", event.orderNumber(), e);
            cancelOrder(event, String.format("Error while processing order %s", event.orderNumber()));
        }

        log.info("OrderPlacedEvent has been successfully processed");
    }

    private boolean inStock(OrderPlacedEvent.OrderItemEvent item) {
        return inventoryService.isInStock(item.sku(), item.quantity());
    }

    private void cancelOrder(OrderPlacedEvent event, String reason) {
        OrderCancelledEvent cancelledEvent = new OrderCancelledEvent(event.orderNumber(), event.email(), reason);
        rabbitTemplate.convertAndSend("order-events", "order.cancelled", cancelledEvent);
    }
}
