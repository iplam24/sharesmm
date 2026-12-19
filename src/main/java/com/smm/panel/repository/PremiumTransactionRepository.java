package com.smm.panel.repository;

import com.smm.panel.entity.PremiumTransaction;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PremiumTransactionRepository extends JpaRepository<PremiumTransaction, Long> {
    List<PremiumTransaction> findByUserIdOrderByCreatedAtDesc(Long userId);
}
