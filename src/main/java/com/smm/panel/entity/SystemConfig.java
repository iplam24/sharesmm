package com.smm.panel.entity;

import jakarta.persistence.*;
import lombok.Data;

@Entity
@Table(name = "system_configs")
@Data
public class SystemConfig {

    @Id
    @Column(name = "config_key", unique = true, nullable = false)
    private String key;

    @Column(name = "config_value", nullable = false)
    private String value;
}
