package com.food.order.repository;

import com.food.order.entity.Customer;
import com.food.order.entity.Order;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CustomerRepository extends JpaRepository<Customer, Long> {

    Optional<Customer> findByUsername(@Param("username") String userName);

    boolean existsByUsername(String username);

    @Query("SELECT o FROM Customer o LEFT JOIN FETCH o.orders WHERE o.id = :id")
    List<Order> findByIdWithOrders(@Param("id") String id);


}
