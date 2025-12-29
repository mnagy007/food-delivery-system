package com.food.order.constants;

public enum OrderStatus {

    CREATED,
    ACCEPTED,      // Restaurant accepted
    PREPARING,     // Restaurant is preparing
    READY,         // Ready for pickup
    ASSIGNED,      // Driver assigned
    PICKED_UP,     // Driver picked up
    DELIVERED,     // Delivered to customer
    CANCELLED

}
