package com.example.kafka.controller;

import com.example.kafka.dto.ApiResponse;
import com.example.kafka.dto.OrderEvent;
import com.example.kafka.dto.OrderEventRequest;
import com.example.kafka.service.OrderService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping({"/v1/orders", "/api/v1/orders"})
@Tag(name = "Order API", description = "APIs for order management and Kafka integration")
public class OrderController {
    private static final Logger log = LoggerFactory.getLogger(OrderController.class);
    private final OrderService orderService;

    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    @PostMapping
    @Operation(summary = "Create a new order", description = "Creates a new order and sends it to Kafka for processing")
    @ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "202", description = "Order accepted for processing"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Invalid order data"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "500", description = "Internal server error")
    })
    public ResponseEntity<ApiResponse<OrderEvent>> createOrder(
            @Valid @RequestBody OrderEventRequest request) {
        log.info("API request received to create order: {}", request.getOrderId());
        
        OrderEvent order = orderService.createOrder(request);
        ApiResponse<OrderEvent> response = ApiResponse.ok("Order created and queued for processing", order);
        
        return ResponseEntity.status(HttpStatus.ACCEPTED).body(response);
    }
}
