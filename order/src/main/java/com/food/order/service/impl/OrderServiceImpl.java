package com.food.order.service.impl;

import com.food.order.constants.OrderStatus;
import com.food.order.dto.event.OrderCreatedEvent;
import com.food.order.dto.event.OrderItemEvent;
import com.food.order.dto.request.CreateOrderRequest;
import com.food.order.dto.request.OrderItemRequest;
import com.food.order.dto.response.OrderResponse;
import com.food.order.entity.Customer;
import com.food.order.entity.Order;
import com.food.order.mapper.OrderMapper;
import com.food.order.producer.KafkaOrderProducer;
import com.food.order.repository.CustomerRepository;
import com.food.order.repository.OrderRepository;
import com.food.order.service.OrderService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.kafka.common.errors.ResourceNotFoundException;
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
    private final CustomerRepository customerRepository;
    private final KafkaOrderProducer kafkaOrderProducer;

    @Override
    public OrderResponse createOrder(CreateOrderRequest createOrderRequest, Long customerId) {
        Customer customer = customerRepository.findById(customerId).orElseThrow(() -> new ResourceNotFoundException(
                "Customer not found with id: " + customerId));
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
