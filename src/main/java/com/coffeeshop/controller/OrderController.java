package com.coffeeshop.controller;

import com.coffeeshop.model.Order;
import com.coffeeshop.model.OrderStatus; // Ensure this is imported
import com.coffeeshop.repository.OrderRepository;
import com.coffeeshop.service.PriorityQueueService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/orders")
@CrossOrigin(origins = "*")
public class OrderController {

    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private PriorityQueueService priorityQueueService;

    @PostMapping
    public ResponseEntity<Order> placeOrder(@RequestBody Order order) {
        // Validate input
        if (order.getType() == null) {
            return ResponseEntity.badRequest().build();
        }

        // Set defaults if missing (though entity has PrePersist, good to be explicit
        // for certain logic)
        // Assign prep time based on type if not provided
        if (order.getPrepTime() == 0) {
            order.setPrepTime(getPrepTimeForType(order.getType()));
        }

        order.setArrivalTime(LocalDateTime.now());
        order.setStatus(OrderStatus.PENDING); // Use explicit Enum

        // Initial priority calculation
        priorityQueueService.calculatePriorityScore(order);

        Order savedOrder = orderRepository.save(order);
        return ResponseEntity.ok(savedOrder);
    }

    @GetMapping
    public List<Order> getAllOrders() {
        return orderRepository.findAll();
    }

    @GetMapping("/pending")
    public List<Order> getPendingOrders() {
        return orderRepository.findByStatusOrderByPriorityScoreDesc(OrderStatus.PENDING);
    }

    private int getPrepTimeForType(String type) {
        switch (type.toLowerCase()) {
            case "cold brew":
                return 1;
            case "espresso":
                return 2;
            case "americano":
                return 2;
            case "cappuccino":
                return 4;
            case "latte":
                return 4;
            case "specialty":
                return 6;
            case "mocha":
                return 6;
            default:
                return 3; // Default
        }
    }
}
