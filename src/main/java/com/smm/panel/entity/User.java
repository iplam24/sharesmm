package com.smm.panel.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "users")
@Getter
@Setter
public class User {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String username;

    @Column(nullable = false)
    @JsonIgnore
    private String password;
    
    @Column
    private String email;
    
    @Column(unique = true)
    @JsonIgnore
    private String apiKey;

    @Column(length = 255)
    @JsonIgnore
    private String githubToken;

    @ManyToMany(fetch = FetchType.EAGER)
    @JoinTable(name = "user_roles",
            joinColumns = @JoinColumn(name = "user_id"),
            inverseJoinColumns = @JoinColumn(name = "role_id"))
    private Set<Role> roles = new HashSet<>();

    @OneToOne(cascade = CascadeType.ALL)
    @JoinColumn(name = "wallet_id", referencedColumnName = "id")
    private Wallet wallet;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "rank_id")
    private UserRank rank;

    @Column(nullable = false)
    private boolean active = true;

    @Column(name = "deposit_bonus_percent")
    private Integer depositBonusPercent = 0;

    @Column(unique = true)
    private String referralCode;

    private Long referredById;

    @Column(precision = 15, scale = 2)
    private java.math.BigDecimal totalCommission = java.math.BigDecimal.ZERO;

    @Column(precision = 15, scale = 2)
    private java.math.BigDecimal pendingCommission = java.math.BigDecimal.ZERO;

    @Column(name = "bank_name")
    private String bankName;

    @Column(name = "bank_account_number")
    private String bankAccountNumber;

    @Column(name = "bank_account_name")
    private String bankAccountName;

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "user_favorites", joinColumns = @JoinColumn(name = "user_id"))
    @Column(name = "service_id")
    private Set<Long> favoriteServices = new HashSet<>();

    @Column(name = "reset_code", length = 10)
    @JsonIgnore
    private String resetCode;

    @Column(name = "reset_code_expiry")
    @JsonIgnore
    private java.time.LocalDateTime resetCodeExpiry;

    @Column(name = "tier", nullable = false)
    private String tier = "free";

    @Column(name = "daily_auto_deploy_used", nullable = false)
    private Integer dailyAutoDeployUsed = 0;

    @Column(name = "daily_auto_deploy_reset_at")
    private java.time.LocalDate dailyAutoDeployResetAt = java.time.LocalDate.now();

    @Column(name = "premium_expires_at")
    private java.time.LocalDateTime premiumExpiresAt;

    @Column(name = "pending_tier")
    private String pendingTier;
}
