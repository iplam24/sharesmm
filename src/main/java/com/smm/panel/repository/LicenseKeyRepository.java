package com.smm.panel.repository;

import com.smm.panel.entity.LicenseKey;
import com.smm.panel.entity.SoftwareTool;
import com.smm.panel.entity.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import jakarta.persistence.LockModeType;
import java.util.List;
import java.util.Optional;

@Repository
public interface LicenseKeyRepository extends JpaRepository<LicenseKey, Long> {
    
    Optional<LicenseKey> findByKeyString(String keyString);
    
    List<LicenseKey> findByUser(User user);
    
    Page<LicenseKey> findByTool(SoftwareTool tool, Pageable pageable);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT k FROM LicenseKey k WHERE k.tool = :tool AND k.status = 'AVAILABLE'")
    List<LicenseKey> findAvailableKeysForUpdate(@Param("tool") SoftwareTool tool, Pageable pageable);

    long countByToolAndStatus(SoftwareTool tool, String status);
}
