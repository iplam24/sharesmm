package com.smm.panel.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Entity
@Table(name = "wallets")
@Getter
@Setter
public class Wallet {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, precision = 15, scale = 5)
    private BigDecimal balance = BigDecimal.ZERO;

    @Column(nullable = false, precision = 15, scale = 5)
    private BigDecimal totalDeposit = BigDecimal.ZERO;
    
    @Column(nullable = false)
    private String currency = "VND";

    public String getCurrency() {
        return "VND";
    }
}
