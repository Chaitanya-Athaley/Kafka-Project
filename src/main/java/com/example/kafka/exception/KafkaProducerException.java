package com.example.kafka.exception;

public class KafkaProducerException extends OrderException {
    public KafkaProducerException(String message) {
        super(message);
    }

    public KafkaProducerException(String message, Throwable cause) {
        super(message, cause);
    }
}
