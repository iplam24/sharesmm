package com.smm.panel.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.text.Normalizer; // Import Normalizer
import java.time.LocalDateTime;
import java.util.regex.Pattern; // Import Pattern

@Entity
@Table(name = "software_tools")
@Data
@NoArgsConstructor
public class SoftwareTool {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    @Column(unique = true, nullable = false) // Add unique and non-nullable constraint for slug
    private String slug;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Column(columnDefinition = "TEXT")
    private String imageUrl;

    private String downloadUrl;

    @Column(nullable = false)
    private String version = "1.0.0";

    @Column(columnDefinition = "TEXT")
    private String updateMessage;

    @Column(nullable = false)
    private BigDecimal price = BigDecimal.ZERO;

    @Column(nullable = false)
    private int defaultDurationDays = 30;

    @Column(nullable = false)
    private int defaultMaxMachines = 1;

    private boolean active = true;

    private LocalDateTime createdAt = LocalDateTime.now();
    private LocalDateTime updatedAt = LocalDateTime.now();

    @PrePersist
    @PreUpdate
    protected void generateSlugFromName() {
        if (this.name != null && !this.name.isEmpty()) {
            this.slug = generateSlug(this.name);
        }
        updatedAt = LocalDateTime.now(); // Also update updatedAt here
    }

    // Helper method to generate a slug from a given text, handling Vietnamese characters
    private String generateSlug(String text) {
        String normalizedText = Normalizer.normalize(text, Normalizer.Form.NFD);
        Pattern pattern = Pattern.compile("\\p{InCombiningDiacriticalMarks}+");
        String slug = pattern.matcher(normalizedText).replaceAll("");

        slug = slug.toLowerCase();
        slug = slug.replaceAll("đ", "d"); // Handle 'đ' character
        slug = slug.replaceAll("[^a-z0-9\\s-]", ""); // Remove non-alphanumeric characters except spaces and hyphens
        slug = slug.replaceAll("\\s+", "-"); // Replace spaces with hyphens
        slug = slug.replaceAll("^-|-$", ""); // Remove leading/trailing hyphens

        return slug;
    }
}
