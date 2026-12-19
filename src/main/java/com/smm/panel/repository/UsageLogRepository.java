package com.smm.panel.repository;

import com.smm.panel.entity.UsageLog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface UsageLogRepository extends JpaRepository<UsageLog, Long> {
    List<UsageLog> findByUserIdAndTypeAndCreatedAtAfter(Long userId, String type, LocalDateTime after);
}
