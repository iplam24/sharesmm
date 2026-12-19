package com.smm.panel.repository;

import com.smm.panel.entity.ProjectConfig;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ProjectConfigRepository extends JpaRepository<ProjectConfig, Long> {
    List<ProjectConfig> findByUserId(Long userId);
    Optional<ProjectConfig> findTopByUserIdAndRepoFullNameOrderByIdDesc(Long userId, String repoFullName);
}
