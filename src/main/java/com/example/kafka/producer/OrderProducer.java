package com.example.kafka.producer;

import com.example.kafka.dto.OrderEvent;
import com.example.kafka.exception.KafkaProducerException;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.retry.annotation.Retry;
import org.apache.kafka.clients.producer.RecordMetadata;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.SendResult;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;

@Component
public class OrderProducer {
    private static final Logger log = LoggerFactory.getLogger(OrderProducer.class);
    private final KafkaTemplate<String, OrderEvent> kafkaTemplate;
    private final String topic;
    private final String dlqTopic;
    private final Duration sendTimeout;

    public OrderProducer(KafkaTemplate<String, OrderEvent> kafkaTemplate,
                         @Value("${app.kafka.topics.orders:order-events}") String topic,
                         @Value("${app.kafka.topics.order-dlq:order-events-dlq}") String dlqTopic,
                         @Value("${app.kafka.producer.send-timeout:10s}") Duration sendTimeout) {
        this.kafkaTemplate = kafkaTemplate;
        this.topic = topic;
        this.dlqTopic = dlqTopic;
        this.sendTimeout = sendTimeout;
    }

    @Retry(name = "orderProducerRetry", fallbackMethod = "sendToDeadLetterQueue")
    @CircuitBreaker(name = "orderProducerCircuitBreaker", fallbackMethod = "sendToDeadLetterQueue")
    public void send(OrderEvent event) {
        log.debug("Sending order event: {}", event.getOrderId());

        try {
            CompletableFuture<SendResult<String, OrderEvent>> future = kafkaTemplate.send(topic, event.getOrderId(), event);
            SendResult<String, OrderEvent> result = future.get(sendTimeout.toMillis(), TimeUnit.MILLISECONDS);
            RecordMetadata metadata = result.getRecordMetadata();
            log.info("Successfully sent order {} to topic={}, partition={}, offset={}, timestamp={}",
                    event.getOrderId(), metadata.topic(), metadata.partition(), metadata.offset(), metadata.timestamp());
        } catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
            throw new KafkaProducerException("Interrupted while sending message to Kafka", ex);
        } catch (ExecutionException ex) {
            throw new KafkaProducerException("Failed to send message to Kafka", ex.getCause());
        } catch (TimeoutException ex) {
            throw new KafkaProducerException("Timed out sending message to Kafka", ex);
        }
    }

    public void sendToDeadLetterQueue(OrderEvent event, Throwable ex) {
        log.warn("Sending order {} to DLQ due to: {}", event.getOrderId(), ex.getMessage());
        
        try {
            CompletableFuture<SendResult<String, OrderEvent>> future = kafkaTemplate.send(dlqTopic, event.getOrderId(), event);
            SendResult<String, OrderEvent> result = future.get(sendTimeout.toMillis(), TimeUnit.MILLISECONDS);
            RecordMetadata metadata = result.getRecordMetadata();
            log.info("Order {} successfully sent to DLQ topic={}, partition={}, offset={}",
                    event.getOrderId(), metadata.topic(), metadata.partition(), metadata.offset());
        } catch (InterruptedException dlqEx) {
            Thread.currentThread().interrupt();
            throw new KafkaProducerException("Interrupted while sending to dead letter queue", dlqEx);
        } catch (ExecutionException | TimeoutException dlqEx) {
            log.error("Error sending to DLQ: {}", dlqEx.getMessage(), dlqEx);
            throw new KafkaProducerException("Failed to send to dead letter queue", dlqEx);
        }
    }
}
