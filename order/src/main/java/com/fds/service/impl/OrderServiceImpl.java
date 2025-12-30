package com.fds.service.impl;

import com.fds.client.CustomerClient;
import com.fds.constants.OrderStatus;
import com.fds.dto.event.OrderCreatedEvent;
import com.fds.dto.event.OrderItemEvent;
import com.fds.dto.request.CreateOrderRequest;
import com.fds.dto.request.OrderItemRequest;
import com.fds.dto.response.CustomerResponse;
import com.fds.dto.response.OrderResponse;
import com.fds.entity.Order;
import com.fds.mapper.OrderMapper;
import com.fds.producer.KafkaOrderProducer;
import com.fds.repository.OrderRepository;
import com.fds.service.OrderService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class OrderServiceImpl implements OrderService {

    private final OrderRepository orderRepository;
    private final OrderMapper orderMapper;
    private final KafkaOrderProducer kafkaOrderProducer;
    private final CustomerClient customerClient;

    @Override
    public OrderResponse createOrder(CreateOrderRequest createOrderRequest, Long customerId) {
        CustomerResponse customer = customerClient.findCustomerBtId(customerId);
        Order order = orderMapper.toEntity(createOrderRequest, customer);
        Order savedOrder = orderRepository.save(order);
        try {
            OrderCreatedEvent createdEvent = orderMapper.toOrderCreatedEvent(order);
            kafkaOrderProducer.sendOrderCreatedEvent(createdEvent);
        } catch (Exception ex) {
            log.error("Failed to publish OrderCreatedEvent for order: {}, but order is saved",
                    savedOrder.getOrderNumber(), ex);
            // Order is already saved, so we don't fail the request
            // Consider implementing a retry mechanism or alerting system
        }
        return orderMapper.toResponse(savedOrder);
    }

    @Override
    public OrderStatus getOrderStatus(Long orderId) {
        return null;
    }

    @Override
    public List<OrderResponse> getCustomerOrders(Long customerId) {
        return List.of();
    }

    private List<OrderItemEvent> mapToOrderItemEvents(List<OrderItemRequest> items) {
        return items.stream()
                .map(item -> OrderItemEvent.builder()
                        .itemName(item.getItemName())
                        .quantity(item.getQuantity())
                        .price(item.getPrice())
                        .subtotal(item.getPrice().multiply(BigDecimal.valueOf(item.getQuantity())))
                        .build())
                .collect(Collectors.toList());
    }
}
