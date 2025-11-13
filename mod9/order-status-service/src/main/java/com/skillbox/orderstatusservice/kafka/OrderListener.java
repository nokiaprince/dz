package com.skillbox.orderstatusservice.kafka;

import com.skillbox.kafka.events.OrderEvent;
import com.skillbox.kafka.events.OrderStatusEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.stereotype.Component;

import java.time.Instant;

@Component
public class OrderListener {

    private static final Logger log = LoggerFactory.getLogger(OrderListener.class);

    private final KafkaTemplate<String, Object> kafkaTemplate;
    private final String orderStatusTopic;

    public OrderListener(KafkaTemplate<String, Object> kafkaTemplate,
                         @Value("${app.topics.order-status}") String orderStatusTopic) {
        this.kafkaTemplate = kafkaTemplate;
        this.orderStatusTopic = orderStatusTopic;
    }

    @KafkaListener(topics = "${app.topics.order}", groupId = "order-status-service")
    public void onMessage(@Payload OrderEvent event) {
        log.info("Processing order event: product={}, quantity={}", event.getProduct(), event.getQuantity());
        OrderStatusEvent status = new OrderStatusEvent("CREATED", Instant.now());
        kafkaTemplate.send(orderStatusTopic, event.getProduct(), status);
    }
}
