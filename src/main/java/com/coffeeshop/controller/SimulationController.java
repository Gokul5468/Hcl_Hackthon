package com.coffeeshop.controller;

import com.coffeeshop.model.Barista;
import com.coffeeshop.model.Order;
import com.coffeeshop.model.OrderStatus;
import com.coffeeshop.repository.OrderRepository;
import com.coffeeshop.service.BaristaService;
import com.coffeeshop.service.OrderSimulationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.Duration;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/simulation")
@CrossOrigin(origins = "*")
public class SimulationController {

    @Autowired
    private OrderSimulationService simulationService;

    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private BaristaService baristaService;

    @PostMapping("/start")
    public ResponseEntity<String> startSimulation(@RequestParam(defaultValue = "10") int count) {
        simulationService.generatePeakLoad(count);
        return ResponseEntity.ok("Generated " + count + " orders for simulation.");
    }

    @GetMapping("/stats")
    public ResponseEntity<SimulationStats> getStats() {
        List<Order> allOrders = orderRepository.findAll();
        List<Barista> baristas = baristaService.getBaristaStatus();

        SimulationStats stats = new SimulationStats();

        // 1. Total Orders
        stats.setTotalOrders(allOrders.size());
        stats.setCompletedOrders(allOrders.stream().filter(o -> o.getStatus() == OrderStatus.COMPLETED).count());
        stats.setPendingOrders(allOrders.stream().filter(o -> o.getStatus() == OrderStatus.PENDING).count());
        stats.setProcessingOrders(allOrders.stream().filter(o -> o.getStatus() == OrderStatus.PROCESSING).count());

        // 2. Late Orders (> 8 mins wait)
        // Wait time = Finish Time - Arrival Time (for completed) OR Now - Arrival Time
        // (for incomplete)
        long lateCount = allOrders.stream().filter(o -> {
            if (o.getArrivalTime() == null)
                return false;
            java.time.LocalDateTime end = (o.getFinishTime() != null) ? o.getFinishTime()
                    : java.time.LocalDateTime.now();
            long minutes = Duration.between(o.getArrivalTime(), end).toMinutes();
            return minutes > 8; // Updated to 8 minutes as per new requirement
        }).count();
        stats.setLateOrders(lateCount);

        // 3. Average Wait Time (for completed orders)
        double avgWait = allOrders.stream()
                .filter(o -> o.getStatus() == OrderStatus.COMPLETED && o.getFinishTime() != null)
                .mapToLong(o -> Duration.between(o.getArrivalTime(), o.getFinishTime()).toMinutes())
                .average()
                .orElse(0.0);
        stats.setAverageWaitTimeMinutes(avgWait);

        // 5. Max Wait Time
        double maxWait = allOrders.stream()
                .filter(o -> o.getFinishTime() != null)
                .mapToLong(o -> Duration.between(o.getArrivalTime(), o.getFinishTime()).toMinutes())
                .max()
                .orElse(0);
        stats.setMaxWaitTimeMinutes(maxWait);

        stats.setAllOrders(allOrders); // Include all orders for the log

        // 4. Barista Stats
        stats.setBaristaStats(baristas.stream().map(b -> {
            Map<String, Object> bStat = new HashMap<>();
            bStat.put("id", b.getId());
            bStat.put("name", b.getName());
            bStat.put("totalOrdersCompleted", b.getTotalOrdersCompleted());
            bStat.put("status", b.isBusy() ? "BUSY" : "FREE");
            return bStat;
        }).collect(Collectors.toList()));

        return ResponseEntity.ok(stats);
    }

    @GetMapping("/report")
    public ResponseEntity<Map<String, Object>> getReport() {
        return ResponseEntity
                .ok(getStats().getBody() != null ? convertStatsToReport(getStats().getBody()) : new HashMap<>());
    }

