package com.example.kafka.service;

import com.example.kafka.dto.OrderEvent;
import com.example.kafka.dto.OrderEventRequest;
import com.example.kafka.exception.OrderException;
import com.example.kafka.producer.OrderProducer;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class OrderServiceTest {

    @Mock
    private OrderProducer orderProducer;

    @InjectMocks
    private OrderService orderService;

    private OrderEventRequest validRequest;

    @BeforeEach
    void setUp() {
        validRequest = new OrderEventRequest();
        validRequest.setOrderId("ORD-123");
        validRequest.setProduct("Widget");
        validRequest.setQuantity(10);
        validRequest.setStatus("NEW");
        validRequest.setCustomerId("CUST-456");
    }

    @Test
    void testCreateOrderSuccess() {
        // Arrange
        doNothing().when(orderProducer).send(any(OrderEvent.class));

        // Act
        OrderEvent result = orderService.createOrder(validRequest);

        // Assert
        assertThat(result).isNotNull();
        assertThat(result.getOrderId()).isEqualTo("ORD-123");
        assertThat(result.getProduct()).isEqualTo("Widget");
        assertThat(result.getQuantity()).isEqualTo(10);
        assertThat(result.getStatus()).isEqualTo("PENDING");
        verify(orderProducer, times(1)).send(any(OrderEvent.class));
    }

    @Test
    void testCreateOrderWithProducerError() {
        // Arrange
        doThrow(new RuntimeException("Kafka error")).when(orderProducer).send(any(OrderEvent.class));

        // Act & Assert
        assertThatThrownBy(() -> orderService.createOrder(validRequest))
                .isInstanceOf(OrderException.class)
                .hasMessageContaining("Failed to process order");
        verify(orderProducer, times(1)).send(any(OrderEvent.class));
    }

    @Test
    void testValidateOrderWithNegativeQuantity() {
        // Arrange
        validRequest.setQuantity(-5);

        // Act & Assert
        assertThatThrownBy(() -> orderService.validateOrder(validRequest))
                .isInstanceOf(OrderException.class)
                .hasMessageContaining("Quantity must be greater than 0");
    }

    @Test
    void testValidateOrderWithNullOrderId() {
        // Arrange
        validRequest.setOrderId(null);

        // Act & Assert
        assertThatThrownBy(() -> orderService.validateOrder(validRequest))
                .isInstanceOf(OrderException.class)
                .hasMessageContaining("Order ID is required");
    }
}
