package com.fds.service;


import com.fds.constants.OrderStatus;
import com.fds.dto.request.CreateOrderRequest;
import com.fds.dto.response.OrderResponse;

import java.util.List;

public interface OrderService {

     OrderResponse createOrder(CreateOrderRequest createOrderRequest, Long customerId);
     OrderStatus getOrderStatus(Long orderId);
     List<OrderResponse> getCustomerOrders(Long customerId);

}
