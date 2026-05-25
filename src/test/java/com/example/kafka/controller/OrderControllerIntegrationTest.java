package com.example.kafka.controller;

import com.example.kafka.dto.OrderEventRequest;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.kafka.test.context.EmbeddedKafka;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@EmbeddedKafka(
        partitions = 1,
        topics = {"order-events", "order-events-dlq"},
        bootstrapServersProperty = "spring.kafka.bootstrap-servers")
@ActiveProfiles("test")
class OrderControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void testCreateOrderSuccess() throws Exception {
        // Arrange
        OrderEventRequest request = new OrderEventRequest();
        request.setOrderId("TEST-001");
        request.setProduct("Test Product");
        request.setQuantity(5);
        request.setStatus("NEW");
        request.setCustomerId("CUST-001");

        // Act & Assert
        mockMvc.perform(post("/v1/orders")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isAccepted())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.orderId").value("TEST-001"))
                .andExpect(jsonPath("$.data.status").value("PENDING"));
    }

    @Test
    void testCreateOrderWithInvalidQuantity() throws Exception {
        // Arrange
        OrderEventRequest request = new OrderEventRequest();
        request.setOrderId("TEST-002");
        request.setProduct("Test Product");
        request.setQuantity(-1); // Invalid
        request.setStatus("NEW");

        // Act & Assert
        mockMvc.perform(post("/v1/orders")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.success").value(false));
    }

    @Test
    void testCreateOrderWithMissingOrderId() throws Exception {
        // Arrange
        OrderEventRequest request = new OrderEventRequest();
        request.setOrderId(""); // Empty
        request.setProduct("Test Product");
        request.setQuantity(5);
        request.setStatus("NEW");

        // Act & Assert
        mockMvc.perform(post("/v1/orders")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.success").value(false));
    }

    @Test
    void testCreateOrderWithMalformedJson() throws Exception {
        mockMvc.perform(post("/v1/orders")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"orderId\":"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.message").value("Malformed JSON request"));
    }
}
