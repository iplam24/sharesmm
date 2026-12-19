package com.smm.panel.entity;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import lombok.Data;

import java.math.BigDecimal;

@Entity
@Table(name = "services")
@Data
public class Service {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "smm_provider_id", nullable = false)
    @JsonIgnoreProperties({"hibernateLazyInitializer", "handler", "apiKey"})
    private SmmProvider provider;

    private String originalId;
    
    @Column(length = 500)
    private String originalName;
    
    @Column(length = 500)
    private String originalCategory;

    @Column(length = 500)
    private String name; // Translated name
    
    private String type = "Default"; // Service Type (Default, Custom Comments, Package...)

    private String network; // Social Network (Facebook, TikTok)
    private String category; // Specific Category (Facebook Follow)

    @Column(precision = 10, scale = 4)
    private BigDecimal originalRate; // In USD

    @Column(precision = 15, scale = 2)
    private BigDecimal sellRate; // In VND

    private Integer minQuantity;
    private Integer maxQuantity;
    
    private boolean refill;
    private boolean active = true;
    
    @Column(columnDefinition = "TEXT")
    private String description;
}
