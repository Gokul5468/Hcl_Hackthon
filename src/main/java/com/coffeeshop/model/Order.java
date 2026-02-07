package com.coffeeshop.model;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;

@Entity
@Data
@Table(name = "orders")
public class Order {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String customerName;
    private String type; // Cold Brew, Espresso, etc.
    private int prepTime; // in minutes

    private LocalDateTime arrivalTime; // When the order was placed
    private LocalDateTime startTime; // When a barista started making it
    private LocalDateTime finishTime; // When it was ready

    @Enumerated(EnumType.STRING)
    private OrderStatus status; // PENDING, PROCESSING, COMPLETED

    private double priorityScore;

    private Integer baristaId; // ID of the barista working on it (1, 2, or 3)

    private boolean isLoyaltyMember;

    @PrePersist
    protected void onCreate() {
        if (arrivalTime == null) {
            arrivalTime = LocalDateTime.now();
        }
        if (status == null) {
            status = OrderStatus.PENDING;
        }
    }
}
