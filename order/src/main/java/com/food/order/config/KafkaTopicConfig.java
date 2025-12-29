package com.food.order.config;

import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;

@Configuration
public class KafkaTopicConfig {

    public static final String ORDER_CREATED_TOPIC = "order-created";
    public static final String ORDER_ACCEPTED_TOPIC = "order-accepted";
    public static final String ORDER_READY_TOPIC = "order-ready";
    public static final String DRIVER_ASSIGNED_TOPIC = "driver-assigned";
    public static final String ORDER_PICKED_UP_TOPIC = "order-picked-up";
    public static final String ORDER_DELIVERED_TOPIC = "order-delivered";
    public static final String ORDER_CANCELLED_TOPIC = "order-cancelled";

    private static final Integer REPLICATION_FACTOR = 1;

    @Bean
    public NewTopic orderCreatedTopic() {
        return TopicBuilder.name(ORDER_CREATED_TOPIC)
                .partitions(3)
                .replicas(REPLICATION_FACTOR)
                .build();
    }

    @Bean
    public NewTopic orderAcceptedTopic() {
        return TopicBuilder.name(ORDER_ACCEPTED_TOPIC)
                .partitions(3)
                .replicas(REPLICATION_FACTOR)
                .build();
    }

    @Bean
    public NewTopic orderReadyTopic() {
        return TopicBuilder.name(ORDER_READY_TOPIC)
                .partitions(3)
                .replicas(REPLICATION_FACTOR)
                .build();
    }

    @Bean
    public NewTopic driverAssignedTopic() {
        return TopicBuilder.name(DRIVER_ASSIGNED_TOPIC)
                .partitions(3)
                .replicas(REPLICATION_FACTOR)
                .build();
    }

    @Bean
    public NewTopic orderPickedUpTopic() {
        return TopicBuilder.name(ORDER_PICKED_UP_TOPIC)
                .partitions(3)
                .replicas(REPLICATION_FACTOR)
                .build();
    }

    @Bean
    public NewTopic orderDeliveredTopic() {
        return TopicBuilder.name(ORDER_DELIVERED_TOPIC)
                .partitions(3)
                .replicas(REPLICATION_FACTOR)
                .build();
    }

    @Bean
    public NewTopic orderCancelledTopic() {
        return TopicBuilder.name(ORDER_CANCELLED_TOPIC)
                .partitions(3)
                .replicas(REPLICATION_FACTOR)
                .build();
    }
}
