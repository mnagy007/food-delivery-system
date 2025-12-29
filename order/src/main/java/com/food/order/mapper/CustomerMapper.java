package com.food.order.mapper;

import com.food.order.dto.request.CreateCustomerRequest;
import com.food.order.dto.response.CustomerResponse;
import com.food.order.entity.Customer;
import org.springframework.stereotype.Component;

import java.util.ArrayList;

@Component
public class CustomerMapper {

    public CustomerResponse toResponse(Customer customer) {
        return CustomerResponse.builder()
                .id(customer.getId())
                .username(customer.getUsername())
                .customerName(customer.getCustomerName())
                .address(customer.getAddress())
                .phoneNumber(customer.getPhoneNumber())
                .createdAt(customer.getCreatedAt())
                .updatedAt(customer.getUpdatedAt())
                .totalOrders(customer.getOrders() != null ? customer.getOrders().size() : 0)
                .build();
    }

    public Customer toEntity(CreateCustomerRequest request) {
        return Customer.builder()
                .username(request.getUsername())
                .customerName(request.getCustomerName())
                .address(request.getAddress())
                .phoneNumber(request.getPhoneNumber())
                .orders(new ArrayList<>())
                .build();
    }
}