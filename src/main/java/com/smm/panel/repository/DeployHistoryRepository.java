package com.smm.panel.repository;

import com.smm.panel.entity.DeployHistory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface DeployHistoryRepository extends JpaRepository<DeployHistory, Long> {
    List<DeployHistory> findByUserIdOrderByCreatedAtDesc(Long userId);
}
