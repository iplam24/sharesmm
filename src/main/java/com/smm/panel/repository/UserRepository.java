package com.smm.panel.repository;

import com.smm.panel.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByUsername(String username);
    Optional<User> findByEmail(String email);
    Optional<User> findByApiKey(String apiKey);
    
    Optional<User> findByReferralCode(String referralCode);
    long countByReferredById(Long referredById);
}
