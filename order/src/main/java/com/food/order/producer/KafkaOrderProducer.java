package com.food.order.producer;

import com.food.order.config.KafkaTopicConfig;
import com.food.order.dto.event.OrderCancelledEvent;
import com.food.order.dto.event.OrderCreatedEvent;
import com.food.order.exceptions.KafkaProducerException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.SendResult;
import org.springframework.stereotype.Component;

import java.util.concurrent.CompletableFuture;

@Slf4j
@Component
@RequiredArgsConstructor
public class KafkaOrderProducer {

    private final KafkaTemplate<String, Object> kafkaTemplate;

    public void sendOrderCreatedEvent(OrderCreatedEvent event) {
      log.info("Sending order create event for order: {}", event.getOrderNumber());
      try {
          CompletableFuture<SendResult<String, Object>> sendResultCompletableFuture = kafkaTemplate.send(
                  KafkaTopicConfig.ORDER_CREATED_TOPIC,
                  event.getOrderNumber(),
                  event);
          sendResultCompletableFuture.whenComplete((result, ex) -> {
              if (ex == null) {
                  log.info("orderCreateEvent sent successfully, Topic: {}, partition: {}, offset: {}",
                          result.getRecordMetadata().topic(),
                          result.getRecordMetadata().partition(),
                          result.getRecordMetadata().offset());
              } else {
                   log.error("Failed to send orderCreateEvent for order :{}", event.getOrderNumber(), ex);
              }});
      } catch (Exception ex) {
          log.error("Error while sending orderCreateEvent", ex);
          throw new KafkaProducerException("Failed to send orderCreteEvent", ex);
      }
    }

    public void sendOrderCancelledEvent(OrderCancelledEvent event) {
        log.info("Sending orderCancelled event for order: {}", event.getOrderNumber());
        try {
            CompletableFuture<SendResult<String, Object>> future =
                    kafkaTemplate.send(KafkaTopicConfig.ORDER_CANCELLED_TOPIC, event.getOrderNumber(), event);
            future.whenComplete((result, ex) -> {
               if (ex == null) {
                   log.info("orderCancelledEvent sent successfully, Topic: {}, partition: {}, offset: {}",
                           result.getRecordMetadata().topic(),
                           result.getRecordMetadata().partition(),
                           result.getRecordMetadata().offset());
                   } else {
                       log.error("Failed to send orderCancelledEvent for order :{}", event.getOrderNumber(), ex);
               }
            });
        } catch (Exception ex) {
            log.error("Error while sending orderCancelledEvent", ex);
            throw new KafkaProducerException("Failed to send orderCancelledEvent", ex);
        }
    }
}
