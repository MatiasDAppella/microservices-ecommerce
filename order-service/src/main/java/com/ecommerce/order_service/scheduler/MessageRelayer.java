package com.ecommerce.order_service.scheduler;

import com.ecommerce.order_service.event.OrderPlacedEvent;
import com.ecommerce.order_service.model.OutboxEvent;
import com.ecommerce.order_service.service.OutboxService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.AmqpException;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.ObjectMapper;

import java.util.List;

@Slf4j
@Component
@RequiredArgsConstructor
public class MessageRelayer {

    private final RabbitTemplate rabbitTemplate;
    private final OutboxService outboxService;
    private final ObjectMapper objectMapper;

    @Scheduled(fixedDelay = 10000)
    public void relayMessage() {
        List<OutboxEvent> outboxEvents = outboxService.getPendingEvents();
        if (outboxEvents.isEmpty()) return;

        log.info("Sending {} relay message(s)...", outboxEvents.size());

        for (OutboxEvent event : outboxEvents) {
            try {
                var originalEvent = objectMapper.readValue(event.getPayload(), OrderPlacedEvent.class);
                rabbitTemplate.convertAndSend("order-events", "order.placed", originalEvent);
                outboxService.markAsProcessed(event.getId());

                log.info("Dispatched event to RabbitMQ for the order: {}", originalEvent.orderNumber());

            } catch (JacksonException e) {
                log.error("Failed to deserialize OrderPlacedEvent for order: {}", event.getAggregateId(), e);

            } catch (AmqpException e) {
                log.error("Failed dispatching retry to RabbitMQ for order: {}. Message: {}", event.getAggregateId(), e.getMessage(), e);
            }
        }
    }
}
