package com.example.kafka.consumer;

import com.example.kafka.dto.OrderEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.messaging.handler.annotation.Header;
import org.springframework.stereotype.Component;

@Component
public class OrderConsumer {
    private static final Logger log = LoggerFactory.getLogger(OrderConsumer.class);

    @KafkaListener(
            topics = "${app.kafka.topics.orders:order-events}",
            groupId = "${spring.kafka.consumer.group-id:order-group}")
    public void listen(OrderEvent event,
                       @Header("kafka_receivedPartitionId") int partition,
                       @Header("kafka_offset") long offset) {
        try {
            log.info("Received order {} from partition={} offset={} | Details: product={}, quantity={}, status={}", 
                event.getOrderId(), partition, offset, event.getProduct(), event.getQuantity(), event.getStatus());
            
            // Add business logic here
            processOrder(event);
        } catch (Exception ex) {
            log.error("Error processing order {} at partition={} offset={}: {}", 
                event.getOrderId(), partition, offset, ex.getMessage(), ex);
            // Could send to DLQ here if needed
            throw ex;
        }
    }

    @KafkaListener(
            topics = "${app.kafka.topics.order-dlq:order-events-dlq}",
            groupId = "${app.kafka.consumer.dlq-group-id:order-dlq-group}")
    public void listenDLQ(OrderEvent event,
                          @Header("kafka_receivedPartitionId") int partition,
                          @Header("kafka_offset") long offset) {
        log.error("DLQ: Processing failed order {} from partition={} offset={}", 
            event.getOrderId(), partition, offset);
        
        // Log to external system, alert, or store for manual review
        log.error("Order {} needs manual intervention: {}", event.getOrderId(), event);
    }

    private void processOrder(OrderEvent event) {
        // Simulate order processing
        log.debug("Processing order {} for customer {}", event.getOrderId(), event.getCustomerId());
        // Add your business logic here
    }
}
