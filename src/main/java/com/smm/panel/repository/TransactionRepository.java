package com.smm.panel.repository;

import com.smm.panel.entity.Transaction;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;

public interface TransactionRepository extends JpaRepository<Transaction, Long> {

    interface TopDepositSummary {
        Long getUserId();
        String getUsername();
        BigDecimal getTotalAmount();
        Long getTransactionCount();
    }
    
    @Query("SELECT COALESCE(SUM(t.amount), 0) FROM Transaction t WHERE t.wallet.id = :walletId AND t.type = 'DEPOSIT' AND MONTH(t.createdAt) = MONTH(CURRENT_DATE) AND YEAR(t.createdAt) = YEAR(CURRENT_DATE)")
    BigDecimal getMonthDeposit(@Param("walletId") Long walletId);

    @Query("""
        SELECT
            u.id AS userId,
            u.username AS username,
            COALESCE(SUM(t.amount), 0) AS totalAmount,
            COUNT(t.id) AS transactionCount
        FROM Transaction t
        JOIN User u ON u.wallet = t.wallet
        WHERE t.type IN :depositTypes
          AND t.createdAt >= :startAt
          AND t.createdAt < :endAt
        GROUP BY u.id, u.username
        ORDER BY totalAmount DESC, transactionCount DESC, u.username ASC
        """)
    List<TopDepositSummary> findTopDepositorsByDateRange(
        @Param("depositTypes") Collection<String> depositTypes,
        @Param("startAt") LocalDateTime startAt,
        @Param("endAt") LocalDateTime endAt,
        Pageable pageable
    );
    
    java.util.List<Transaction> findByWalletOrderByCreatedAtDesc(com.smm.panel.entity.Wallet wallet);
    org.springframework.data.domain.Page<Transaction> findByWalletOrderByCreatedAtDesc(com.smm.panel.entity.Wallet wallet, org.springframework.data.domain.Pageable pageable);
    boolean existsByDescriptionContaining(String keyword);

    @Query("SELECT COALESCE(SUM(t.amount), 0) FROM Transaction t WHERE t.type IN :depositTypes")
    BigDecimal calculateTotalDeposit(@Param("depositTypes") Collection<String> depositTypes);

    @Query("SELECT t FROM Transaction t WHERE t.type IN :depositTypes AND t.createdAt >= :startDate")
    List<Transaction> findDepositsSince(@Param("depositTypes") Collection<String> depositTypes, @Param("startDate") LocalDateTime startDate);
}
