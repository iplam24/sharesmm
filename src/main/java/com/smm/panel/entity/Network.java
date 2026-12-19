package com.smm.panel.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "networks")
@Getter
@Setter
public class Network {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String name;

    @Column(nullable = false)
    private Integer sortOrder = 0;

    @Column(columnDefinition = "TEXT")
    private String imageUrl;
}
