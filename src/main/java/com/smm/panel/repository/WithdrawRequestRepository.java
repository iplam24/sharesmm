package com.smm.panel.repository;

import com.smm.panel.entity.WithdrawRequest;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface WithdrawRequestRepository extends JpaRepository<WithdrawRequest, Long> {
    List<WithdrawRequest> findByUserIdOrderByCreatedAtDesc(Long userId);
    List<WithdrawRequest> findAllByOrderByCreatedAtDesc();
}
