package com.coffeeshop.service;

import com.coffeeshop.model.Order;
import com.coffeeshop.model.OrderStatus;
import com.coffeeshop.repository.OrderRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class PriorityQueueService {

    @Autowired
    private OrderRepository orderRepository;

    public void calculatePriorityScore(Order order) {
        if (order.getStatus() != OrderStatus.PENDING)
            return;

        double score = 0;
        LocalDateTime now = LocalDateTime.now();
        long waitTimeSeconds = Duration.between(order.getArrivalTime(), now).getSeconds();
        double waitTimeMinutes = waitTimeSeconds / 60.0;


        score += Math.min(40, (waitTimeMinutes / 10.0) * 40.0);


        double complexityScore = (1.0 - (order.getPrepTime() - 1.0) / 5.0) * 25.0;
        score += Math.max(0, complexityScore);

        // 3. Loyalty status (10%)
        if (order.isLoyaltyMember()) {
            score += 10;
        }

        // 4. Urgency (25%) + Emergency Boost
        // Approaching timeout gets significant boost
        if (waitTimeMinutes > 8.0) {
            score += 50; // Emergency boost as per requirements
        } else if (waitTimeMinutes > 6.0) {
            score += 25; // Urgency boost
        }

        order.setPriorityScore(score);
    }

    @Transactional
    public void recalculateAllScores() {
        List<Order> pendingOrders = orderRepository.findByStatus(OrderStatus.PENDING);
        for (Order order : pendingOrders) {
            calculatePriorityScore(order);
        }
        orderRepository.saveAll(pendingOrders);
    }
}
