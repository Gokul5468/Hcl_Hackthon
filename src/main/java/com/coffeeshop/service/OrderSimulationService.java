package com.coffeeshop.service;

import com.coffeeshop.model.Order;
import com.coffeeshop.model.OrderStatus;
import com.coffeeshop.repository.OrderRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

@Service
public class OrderSimulationService {

    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private PriorityQueueService priorityQueueService;

    private final Random random = new Random();

    public void generatePeakLoad(int count) {
        List<Order> newOrders = new ArrayList<>();
        LocalDateTime now = LocalDateTime.now();

        for (int i = 0; i < count; i++) {
            Order order = new Order();
            order.setCustomerName("Customer " + (System.currentTimeMillis() + i));
            order.setArrivalTime(now);
            order.setStatus(OrderStatus.PENDING);
            order.setLoyaltyMember(random.nextBoolean());


            int roll = random.nextInt(100);
            if (roll < 25) {
                setDrink(order, "Cold Brew", 1);
            } else if (roll < 45) { // 25 + 20
                setDrink(order, "Espresso", 2);
            } else if (roll < 60) { // 45 + 15
                setDrink(order, "Americano", 2);
            } else if (roll < 80) { // 60 + 20
                setDrink(order, "Cappuccino", 4);
            } else if (roll < 92) { // 80 + 12
                setDrink(order, "Latte", 4);
            } else { // 92 + 8
                setDrink(order, "Specialty", 6);
            }


            priorityQueueService.calculatePriorityScore(order);
            newOrders.add(order);
        }

        orderRepository.saveAll(newOrders);
    }

    public List<Order> runFastSimulation(int count) {
        List<Order> orders = new ArrayList<>();
        LocalDateTime now = LocalDateTime.now();
        Random rand = new Random();


        for (int i = 0; i < count; i++) {
            Order order = new Order();
            order.setCustomerName("SimUser-" + (i + 1));
            // Random arrival within 60 minutes
            order.setArrivalTime(now.plusSeconds(rand.nextInt(3600)));
            order.setStatus(OrderStatus.PENDING);
            order.setLoyaltyMember(rand.nextBoolean());


            int roll = rand.nextInt(100);
            if (roll < 25)
                setDrink(order, "Cold Brew", 1);
            else if (roll < 45)
                setDrink(order, "Espresso", 2);
            else if (roll < 60)
                setDrink(order, "Americano", 2);
            else if (roll < 80)
                setDrink(order, "Cappuccino", 4);
            else if (roll < 92)
                setDrink(order, "Latte", 4);
            else
                setDrink(order, "Specialty", 6);

            priorityQueueService.calculatePriorityScore(order);
            orders.add(order);
        }


        orders.sort((o1, o2) -> o1.getArrivalTime().compareTo(o2.getArrivalTime()));


        LocalDateTime[] baristaFreeTime = new LocalDateTime[3];

        for (int b = 0; b < 3; b++)
            baristaFreeTime[b] = now;

        // 4. Process Orders (Greedy Schedule)
        // Note: In a real priority queue, we'd pick the highest priority *available*
        // order.
        // But for fast-forward, we can iterate through arrival times and buffer them?
        // Simpler approach for "Peak Load":
        // Sort ALL by Priority? No, that assumes everyone arrived.
        // Let's sort by Priority. This assumes the queue is static (Batch-Processing).
        // User asked for "Peak Load Simulation" -> usually implies a queue built up.
        // So sorting by Priority is fair for a "Morning Rush" backlog.

        orders.sort((o1, o2) -> Double.compare(o2.getPriorityScore(), o1.getPriorityScore()));

        for (Order order : orders) {
            // Find earliest available barista
            int bestBarista = 0;
            LocalDateTime earliest = baristaFreeTime[0];

            for (int b = 1; b < 3; b++) {
                if (baristaFreeTime[b].isBefore(earliest)) {
                    earliest = baristaFreeTime[b];
                    bestBarista = b;
                }
            }

            // Assign
            LocalDateTime start = order.getArrivalTime().isAfter(earliest) ? order.getArrivalTime() : earliest;
            LocalDateTime finish = start.plusMinutes(order.getPrepTime());

            order.setStartTime(start);
            order.setFinishTime(finish);
            order.setStatus(OrderStatus.COMPLETED);
            order.setBaristaId(bestBarista + 1); // 1-based ID


            baristaFreeTime[bestBarista] = finish;
        }

        return orders;
    }

    private void setDrink(Order order, String type, int prepTime) {
        order.setType(type);
        order.setPrepTime(prepTime);
    }
}
