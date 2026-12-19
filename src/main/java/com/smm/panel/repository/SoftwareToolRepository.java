package com.smm.panel.repository;

import com.smm.panel.entity.SoftwareTool;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface SoftwareToolRepository extends JpaRepository<SoftwareTool, Long> {
    List<SoftwareTool> findByActiveTrue();
    org.springframework.data.domain.Page<SoftwareTool> findByActiveTrue(org.springframework.data.domain.Pageable pageable);

    Optional<SoftwareTool> findBySlug(String slug);
}
