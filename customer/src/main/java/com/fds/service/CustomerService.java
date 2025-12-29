package com.fds.service;

import com.fds.dto.CreateCustomerRequest;
import com.fds.dto.CustomerResponse;
import com.fds.entity.Customer;
import com.fds.exception.DuplicateResourceException;
import com.fds.exception.ResourceNotFoundException;
import com.fds.mapper.CustomerMapper;
import com.fds.repository.CustomerRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class CustomerService {

    private final CustomerRepository customerRepository;
    private final CustomerMapper customerMapper;

    @Transactional
    public CustomerResponse createCustomer(CreateCustomerRequest request) {
        log.info("Creating customer with username: {}", request.getUsername());

        if (customerRepository.existsByUsername(request.getUsername())) {
            throw new DuplicateResourceException("Customer with username: " + request.getUsername() + " Already exists");
        }

        Customer customer = customerMapper.toEntity(request);
        Customer savedCustomer = customerRepository.save(customer);

        return customerMapper.toResponse(savedCustomer);

    }

    public CustomerResponse getCustomerById(Long id) {
        Customer customer = customerRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Customer not found with id: " + id));
        return customerMapper.toResponse(customer);
    }

    public CustomerResponse getCustomerByUsername(String username) {
        Customer customer = customerRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Customer not found with username: " + username));
        return customerMapper.toResponse(customer);
    }

    public List<CustomerResponse> getAllCustomers() {
        return customerRepository.findAll()
                .stream()
                .map(customerMapper::toResponse)
                .collect(Collectors.toList());
    }

    @Transactional
    public void deactivateCustomer(Long id) {
        Customer customer = customerRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Customer not found with id: " + id));
        customer.setActive(false);
        customerRepository.save(customer);
        log.info("Customer deactivated: {}", id);
    }

}
