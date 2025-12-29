package com.food.order.dto.event;

import jakarta.annotation.PostConstruct;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = true)
public class OrderCancelledEvent extends BaseEvent {

    private Long orderId;
    private String orderNumber;
    private String cancelledBy;
    private LocalDateTime cancelledAt;
    private String cancellationReason;
    private BigDecimal refundAmount;

    @PostConstruct
    public void init() {
        setEventType("ORDER_CANCELLED");
    }

}