    private Map<String, Object> convertStatsToReport(SimulationStats stats) {
        Map<String, Object> report = new HashMap<>();
        report.put("testCaseId", "#1: Peak Load Simulation (" + stats.getTotalOrders() + " orders)");
        report.put("averageWaitTime", String.format("%.1f min", stats.getAverageWaitTimeMinutes()));
        report.put("maxWaitTime", String.format("%.1f min", stats.getMaxWaitTimeMinutes()));

        // Format Barista Load: "70 / 70 / 70"
        String staffLoad = stats.getBaristaStats().stream()
                .map(b -> String.valueOf(b.get("totalOrdersCompleted")))
                .collect(Collectors.joining(" / "));
        report.put("staffLoad", staffLoad);

        report.put("managerViolations", stats.getLateOrders()); // > 8 mins

        // Detailed Execution Log
        List<Map<String, Object>> executionLog = stats.getAllOrders().stream()
                // Sort by Arrival Time for the log
                .sorted((o1, o2) -> o1.getArrivalTime().compareTo(o2.getArrivalTime()))
                .map(o -> {
                    Map<String, Object> row = new HashMap<>();
                    row.put("time", o.getArrivalTime().toLocalTime()
                            .format(java.time.format.DateTimeFormatter.ofPattern("hh:mm a")));
                    row.put("customer", "Cust-" + o.getId() + " (" + o.getCustomerName() + ")");
                    row.put("drink", o.getType().toUpperCase());

                    long wait = 0;
                    if (o.getFinishTime() != null) {
                        wait = Duration.between(o.getArrivalTime(), o.getFinishTime()).toMinutes();
                    } else {
                        wait = Duration.between(o.getArrivalTime(), java.time.LocalDateTime.now()).toMinutes();
                    }
                    row.put("wait", String.format("%.1f m", (double) wait));
                    row.put("isLate", wait > 8);

                    row.put("priority", Math.round(o.getPriorityScore()));

                    // derive reason
                    String reason = "Standard Queue";
                    if (o.isLoyaltyMember())
                        reason = "⭐ Gold Member Priority";
                    else if (wait > 8)
                        reason = "⚠️ SLA Violation Boost";
                    else if (o.getPrepTime() <= 2)
                        reason = "⚡ Quick Order Bonus";

                    row.put("reason", reason);
                    return row;
                })
                .collect(Collectors.toList());

        report.put("executionLog", executionLog);

        return report;
    }

    private List<Map<String, Object>> batchHistory = new ArrayList<>();

    @PostMapping("/run-batch")
    public ResponseEntity<String> runBatchSimulation() {
        batchHistory.clear();
        java.util.Random rand = new java.util.Random();

        for (int i = 1; i <= 10; i++) {
            // 200 to 300 orders
            int count = 200 + rand.nextInt(101);

            // Run Fast Simulation
            List<Order> batchOrders = simulationService.runFastSimulation(count);

            // Calc stats for this batch
            SimulationStats stats = calculateStats(batchOrders);

            // Convert to Report Format immediately to store
            Map<String, Object> report = new HashMap<>();
            report.put("testCaseId", "#" + i + ": Batch Scenario (" + count + " orders)");
            report.put("totalOrders", count);
            report.put("averageWaitTime", String.format("%.1f min", stats.getAverageWaitTimeMinutes()));
            report.put("maxWaitTime", String.format("%.1f min", stats.getMaxWaitTimeMinutes()));
            report.put("managerViolations", stats.getLateOrders());

            // Barista Load
            String staffLoad = stats.getBaristaStats().stream()
                    .map(b -> String.valueOf(b.get("totalOrdersCompleted")))
                    .collect(Collectors.joining(" / "));
            report.put("staffLoad", staffLoad);

            // Detailed Log
            List<Map<String, Object>> executionLog = batchOrders.stream()
                    .sorted((o1, o2) -> o1.getArrivalTime().compareTo(o2.getArrivalTime()))
                    .map(this::mapOrderToLog)
                    .collect(Collectors.toList());
            report.put("executionLog", executionLog);

            batchHistory.add(report);
        }

        return ResponseEntity.ok("Batch of 10 simulations completed.");
    }

    @GetMapping("/batch-report")
    public ResponseEntity<List<Map<String, Object>>> getBatchReport() {
        return ResponseEntity.ok(batchHistory);
    }

