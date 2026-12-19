package com.smm.panel.repository;

import com.smm.panel.entity.WebhookRegistration;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface WebhookRegistrationRepository extends JpaRepository<WebhookRegistration, Long> {
    Optional<WebhookRegistration> findByWebhookSecret(String webhookSecret);
    List<WebhookRegistration> findByUserIdAndActiveTrue(Long userId);
    Optional<WebhookRegistration> findByUserIdAndRepoFullNameAndActiveTrue(Long userId, String repoFullName);
}
