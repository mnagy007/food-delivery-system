package com.food.order.mapper;

import com.food.order.constants.OrderStatus;
import com.food.order.dto.event.OrderCreatedEvent;
import com.food.order.dto.event.OrderItemEvent;
import com.food.order.dto.request.CreateOrderRequest;
import com.food.order.dto.request.OrderItemRequest;
import com.food.order.dto.response.CustomerSummaryDTO;
import com.food.order.dto.response.OrderItemResponse;
import com.food.order.dto.response.OrderResponse;
import com.food.order.entity.Customer;
import com.food.order.entity.Order;
import com.food.order.entity.OrderItem;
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
                .customer(toCustomerSummary(order.getCustomer()))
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

    public CustomerSummaryDTO toCustomerSummary(Customer customer) {
        return CustomerSummaryDTO.builder()
                .id(customer.getId())
                .username(customer.getUsername())
                .customerName(customer.getCustomerName())
                .phoneNumber(customer.getPhoneNumber())
                .build();
    }

    public OrderCreatedEvent toOrderCreatedEvent(Order order) {
        OrderCreatedEvent event = OrderCreatedEvent.builder()
                .orderId(order.getId())
                .orderNumber(order.getOrderNumber())
                .customerId(order.getCustomer().getId())
                .customerName(order.getCustomer().getCustomerName())
                .customerPhone(order.getCustomer().getPhoneNumber())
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

    public Order toEntity(CreateOrderRequest request, Customer customer) {
        List<OrderItem> orderItems = request.getItems().stream()
                .map(this::toOrderItemEntity)
                .toList();

        Order order = Order.builder()
                .customer(customer)
                .restaurantId(request.getRestaurantId())
                .deliveryAddress(request.getDeliveryAddress())
                .notes(request.getNotes())
                .status(OrderStatus.CREATED)
                .createdBy(customer.getUsername())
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