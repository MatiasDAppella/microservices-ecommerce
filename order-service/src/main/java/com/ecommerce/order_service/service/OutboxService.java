package com.ecommerce.order_service.service;

import com.ecommerce.order_service.event.OrderPlacedEvent;
import com.ecommerce.order_service.model.OutboxEvent;

import java.util.List;

public interface OutboxService {

    void save(OrderPlacedEvent event, boolean isProcessed);

    void markAsProcessed(Long id);

    List<OutboxEvent> getPendingEvents();
}
