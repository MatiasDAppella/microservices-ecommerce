package com.ecommerce.notification_service.listener;

import com.ecommerce.notification_service.event.OrderCancelledEvent;
import com.ecommerce.notification_service.event.OrderConfirmedEvent;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitHandler;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RabbitListener(queues = "notification-queue")
public class OrderEventsListener {

    @RabbitHandler
    public void handle(OrderConfirmedEvent event) {
        log.info("Processing received OrderConfirmedEvent...");

        // Execute send email action here OR throw error in case of failure...
        log.info("Confirmation email sent to: {}", event.email());

        log.info("OrderConfirmedEvent has been successfully processed");
    }

    @RabbitHandler
    public void handle(OrderCancelledEvent event) {
        log.info("Processing received OrderCancelledEvent...");

        // Execute send email action here OR throw error in case of failure...
        log.info("Cancelled email sent to: {}, with reason: {}", event.email(), event.reason());

        log.info("OrderCancelledEvent has been successfully processed");
    }
}
