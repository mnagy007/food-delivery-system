package com.food.order.service;


import com.food.order.constants.OrderStatus;
import com.food.order.dto.request.CreateOrderRequest;
import com.food.order.dto.response.OrderResponse;

import java.util.List;

public interface OrderService {

     OrderResponse createOrder(CreateOrderRequest createOrderRequest, Long customerId);
     OrderStatus getOrderStatus(Long orderId);
     List<OrderResponse> getCustomerOrders(Long customerId);

}
