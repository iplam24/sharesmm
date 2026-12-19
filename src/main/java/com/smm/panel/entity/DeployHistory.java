package com.smm.panel.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "deploy_history")
public class DeployHistory {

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

    @Column(name = "branch")
    private String branch;

    @Column(name = "commit_sha", length = 64)
    private String commitSha;

    @Column(name = "trigger", nullable = false, length = 32)
    private String trigger = "manual";

    @Column(name = "status", nullable = false, length = 32)
    private String status = "in_progress";

    @Column(name = "duration_seconds")
    private Long durationSeconds;

    @Column(name = "error_message", length = 1024)
    private String errorMessage;

    @Column(name = "created_at")
    private LocalDateTime createdAt = LocalDateTime.now();
}
