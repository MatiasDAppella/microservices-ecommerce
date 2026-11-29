package com.ecommerce.notification_service.configuration;

import com.ecommerce.notification_service.event.OrderCancelledEvent;
import com.ecommerce.notification_service.event.OrderConfirmedEvent;
import org.springframework.amqp.core.*;
import org.springframework.amqp.support.converter.DefaultClassMapper;
import org.springframework.amqp.support.converter.JacksonJsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.HashMap;
import java.util.Map;

@Configuration
public class RabbitMQConfiguration {

    @Bean
    public MessageConverter messageConverter() {
        var converter = new JacksonJsonMessageConverter();
        var classMapper = new DefaultClassMapper();

        // Allow trust all our event packages
        classMapper.setTrustedPackages("*");

        Map<String, Class<?>> idClassMapping = new HashMap<>();
        idClassMapping.put("com.ecommerce.inventory_service.event.OrderConfirmedEvent", OrderConfirmedEvent.class);
        idClassMapping.put("com.ecommerce.inventory_service.event.OrderCancelledEvent", OrderCancelledEvent.class);

        classMapper.setIdClassMapping(idClassMapping);
        converter.setClassMapper(classMapper);

        return converter;
    }

    @Bean
    public Queue notificationQueue() {
        return QueueBuilder
                .durable("notification-queue")
                .withArgument("x-dead-letter-exchange", "dead-letters")
                .withArgument("x-dead-letter-routing-key", "notification.dead")
                .build();
    }

    @Bean
    public TopicExchange orderEventExchange() {
        return new TopicExchange("order-events");
    }

    @Bean
    public Binding confirmedBinding(Queue notificationQueue, TopicExchange orderEventExchange) {
        return BindingBuilder.bind(notificationQueue).to(orderEventExchange).with("order.confirmed");
    }

    @Bean
    public Binding cancelledBinding(Queue notificationQueue, TopicExchange orderEventExchange) {
        return BindingBuilder.bind(notificationQueue).to(orderEventExchange).with("order.cancelled");
    }

    /* --- DEAD LETTERS --- */
    @Bean
    public DirectExchange deadLetterExchange() {
        return new DirectExchange("dead-letters");
    }

    @Bean
    public Queue deadLetterQueue() {
        return new Queue("dead-letters-queue", true);
    }

    @Bean
    public Binding deadLetterBinding(Queue deadLetterQueue, DirectExchange deadLetterExchange) {
        return BindingBuilder.bind(deadLetterQueue).to(deadLetterExchange).with("notification.dead");
    }
}
