package com.smm.panel.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;

@Entity
@Table(name = "activity_logs")
@Data
public class ActivityLog {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String action; // e.g., UPDATE_BONUS, BULK_UPDATE_SERVICES
    
    @Column(columnDefinition = "TEXT")
    private String details;
    
    private String username; // The admin who did it
    
    private LocalDateTime createdAt = LocalDateTime.now();
}
