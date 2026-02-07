package com.coffeeshop.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class Barista {
    private int id;
    private String name;
    private boolean isBusy;
    private Long currentOrderId;
    private LocalDateTime busyUntil; // approximate time when they will be free

    // For workload balancing
    private int totalOrdersCompleted;
    private int totalPrepTimeCompleted;

    public boolean isAvailable() {
        return !isBusy;
    }
}
