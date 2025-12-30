package com.fds.mapper;

import com.fds.constants.OrderStatus;
import com.fds.dto.event.OrderCreatedEvent;
import com.fds.dto.event.OrderItemEvent;
import com.fds.dto.request.CreateOrderRequest;
import com.fds.dto.request.OrderItemRequest;
import com.fds.dto.response.CustomerResponse;
import com.fds.dto.response.OrderItemResponse;
import com.fds.dto.response.OrderResponse;
import com.fds.entity.Order;
import com.fds.entity.OrderItem;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Component
public class OrderMapper {

    public OrderResponse toResponse(Order order) {
        return OrderResponse.builder()
                .id(order.getId())
                .orderNumber(order.getOrderNumber())
//                .customer(toCustomerSummary(order.getCustomer()))
                .restaurantId(order.getRestaurantId())
                .items(order.getItems().stream()
                        .map(this::toItemResponse)
                        .collect(Collectors.toList()))
                .totalAmount(order.getTotalAmount())
                .deliveryAddress(order.getDeliveryAddress())
                .status(order.getStatus())
                .createdAt(order.getCreatedAt())
                .updatedAt(order.getUpdatedAt())
                .createdBy(order.getCreatedBy())
                .notes(order.getNotes())
                .build();
    }

    public OrderItemResponse toItemResponse(OrderItem item) {
        return OrderItemResponse.builder()
                .id(item.getId())
                .itemName(item.getItemName())
                .quantity(item.getQuantity())
                .price(item.getPrice())
                .subtotal(item.getSubtotal())
                .specialInstructions(item.getSpecialInstructions())
                .build();
    }



    public OrderCreatedEvent toOrderCreatedEvent(Order order) {
        OrderCreatedEvent event = OrderCreatedEvent.builder()
                .orderId(order.getId())
                .orderNumber(order.getOrderNumber())
                .customerId(order.getCustomerId())
                .restaurantId(order.getRestaurantId())
                .items(order.getItems().stream()
                        .map(this::toOrderItemEvent)
                        .collect(Collectors.toList()))
                .totalAmount(order.getTotalAmount())
                .deliveryAddress(order.getDeliveryAddress())
                .notes(order.getNotes())
                .build();

        event.enrichEvent();
        event.setEventType("ORDER_CREATED");
        return event;
    }

    public OrderItemEvent toOrderItemEvent(OrderItem item) {
        return OrderItemEvent.builder()
                .itemName(item.getItemName())
                .quantity(item.getQuantity())
                .price(item.getPrice())
                .subtotal(item.getSubtotal())
                .build();
    }

    public Order toEntity(CreateOrderRequest request, CustomerResponse customerResponse) {
        List<OrderItem> orderItems = request.getItems().stream()
                .map(this::toOrderItemEntity)
                .toList();

        Order order = Order.builder()
                .customerId(customerResponse.getId())
                .restaurantId(request.getRestaurantId())
                .deliveryAddress(request.getDeliveryAddress())
                .notes(request.getNotes())
                .status(OrderStatus.CREATED)
                .createdBy(customerResponse.getUsername())
                .items(new ArrayList<>())
                .build();

        // Set bidirectional relationship
        orderItems.forEach(item -> {
            item.setOrder(order);
            order.getItems().add(item);
        });

        order.calculateTotalAmount();

        return order;
    }

    private OrderItem toOrderItemEntity(OrderItemRequest itemRequest) {
        return OrderItem.builder()
                .itemName(itemRequest.getItemName())
                .quantity(itemRequest.getQuantity())
                .price(itemRequest.getPrice())
                .specialInstructions(itemRequest.getSpecialInstructions())
                .build();
    }
}