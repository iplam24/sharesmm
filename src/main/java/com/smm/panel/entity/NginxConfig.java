package com.smm.panel.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "nginx_configs")
public class NginxConfig {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(name = "vps_ip", nullable = false)
    private String vpsIp;

    @Column(name = "vps_user", nullable = false)
    private String vpsUser;

    @Column(name = "vps_password")
    private String vpsPassword;

    @Column(name = "domain", nullable = false)
    private String domain;

    @Column(name = "routes", columnDefinition = "TEXT")
    private String routes;

    @Column(name = "ssl_enabled")
    private Boolean sslEnabled;

    @Column(name = "created_at")
    private LocalDateTime createdAt = LocalDateTime.now();
}
