package com.coffeeshop.service;

import com.coffeeshop.model.Barista;
import com.coffeeshop.model.Order;
import com.coffeeshop.model.OrderStatus;
import com.coffeeshop.repository.OrderRepository;
import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
public class BaristaService {

    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private PriorityQueueService priorityQueueService;

    private List<Barista> baristas = new ArrayList<>();

    @PostConstruct
    public void init() {
        for (int i = 1; i <= 3; i++) {
            baristas.add(new Barista(i, "Barista " + i, false, null, null, 0, 0));
        }
    }

    @Scheduled(fixedRate = 1000) // Run every second
    @Transactional
    public void processQueue() {
        // 1. Update scores
        priorityQueueService.recalculateAllScores();

        // 2. Check for completed orders
        LocalDateTime now = LocalDateTime.now();
        for (Barista barista : baristas) {
            if (barista.isBusy() && barista.getBusyUntil() != null && now.isAfter(barista.getBusyUntil())) {
                completeOrder(barista);
            }
        }

        // 3. Assign new orders
        assignOrders();
    }

    private void completeOrder(Barista barista) {
        if (barista.getCurrentOrderId() != null) {
            Optional<Order> orderOpt = orderRepository.findById(barista.getCurrentOrderId());
            if (orderOpt.isPresent()) {
                Order order = orderOpt.get();
                order.setStatus(OrderStatus.COMPLETED);
                order.setFinishTime(LocalDateTime.now());
                orderRepository.save(order);
            }
        }
        barista.setBusy(false);
        barista.setCurrentOrderId(null);
        barista.setBusyUntil(null);
    }

    private void assignOrders() {
        for (Barista barista : baristas) {
            if (!barista.isBusy()) {
                // Find highest priority order
                // Logic: "Workload balancing: overloaded baristas prefer short orders" - soft
                // constraint
                // For simplicity first implementation: just pick highest priority

                List<Order> pendingOrders = orderRepository.findByStatusOrderByPriorityScoreDesc(OrderStatus.PENDING);
                if (!pendingOrders.isEmpty()) {
                    Order bestOrder = pendingOrders.get(0);

                    // Simple assignment
                    assign(barista, bestOrder);
                }
            }
        }
    }

    private void assign(Barista barista, Order order) {
        barista.setBusy(true);
        barista.setCurrentOrderId(order.getId());
        // Prep time is in minutes, convert to seconds for simulation if needed, or
        // stick to minutes
        // For real-time demo, minutes might be too slow.
        // Let's assume the system runs in real-time but we might want to speed it up?
        // The requirements say "Espresso (2 min)". I will use minutes.
        barista.setBusyUntil(LocalDateTime.now().plusMinutes(order.getPrepTime()));

        barista.setTotalOrdersCompleted(barista.getTotalOrdersCompleted() + 1);
        barista.setTotalPrepTimeCompleted(barista.getTotalOrdersCompleted() + order.getPrepTime());

        order.setStatus(OrderStatus.PROCESSING);
        order.setStartTime(LocalDateTime.now());
        order.setBaristaId(barista.getId());
        orderRepository.save(order);
    }

    public List<Barista> getBaristaStatus() {
        return baristas;
    }
}
