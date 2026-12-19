package com.smm.panel.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "orders")
@Getter
@Setter
public class Order {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "provider_id")
    private SmmProvider provider; // The upstream SMM provider handling this order, can be null if local only

    @Column(name = "provider_order_id")
    private String providerOrderId; // Order ID returned by the upstream SMM provider

    @Column(nullable = false)
    private Long serviceId;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String link;

    @Column(nullable = false)
    private Integer quantity;

    @Column(precision = 15, scale = 5)
    private BigDecimal charge;

    private Integer startCount;
    private Integer remains;

    @Column(nullable = false)
    private String status = "Pending"; // e.g., Pending, In progress, Partial, Completed, Canceled

    @Column(nullable = false)
    private LocalDateTime createdAt = LocalDateTime.now();
    
    private LocalDateTime updatedAt = LocalDateTime.now();

    @PreUpdate
    public void setLastUpdate() {
        this.updatedAt = LocalDateTime.now();
    }
}
