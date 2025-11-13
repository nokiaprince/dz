package com.skillbox.orderservice.web;

import com.skillbox.kafka.events.OrderEvent;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;

@RestController
@RequestMapping("/orders")
@Validated
public class OrderController {

    private final KafkaTemplate<String, Object> kafkaTemplate;
    private final String orderTopic;

    public OrderController(KafkaTemplate<String, Object> kafkaTemplate,
                           @Value("${app.topics.order}") String orderTopic) {
        this.kafkaTemplate = kafkaTemplate;
        this.orderTopic = orderTopic;
    }

    public static class OrderRequest {
        @NotBlank
        public String product;
        @Min(1)
        public Integer quantity;
    }

    @PostMapping
    public ResponseEntity<Void> create(@Valid @RequestBody OrderRequest req) {
        OrderEvent event = new OrderEvent(req.product, req.quantity);
        // Use product as key for partitioning consistency
        kafkaTemplate.send(orderTopic, req.product, event);
        return ResponseEntity.accepted().build();
    }
}
