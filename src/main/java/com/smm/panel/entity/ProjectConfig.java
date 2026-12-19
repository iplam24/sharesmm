package com.smm.panel.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "project_configs")
public class ProjectConfig {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(name = "repo_full_name", nullable = false)
    private String repoFullName;

    @Column(name = "repo_branch", nullable = false)
    private String repoBranch;

    @Column(name = "repo_path")
    private String repoPath;

    @Column(name = "platform")
    private String platform;

    @Column(name = "platform_version")
    private String platformVersion;

    @Column(name = "app_port")
    private Integer appPort;

    @Column(name = "vps_ip")
    private String vpsIp;

    @Column(name = "vps_user")
    private String vpsUser;

    @Column(name = "vps_password")
    private String vpsPassword;

    @Column(name = "db_type")
    private String dbType;

    @Column(name = "db_name")
    private String dbName;

    @Column(name = "db_username")
    private String dbUsername;

    @Column(name = "db_password")
    private String dbPassword;

    @Column(name = "db_public_access")
    private Boolean dbPublicAccess;

    @Column(name = "deploy_key_title")
    private String deployKeyTitle;

    @Column(name = "auto_ci", nullable = false)
    private Boolean autoCi = false;

    @Column(name = "auto_nginx", nullable = false)
    private Boolean autoNginx = false;

    @Column(name = "webhook_secret")
    private String webhookSecret;

    @Column(name = "created_at")
    private LocalDateTime createdAt = LocalDateTime.now();
}
