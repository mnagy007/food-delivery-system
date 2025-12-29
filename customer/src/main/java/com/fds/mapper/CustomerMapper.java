package com.fds.mapper;

import com.fds.dto.CreateCustomerRequest;
import com.fds.dto.CustomerResponse;
import com.fds.entity.Customer;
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
                .build();
    }

    public Customer toEntity(CreateCustomerRequest request) {
        return Customer.builder()
                .username(request.getUsername())
                .customerName(request.getCustomerName())
                .address(request.getAddress())
                .phoneNumber(request.getPhoneNumber())
                .build();
    }
}
