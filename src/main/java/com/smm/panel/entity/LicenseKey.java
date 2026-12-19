package com.smm.panel.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Table(name = "license_keys")
@Data
@NoArgsConstructor
public class LicenseKey {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "tool_id", nullable = false)
    private SoftwareTool tool;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id")
    private User user; // Can be null if not sold yet

    @Column(nullable = false, unique = true)
    private String keyString;

    @Column(nullable = false)
    private String status = "AVAILABLE"; // AVAILABLE, SOLD, BANNED, EXPIRED

    @Column(nullable = false)
    private int durationDays;

    @Column(nullable = false)
    private int maxMachines;

    private LocalDateTime purchasedAt;
    private LocalDateTime expiresAt; // Computed upon purchase or activation

    private LocalDateTime createdAt = LocalDateTime.now();
    private LocalDateTime updatedAt = LocalDateTime.now();

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
}
