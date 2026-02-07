package com.coffeeshop.repository;

import com.coffeeshop.model.Order;
import com.coffeeshop.model.OrderStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface OrderRepository extends JpaRepository<Order, Long> {
    List<Order> findByStatus(OrderStatus status);

    // Find pending orders sorted by priority score (highest first)
    List<Order> findByStatusOrderByPriorityScoreDesc(OrderStatus status);
}
