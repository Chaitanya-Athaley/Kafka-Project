package com.example.kafka.service;

import com.example.kafka.dto.OrderEvent;
import com.example.kafka.dto.OrderEventRequest;
import com.example.kafka.exception.KafkaProducerException;
import com.example.kafka.exception.OrderException;
import com.example.kafka.producer.OrderProducer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

@Service
public class OrderService {
    private static final Logger log = LoggerFactory.getLogger(OrderService.class);
    private final OrderProducer producer;

    public OrderService(OrderProducer producer) {
        this.producer = producer;
    }

    public OrderEvent createOrder(OrderEventRequest request) {
        try {
            log.info("Processing order creation for order ID: {}", request.getOrderId());
            
            // Validate request
            validateOrder(request);

            // Convert request to OrderEvent
            OrderEvent event = OrderEvent.fromRequest(request);
            event.setStatus("PENDING");
            
            // Send to Kafka
            producer.send(event);
            
            log.info("Order {} successfully queued for processing", event.getOrderId());
            return event;
        } catch (KafkaProducerException ex) {
            log.error("Failed to publish order {} to Kafka: {}", request.getOrderId(), ex.getMessage(), ex);
            throw ex;
        } catch (OrderException ex) {
            throw ex;
        } catch (Exception ex) {
            log.error("Failed to create order {}: {}", request.getOrderId(), ex.getMessage(), ex);
            throw new OrderException("Failed to process order: " + ex.getMessage(), ex);
        }
    }

    public void validateOrder(OrderEventRequest request) throws OrderException {
        if (request.getOrderId() == null || request.getOrderId().isBlank()) {
            throw new OrderException("Order ID is required");
        }
        if (request.getQuantity() == null || request.getQuantity() <= 0) {
            throw new OrderException("Quantity must be greater than 0");
        }
    }
}