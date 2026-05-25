package com.example.kafka.config;

import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;

@Configuration
public class KafkaTopicConfig {
    private final String orderEventsTopic;
    private final String orderEventsDlqTopic;

    public KafkaTopicConfig(@Value("${app.kafka.topics.orders:order-events}") String orderEventsTopic,
                            @Value("${app.kafka.topics.order-dlq:order-events-dlq}") String orderEventsDlqTopic) {
        this.orderEventsTopic = orderEventsTopic;
        this.orderEventsDlqTopic = orderEventsDlqTopic;
    }

    @Bean
    public NewTopic orderEventsTopic() {
        return TopicBuilder.name(orderEventsTopic)
                .partitions(3)
                .replicas(1)
                .config("retention.ms", "86400000") // 1 day retention
                .build();
    }

    @Bean
    public NewTopic orderEventsDLQTopic() {
        return TopicBuilder.name(orderEventsDlqTopic)
                .partitions(1)
                .replicas(1)
                .config("retention.ms", "604800000") // 7 days retention for DLQ
                .build();
    }
}
