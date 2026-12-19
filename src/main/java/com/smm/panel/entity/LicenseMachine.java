package com.smm.panel.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Table(name = "license_machines")
@Data
@NoArgsConstructor
public class LicenseMachine {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "license_id", nullable = false)
    private LicenseKey licenseKey;

    @Column(nullable = false)
    private String hwid;

    private LocalDateTime activatedAt = LocalDateTime.now();
}