    private SimulationStats calculateStats(List<Order> orders) {
        SimulationStats stats = new SimulationStats();
        stats.setTotalOrders(orders.size());
        stats.setCompletedOrders(orders.size()); // All simulated as completed

        // Late
        long late = orders.stream().filter(o -> {
            long mins = Duration.between(o.getArrivalTime(), o.getFinishTime()).toMinutes();
            return mins > 8;
        }).count();
        stats.setLateOrders(late);

        // Avg Wait
        double avg = orders.stream()
                .mapToLong(o -> Duration.between(o.getArrivalTime(), o.getFinishTime()).toMinutes())
                .average().orElse(0);
        stats.setAverageWaitTimeMinutes(avg);

        // Max Wait
        double max = orders.stream()
                .mapToLong(o -> Duration.between(o.getArrivalTime(), o.getFinishTime()).toMinutes())
                .max().orElse(0);
        stats.setMaxWaitTimeMinutes(max);

        // Barista Stats
        Map<Integer, Long> bCounts = orders.stream()
                .collect(Collectors.groupingBy(Order::getBaristaId, Collectors.counting()));

        List<Map<String, Object>> bStats = new ArrayList<>();
        for (int b = 1; b <= 3; b++) {
            Map<String, Object> m = new HashMap<>();
            m.put("id", b);
            m.put("totalOrdersCompleted", bCounts.getOrDefault(b, 0L));
            bStats.add(m);
        }
        stats.setBaristaStats(bStats);
        stats.setAllOrders(orders);

        return stats;
    }

    private Map<String, Object> mapOrderToLog(Order o) {
        Map<String, Object> row = new HashMap<>();
        row.put("time",
                o.getArrivalTime().toLocalTime().format(java.time.format.DateTimeFormatter.ofPattern("hh:mm a")));
        row.put("customer", "Cust-" + o.getId() + " (" + o.getCustomerName() + ")");
        row.put("drink", o.getType().toUpperCase());

        long wait = Duration.between(o.getArrivalTime(), o.getFinishTime()).toMinutes();
        row.put("wait", String.format("%.1f m", (double) wait));
        row.put("isLate", wait > 8);

        row.put("priority", Math.round(o.getPriorityScore()));

        String reason = "Standard Queue";
        if (o.isLoyaltyMember())
            reason = "⭐ Gold Member Priority";
        else if (wait > 8)
            reason = "⚠️ SLA Violation Boost";
        else if (o.getPrepTime() <= 2)
            reason = "⚡ Quick Order Bonus";

        row.put("reason", reason);
        return row;
    }

    public static class SimulationStats {
        private long totalOrders;
        private long completedOrders;
        private long pendingOrders;
        private long processingOrders;
        private long lateOrders;
        private double averageWaitTimeMinutes;
        private double maxWaitTimeMinutes;
        private List<Map<String, Object>> baristaStats;
        private List<Order> allOrders;

        public SimulationStats() {
        }

        public long getTotalOrders() {
            return totalOrders;
        }

        public void setTotalOrders(long totalOrders) {
            this.totalOrders = totalOrders;
        }

        public long getCompletedOrders() {
            return completedOrders;
        }

        public void setCompletedOrders(long completedOrders) {
            this.completedOrders = completedOrders;
        }

        public long getPendingOrders() {
            return pendingOrders;
        }

        public void setPendingOrders(long pendingOrders) {
            this.pendingOrders = pendingOrders;
        }

        public long getProcessingOrders() {
            return processingOrders;
        }

        public void setProcessingOrders(long processingOrders) {
            this.processingOrders = processingOrders;
        }

        public long getLateOrders() {
            return lateOrders;
        }

        public void setLateOrders(long lateOrders) {
            this.lateOrders = lateOrders;
        }

        public double getAverageWaitTimeMinutes() {
            return averageWaitTimeMinutes;
        }

        public void setAverageWaitTimeMinutes(double averageWaitTimeMinutes) {
            this.averageWaitTimeMinutes = averageWaitTimeMinutes;
        }

        public double getMaxWaitTimeMinutes() {
            return maxWaitTimeMinutes;
        }

        public void setMaxWaitTimeMinutes(double maxWaitTimeMinutes) {
            this.maxWaitTimeMinutes = maxWaitTimeMinutes;
        }

        public List<Map<String, Object>> getBaristaStats() {
            return baristaStats;
        }

        public void setBaristaStats(List<Map<String, Object>> baristaStats) {
            this.baristaStats = baristaStats;
        }

        public List<Order> getAllOrders() {
            return allOrders;
        }

        public void setAllOrders(List<Order> allOrders) {
            this.allOrders = allOrders;
        }
    }
}
