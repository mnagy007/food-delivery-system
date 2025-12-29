package com.food.order.dto.event;

import jakarta.annotation.PostConstruct;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

import java.math.BigDecimal;
import java.util.List;

@Data
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = true)
public class OrderCreatedEvent extends BaseEvent {

    private Long orderId;
    private String orderNumber;
    private Long customerId;
    private String customerName;
    private String customerPhone;
    private Long restaurantId;
    private List<OrderItemEvent> items;
    private BigDecimal totalAmount;
    private String deliveryAddress;
    private String notes;

    @PostConstruct
    public void init() {
        setEventType("ORDER_CREATED");
    }
}
