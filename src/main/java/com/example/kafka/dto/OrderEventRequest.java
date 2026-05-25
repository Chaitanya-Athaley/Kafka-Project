package com.example.kafka.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class OrderEventRequest implements Serializable {
    private static final long serialVersionUID = 1L;

    @NotBlank(message = "Order ID cannot be blank")
    @Size(min = 3, max = 50, message = "Order ID must be between 3 and 50 characters")
    @JsonProperty("orderId")
    private String orderId;

    @NotBlank(message = "Product cannot be blank")
    @Size(min = 2, max = 100, message = "Product name must be between 2 and 100 characters")
    @JsonProperty("product")
    private String product;

    @NotNull(message = "Quantity cannot be null")
    @Min(value = 1, message = "Quantity must be at least 1")
    @JsonProperty("quantity")
    private Integer quantity;

    @NotBlank(message = "Status cannot be blank")
    @JsonProperty("status")
    private String status;

    @JsonProperty("customerId")
    private String customerId;
}
