package com.smm.panel.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "webhook_registrations")
public class WebhookRegistration {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(name = "project_config_id")
    private Long projectConfigId;

    @Column(name = "repo_full_name", nullable = false)
    private String repoFullName;

    @Column(name = "events", length = 512)
    private String events;

    @Column(name = "github_hook_id")
    private Long githubHookId;

    @Column(name = "github_hook_url", length = 512)
    private String githubHookUrl;

    @Column(name = "webhook_secret", nullable = false, length = 128)
    private String webhookSecret;

    @Column(name = "active", nullable = false)
    private Boolean active = true;

    @Column(name = "created_at")
    private LocalDateTime createdAt = LocalDateTime.now();
}
